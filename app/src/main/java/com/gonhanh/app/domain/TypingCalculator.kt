package com.gonhanh.app.domain

import kotlin.math.max

data class WordEvaluation(
    val isExactMatch: Boolean,
    val correctChars: Int,
    val errorChars: Int
)

object TypingCalculator {

    /**
     * So sánh từng ký tự theo vị trí giữa từ mẫu và từ đã gõ sau khi chuẩn hóa NFC và dấu thanh.
     * Ký tự thiếu hoặc thừa đều tính là lỗi.
     */
    fun evaluateWord(target: String, typed: String): WordEvaluation {
        val normalizedTarget = VietnameseNormalizer.normalizeForComparison(target)
        val normalizedTyped = VietnameseNormalizer.normalizeForComparison(typed)

        val maxLength = max(normalizedTarget.length, normalizedTyped.length)
        var correct = 0
        var errors = 0

        for (i in 0 until maxLength) {
            if (i < normalizedTarget.length &&
                i < normalizedTyped.length &&
                normalizedTarget[i] == normalizedTyped[i]
            ) {
                correct++
            } else {
                errors++
            }
        }

        val isExactMatch = normalizedTarget == normalizedTyped
        return WordEvaluation(
            isExactMatch = isExactMatch,
            correctChars = correct,
            errorChars = errors
        )
    }

    /**
     * Đánh giá từ đã chốt bằng phím dấu cách:
     * Dấu cách sau một từ đúng tính là 1 ký tự đúng.
     */
    fun evaluateCommittedWordWithSpace(target: String, typed: String): WordEvaluation {
        val base = evaluateWord(target, typed)
        return if (base.isExactMatch) {
            base.copy(correctChars = base.correctChars + 1)
        } else {
            base
        }
    }

    fun calculateWpm(correctChars: Int, elapsedMillis: Long): Double {
        if (elapsedMillis <= 0L || correctChars <= 0) return 0.0
        val minutes = elapsedMillis / 60_000.0
        if (minutes <= 0.0) return 0.0
        return (correctChars / 5.0) / minutes
    }

    fun calculateCpm(correctChars: Int, elapsedMillis: Long): Double {
        if (elapsedMillis <= 0L || correctChars <= 0) return 0.0
        val minutes = elapsedMillis / 60_000.0
        if (minutes <= 0.0) return 0.0
        return correctChars / minutes
    }

    fun calculateAccuracy(correctChars: Int, errorChars: Int): Double {
        val total = correctChars + errorChars
        if (total <= 0) return 100.0
        return (correctChars.toDouble() / total.toDouble()) * 100.0
    }

    fun calculateErrorRate(correctChars: Int, errorChars: Int): Double {
        val accuracy = calculateAccuracy(correctChars, errorChars)
        return (100.0 - accuracy).coerceIn(0.0, 100.0)
    }
}
