package com.damngocson.gonhanh

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TIME_LIMIT = 60_000L

/** Giữ toàn bộ trạng thái nên xoay màn hình không mất lượt gõ. */
class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    val saved = store.data.stateIn(viewModelScope, SharingStarted.Eagerly, SavedData())

    var screen by mutableStateOf(Screen.HOME)
    var settings by mutableStateOf(Settings())

    var words by mutableStateOf(emptyList<String>()); private set
    var typed by mutableStateOf(emptyList<String>()); private set
    var input by mutableStateOf(TextFieldValue()); private set
    var elapsed by mutableLongStateOf(0L); private set
    var correct by mutableIntStateOf(0); private set
    var errors by mutableIntStateOf(0); private set
    var runId by mutableIntStateOf(0); private set
    var result by mutableStateOf<GameResult?>(null); private set
    var newRecord by mutableStateOf(false); private set

    private var passage = ""
    private var lastAppended = ""
    private var startedAt = 0L
    private var finished = false
    private var timer: Job? = null
    private var lastWordJob: Job? = null

    val wpm get() = Scoring.wpm(correct, elapsed)
    val accuracy get() = Scoring.accuracy(correct, errors)
    val timeText: String
        get() {
            val s = if (settings.mode == Mode.TIMED) (TIME_LIMIT - elapsed + 999) / 1000 else elapsed / 1000
            return "%d:%02d".format(s / 60, s % 60)
        }
    val progress: Float
        get() = if (settings.mode == Mode.TIMED) elapsed / TIME_LIMIT.toFloat()
        else if (words.isEmpty()) 0f else typed.size / words.size.toFloat()

    fun start() {
        passage = randomPassage("")
        restart()
        screen = Screen.TYPING
    }

    fun changePassage() {
        passage = randomPassage(passage)
        restart()
    }

    fun restart() {
        stopJobs()
        words = passage.split(" ")
        lastAppended = passage
        typed = emptyList()
        input = TextFieldValue()
        elapsed = 0
        correct = 0
        errors = 0
        startedAt = 0
        finished = false
        result = null
        newRecord = false
        runId++
    }

    fun exit() {
        stopJobs()
        finished = true
        screen = Screen.HOME
    }

    fun onInput(value: TextFieldValue) {
        if (finished || Scoring.looksPasted(input.text, value.text)) return
        if (startedAt != 0L && timeIsUp()) return finish()
        if (value.text.any { it.isWhitespace() }) {
            commit(value.text.filterNot { it.isWhitespace() })
            return
        }
        val changed = value.text != input.text
        input = value // giữ nguyên composition của bàn phím
        if (changed) {
            if (value.text.isNotEmpty()) startTimer()
            checkLastWord()
        }
    }

    /** Chốt từ đang gõ (dấu cách hoặc phím Enter). */
    fun commit(word: String = input.text) {
        if (finished) return
        lastWordJob?.cancel()
        input = TextFieldValue()
        if (word.isEmpty()) return
        startTimer()
        addScore(word, spaceTyped = true)
        if (settings.mode == Mode.PASSAGE && typed.size == words.size) finish()
        if (settings.mode == Mode.TIMED && words.size - typed.size < 15) {
            lastAppended = randomPassage(lastAppended)
            words = words + lastAppended.split(" ")
        }
    }

    private fun addScore(word: String, spaceTyped: Boolean) {
        val score = Scoring.score(words[typed.size], word)
        correct += score.correct + if (score.isCorrect && spaceTyped) 1 else 0
        errors += score.errors
        typed = typed + word
    }

    /** Từ cuối đúng thì kết thúc ngay. Từ sai cần nhấn dấu cách, tránh chấm oan khi đang bỏ dấu. */
    private fun checkLastWord() {
        lastWordJob?.cancel()
        if (settings.mode != Mode.PASSAGE || typed.size != words.lastIndex) return
        if (!Scoring.matches(words.last(), input.text)) return
        lastWordJob = viewModelScope.launch {
            delay(150) // chờ bàn phím xử lý xong lần gõ hiện tại
            addScore(input.text, spaceTyped = false)
            input = TextFieldValue()
            finish()
        }
    }

    private fun startTimer() {
        if (startedAt != 0L) return
        startedAt = SystemClock.elapsedRealtime()
        timer = viewModelScope.launch {
            while (isActive) {
                delay(100)
                if (timeIsUp()) finish() else elapsed = SystemClock.elapsedRealtime() - startedAt
            }
        }
    }

    private fun timeIsUp() =
        settings.mode == Mode.TIMED && SystemClock.elapsedRealtime() - startedAt >= TIME_LIMIT

    private fun finish() {
        if (finished) return
        finished = true
        val now = SystemClock.elapsedRealtime() - startedAt
        elapsed = if (settings.mode == Mode.TIMED) minOf(now, TIME_LIMIT) else now
        stopJobs()
        val wrong = typed.mapIndexedNotNull { i, t ->
            if (Scoring.matches(words[i], t)) null else WrongWord(words[i], t)
        }
        val done = GameResult(
            settings, wpm, Scoring.cpm(correct, elapsed), accuracy,
            elapsed / 1000.0, wrong, System.currentTimeMillis(),
        )
        result = done
        screen = Screen.RESULT
        viewModelScope.launch {
            val isRecord = store.save(done)
            if (result === done) newRecord = isRecord
        }
    }

    private fun stopJobs() {
        timer?.cancel()
        lastWordJob?.cancel()
    }

    private fun randomPassage(except: String) =
        Passages.of(settings.language, settings.difficulty).filter { it != except }.random()

    fun clearHistory() {
        viewModelScope.launch { store.clearHistory() }
    }
}
