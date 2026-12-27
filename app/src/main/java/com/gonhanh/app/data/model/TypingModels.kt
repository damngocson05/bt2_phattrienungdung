package com.gonhanh.app.data.model

enum class Language(val displayName: String) {
    VIETNAMESE("Tiếng Việt"),
    ENGLISH("English")
}

enum class Difficulty(val displayName: String) {
    EASY("Dễ"),
    MEDIUM("Vừa"),
    HARD("Khó")
}

enum class PracticeMode(val displayName: String) {
    FULL_PASSAGE("Hết đoạn văn"),
    TIMED_60S("60 giây")
}

data class TypingConfig(
    val language: Language = Language.VIETNAMESE,
    val difficulty: Difficulty = Difficulty.EASY,
    val mode: PracticeMode = PracticeMode.FULL_PASSAGE
)

data class Passage(
    val id: String,
    val language: Language,
    val difficulty: Difficulty,
    val text: String
)

enum class WordStatus {
    PENDING,
    CORRECT,
    WRONG
}

data class WordState(
    val text: String,
    val status: WordStatus = WordStatus.PENDING
)

data class WrongWordEntry(
    val expected: String,
    val actual: String
)

data class TypingResult(
    val config: TypingConfig,
    val wpm: Double,
    val cpm: Double,
    val accuracy: Double,
    val errorRate: Double,
    val durationMillis: Long,
    val correctChars: Int,
    val errorChars: Int,
    val wrongWords: List<WrongWordEntry>,
    val isNewRecord: Boolean,
    val previousRecordWpm: Double
)

data class TypingHistoryEntry(
    val id: String,
    val timestampMillis: Long,
    val language: Language,
    val difficulty: Difficulty,
    val mode: PracticeMode,
    val wpm: Double,
    val cpm: Double,
    val accuracy: Double,
    val errorRate: Double,
    val durationMillis: Long
)
