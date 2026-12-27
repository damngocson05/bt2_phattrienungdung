package com.damngocson.gonhanh

enum class Language(val label: String) { VI("Tiếng Việt"), EN("English") }
enum class Difficulty(val label: String) { EASY("Dễ"), MEDIUM("Vừa"), HARD("Khó") }
enum class Mode(val label: String) { PASSAGE("Hết đoạn văn"), TIMED("60 giây") }
enum class Screen { HOME, TYPING, RESULT, HISTORY }

data class Settings(
    val language: Language = Language.VI,
    val difficulty: Difficulty = Difficulty.EASY,
    val mode: Mode = Mode.PASSAGE,
) {
    val recordKey get() = "record_${language.name}_${difficulty.name}_${mode.name}"
}

data class WrongWord(val expected: String, val typed: String)

data class GameResult(
    val settings: Settings,
    val wpm: Double,
    val cpm: Double,
    val accuracy: Double,
    val seconds: Double,
    val wrong: List<WrongWord>,
    val finishedAt: Long,
) {
    val errorRate get() = 100.0 - accuracy
}

data class HistoryEntry(val time: Long, val settings: Settings, val wpm: Double, val accuracy: Double)
