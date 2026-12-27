package com.gonhanh.app.ui.practice

import android.os.SystemClock
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gonhanh.app.data.model.PracticeMode
import com.gonhanh.app.data.model.TypingConfig
import com.gonhanh.app.data.model.WordState
import com.gonhanh.app.data.model.WordStatus
import com.gonhanh.app.data.model.WrongWordEntry
import com.gonhanh.app.data.repository.TypingRepository
import com.gonhanh.app.domain.TypingCalculator
import com.gonhanh.app.domain.VietnameseNormalizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeUiState(
    val config: TypingConfig = TypingConfig(),
    val words: List<WordState> = emptyList(),
    val currentWordIndex: Int = 0,
    val inputValue: TextFieldValue = TextFieldValue(""),
    val hasStarted: Boolean = false,
    val isFinished: Boolean = false,
    val elapsedMillis: Long = 0L,
    val remainingMillis: Long = TIMED_MODE_DURATION_MS,
    val correctChars: Int = 0,
    val errorChars: Int = 0,
    val wpm: Double = 0.0,
    val accuracy: Double = 100.0
) {
    val progress: Float
        get() = when (config.mode) {
            PracticeMode.FULL_PASSAGE -> {
                if (words.isEmpty()) 0f
                else (currentWordIndex.toFloat() / words.size.toFloat()).coerceIn(0f, 1f)
            }
            PracticeMode.TIMED_60S -> {
                (elapsedMillis.toFloat() / TIMED_MODE_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            }
        }

    companion object {
        const val TIMED_MODE_DURATION_MS = 60_000L
    }
}

class PracticeViewModel(
    private val repository: TypingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    private val _navigateToResult = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateToResult: SharedFlow<Unit> = _navigateToResult.asSharedFlow()

    private var currentPassageId: String? = null
    private var lastAppendedPassageId: String? = null
    private var startRealtimeMs: Long = 0L
    private var timerJob: Job? = null
    private val wrongWords = mutableListOf<WrongWordEntry>()
    private var isFinishing = false

    init {
        startNewPassage(keepSamePassage = false)
    }

    fun retrySamePassage() {
        startNewPassage(keepSamePassage = true)
    }

    fun changePassage() {
        startNewPassage(keepSamePassage = false)
    }

    private fun startNewPassage(keepSamePassage: Boolean) {
        timerJob?.cancel()
        timerJob = null
        isFinishing = false
        wrongWords.clear()

        val config = repository.selectedConfig.value
        val words = if (keepSamePassage && _uiState.value.words.isNotEmpty() && config.mode == PracticeMode.FULL_PASSAGE) {
            _uiState.value.words.map { WordState(text = it.text, status = WordStatus.PENDING) }
        } else {
            val passage = repository.getRandomPassage(
                language = config.language,
                difficulty = config.difficulty,
                excludeId = currentPassageId
            )
            currentPassageId = passage.id
            lastAppendedPassageId = passage.id
            passage.text.trim().split(Regex("\\s+")).map { WordState(text = it) }
        }

        _uiState.value = PracticeUiState(
            config = config,
            words = words,
            currentWordIndex = 0,
            inputValue = TextFieldValue(""),
            hasStarted = false,
            isFinished = false,
            elapsedMillis = 0L,
            remainingMillis = PracticeUiState.TIMED_MODE_DURATION_MS,
            correctChars = 0,
            errorChars = 0,
            wpm = 0.0,
            accuracy = 100.0
        )
    }

    fun onInputChanged(newValue: TextFieldValue) {
        val state = _uiState.value
        if (state.isFinished || isFinishing || state.words.isEmpty()) return

        // Chặn dán văn bản (bao gồm gợi ý clipboard trên bàn phím)
        // mà không chặn nhầm khi bộ gõ Telex/VNI thay đổi vài ký tự trong âm tiết.
        if (isLikelyPaste(state.inputValue, newValue)) {
            return
        }

        // Loại bỏ ký tự xuống dòng nếu có
        val sanitizedText = newValue.text.replace("\n", "")
        val sanitizedValue = if (sanitizedText != newValue.text) {
            newValue.copy(
                text = sanitizedText,
                selection = TextRange(sanitizedText.length.coerceAtMost(newValue.selection.end))
            )
        } else {
            newValue
        }

        // Đồng hồ chỉ chạy từ ký tự đầu tiên (bỏ qua nếu chỉ gõ dấu cách rỗng)
        if (!state.hasStarted && sanitizedValue.text.isNotBlank()) {
            startTimer()
        }

        // Nếu có dấu cách -> chốt từ hiện tại
        if (sanitizedValue.text.contains(' ')) {
            handleSpacePressed(sanitizedValue.text)
            return
        }

        // Cập nhật TextFieldValue nguyên vẹn để không can thiệp vào vùng composition của Telex/VNI
        _uiState.update { it.copy(inputValue = sanitizedValue) }

        // Chế độ "Hết đoạn văn": tự kết thúc ngay khi từ cuối gõ đúng (không cần dấu cách)
        val updatedState = _uiState.value
        if (updatedState.config.mode == PracticeMode.FULL_PASSAGE &&
            updatedState.currentWordIndex == updatedState.words.lastIndex &&
            sanitizedValue.text.isNotEmpty()
        ) {
            val lastWord = updatedState.words.last().text
            if (VietnameseNormalizer.areEquivalent(sanitizedValue.text, lastWord)) {
                commitLastWordCorrectly(sanitizedValue.text)
            }
        }
    }

    private fun isLikelyPaste(oldValue: TextFieldValue, newValue: TextFieldValue): Boolean {
        val replacedLen = oldValue.selection.length
        val netAddedChars = newValue.text.length - (oldValue.text.length - replacedLen)
        return netAddedChars > 2
    }

    private fun handleSpacePressed(rawText: String) {
        val beforeSpace = rawText.substringBefore(' ')
        val afterSpace = rawText.substringAfter(' ')

        // Nếu chưa gõ ký tự nào trước dấu cách -> bỏ qua dấu cách thừa
        if (beforeSpace.isEmpty()) {
            _uiState.update { it.copy(inputValue = TextFieldValue("")) }
            return
        }

        val state = _uiState.value
        val index = state.currentWordIndex
        if (index >= state.words.size) return

        val targetWord = state.words[index].text
        val eval = TypingCalculator.evaluateCommittedWordWithSpace(
            target = targetWord,
            typed = beforeSpace
        )

        val updatedWords = state.words.toMutableList()
        updatedWords[index] = updatedWords[index].copy(
            status = if (eval.isExactMatch) WordStatus.CORRECT else WordStatus.WRONG
        )

        if (!eval.isExactMatch) {
            wrongWords.add(WrongWordEntry(expected = targetWord, actual = beforeSpace))
        }

        val newCorrectChars = state.correctChars + eval.correctChars
        val newErrorChars = state.errorChars + eval.errorChars
        val nextIndex = index + 1
        val nowElapsed = if (state.hasStarted) {
            (SystemClock.elapsedRealtime() - startRealtimeMs).coerceAtLeast(1L)
        } else {
            0L
        }

        val nextInput = if (afterSpace.isNotEmpty() && !afterSpace.contains(' ') && afterSpace.length <= 2) {
            TextFieldValue(afterSpace, TextRange(afterSpace.length))
        } else {
            TextFieldValue("")
        }

        val wpm = TypingCalculator.calculateWpm(newCorrectChars, nowElapsed)
        val accuracy = TypingCalculator.calculateAccuracy(newCorrectChars, newErrorChars)

        _uiState.update {
            it.copy(
                words = updatedWords,
                currentWordIndex = nextIndex,
                inputValue = nextInput,
                correctChars = newCorrectChars,
                errorChars = newErrorChars,
                elapsedMillis = nowElapsed,
                wpm = wpm,
                accuracy = accuracy
            )
        }

        if (state.config.mode == PracticeMode.FULL_PASSAGE) {
            if (nextIndex >= updatedWords.size) {
                finishSession(finalDurationMillis = nowElapsed)
            }
        } else {
            // Chế độ 60 giây: tự nối thêm đoạn mới trước khi hết chữ
            if (updatedWords.size - nextIndex <= APPEND_THRESHOLD_WORDS) {
                appendMoreWords()
            }
        }
    }

    private fun commitLastWordCorrectly(typedWord: String) {
        val state = _uiState.value
        val index = state.currentWordIndex
        val targetWord = state.words[index].text
        val eval = TypingCalculator.evaluateWord(target = targetWord, typed = typedWord)

        val updatedWords = state.words.toMutableList()
        updatedWords[index] = updatedWords[index].copy(status = WordStatus.CORRECT)

        val newCorrectChars = state.correctChars + eval.correctChars
        val newErrorChars = state.errorChars + eval.errorChars
        val nowElapsed = if (state.hasStarted) {
            (SystemClock.elapsedRealtime() - startRealtimeMs).coerceAtLeast(1L)
        } else {
            1L
        }

        _uiState.update {
            it.copy(
                words = updatedWords,
                currentWordIndex = index + 1,
                inputValue = TextFieldValue(""),
                correctChars = newCorrectChars,
                errorChars = newErrorChars,
                elapsedMillis = nowElapsed,
                wpm = TypingCalculator.calculateWpm(newCorrectChars, nowElapsed),
                accuracy = TypingCalculator.calculateAccuracy(newCorrectChars, newErrorChars)
            )
        }

        finishSession(finalDurationMillis = nowElapsed)
    }

    private fun appendMoreWords() {
        val config = _uiState.value.config
        val extraPassage = repository.getRandomPassage(
            language = config.language,
            difficulty = config.difficulty,
            excludeId = lastAppendedPassageId
        )
        lastAppendedPassageId = extraPassage.id
        val extraWords = extraPassage.text.trim().split(Regex("\\s+")).map { WordState(text = it) }
        _uiState.update { current ->
            current.copy(words = current.words + extraWords)
        }
    }

    private fun startTimer() {
        startRealtimeMs = SystemClock.elapsedRealtime()
        _uiState.update { it.copy(hasStarted = true) }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = (SystemClock.elapsedRealtime() - startRealtimeMs).coerceAtLeast(0L)
                val state = _uiState.value

                if (state.config.mode == PracticeMode.TIMED_60S) {
                    val remaining = (PracticeUiState.TIMED_MODE_DURATION_MS - elapsed).coerceAtLeast(0L)
                    _uiState.update {
                        it.copy(
                            elapsedMillis = elapsed.coerceAtMost(PracticeUiState.TIMED_MODE_DURATION_MS),
                            remainingMillis = remaining,
                            wpm = TypingCalculator.calculateWpm(it.correctChars, elapsed),
                            accuracy = TypingCalculator.calculateAccuracy(it.correctChars, it.errorChars)
                        )
                    }
                    if (remaining <= 0L) {
                        // Hết 60 giây: từ đang gõ dở không tính
                        finishSession(finalDurationMillis = PracticeUiState.TIMED_MODE_DURATION_MS)
                        break
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            elapsedMillis = elapsed,
                            wpm = TypingCalculator.calculateWpm(it.correctChars, elapsed),
                            accuracy = TypingCalculator.calculateAccuracy(it.correctChars, it.errorChars)
                        )
                    }
                }
                delay(100L)
            }
        }
    }

    private fun finishSession(finalDurationMillis: Long) {
        if (isFinishing) return
        isFinishing = true
        timerJob?.cancel()
        timerJob = null

        val state = _uiState.value
        val safeDuration = finalDurationMillis.coerceAtLeast(1L)
        val finalWpm = TypingCalculator.calculateWpm(state.correctChars, safeDuration)
        val finalCpm = TypingCalculator.calculateCpm(state.correctChars, safeDuration)
        val finalAccuracy = TypingCalculator.calculateAccuracy(state.correctChars, state.errorChars)
        val finalErrorRate = TypingCalculator.calculateErrorRate(state.correctChars, state.errorChars)

        _uiState.update {
            it.copy(
                isFinished = true,
                inputValue = TextFieldValue(""),
                elapsedMillis = safeDuration,
                wpm = finalWpm,
                accuracy = finalAccuracy
            )
        }

        viewModelScope.launch {
            repository.completeSession(
                config = state.config,
                wpm = finalWpm,
                cpm = finalCpm,
                accuracy = finalAccuracy,
                errorRate = finalErrorRate,
                durationMillis = safeDuration,
                correctChars = state.correctChars,
                errorChars = state.errorChars,
                wrongWords = wrongWords.toList()
            )
            _navigateToResult.tryEmit(Unit)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        private const val APPEND_THRESHOLD_WORDS = 15
    }

    class Factory(private val repository: TypingRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PracticeViewModel(repository) as T
        }
    }
}
