package com.gonhanh.app.data.repository

import com.gonhanh.app.data.local.TypingPreferencesDataStore
import com.gonhanh.app.data.model.Difficulty
import com.gonhanh.app.data.model.Language
import com.gonhanh.app.data.model.Passage
import com.gonhanh.app.data.model.TypingConfig
import com.gonhanh.app.data.model.TypingHistoryEntry
import com.gonhanh.app.data.model.TypingResult
import com.gonhanh.app.data.model.WrongWordEntry
import com.gonhanh.app.data.source.PassageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class TypingRepository(
    private val passageRepository: PassageRepository,
    private val dataStore: TypingPreferencesDataStore
) {
    private val _selectedConfig = MutableStateFlow(TypingConfig())
    val selectedConfig: StateFlow<TypingConfig> = _selectedConfig.asStateFlow()

    private val _latestResult = MutableStateFlow<TypingResult?>(null)
    val latestResult: StateFlow<TypingResult?> = _latestResult.asStateFlow()

    fun updateConfig(config: TypingConfig) {
        _selectedConfig.value = config
    }

    fun getRandomPassage(
        language: Language,
        difficulty: Difficulty,
        excludeId: String? = null
    ): Passage = passageRepository.getRandomPassage(language, difficulty, excludeId)

    fun observeRecordWpm(config: TypingConfig): Flow<Double> = dataStore.observeRecordWpm(config)

    fun observeHistory(): Flow<List<TypingHistoryEntry>> = dataStore.observeHistory()

    suspend fun clearHistoryOnly() {
        dataStore.clearHistoryOnly()
    }

    suspend fun completeSession(
        config: TypingConfig,
        wpm: Double,
        cpm: Double,
        accuracy: Double,
        errorRate: Double,
        durationMillis: Long,
        correctChars: Int,
        errorChars: Int,
        wrongWords: List<WrongWordEntry>
    ): TypingResult {
        val entry = TypingHistoryEntry(
            id = UUID.randomUUID().toString(),
            timestampMillis = System.currentTimeMillis(),
            language = config.language,
            difficulty = config.difficulty,
            mode = config.mode,
            wpm = wpm,
            cpm = cpm,
            accuracy = accuracy,
            errorRate = errorRate,
            durationMillis = durationMillis
        )

        val (isNewRecord, previousRecord) = dataStore.saveSessionAndUpdateRecord(entry)

        val result = TypingResult(
            config = config,
            wpm = wpm,
            cpm = cpm,
            accuracy = accuracy,
            errorRate = errorRate,
            durationMillis = durationMillis,
            correctChars = correctChars,
            errorChars = errorChars,
            wrongWords = wrongWords,
            isNewRecord = isNewRecord,
            previousRecordWpm = previousRecord
        )
        _latestResult.value = result
        return result
    }
}
