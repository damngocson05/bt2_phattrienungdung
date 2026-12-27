package com.damngocson.gonhanh

import java.text.Normalizer

data class WordScore(val correct: Int, val errors: Int) {
    val isCorrect get() = errors == 0
}

/** Logic thuần Kotlin, không phụ thuộc Android nên kiểm thử được trên máy tính. */
object Scoring {
    // Thứ tự trong mỗi chuỗi: huyền, sắc, hỏi, ngã, nặng.
    private const val O = "òóỏõọ"
    private const val A = "àáảãạ"
    private const val E = "èéẻẽẹ"
    private const val U = "ùúủũụ"
    private const val Y = "ỳýỷỹỵ"

    private fun nfc(s: String) = Normalizer.normalize(s, Normalizer.Form.NFC)

    private fun Char.sameCaseAs(model: Char) = if (model.isUpperCase()) uppercaseChar() else this

    /** Đưa về một cách đặt dấu duy nhất ở cuối âm tiết: òa -> oà, òe -> oè, ùy -> uỳ. */
    fun canonical(word: String): String {
        val c = nfc(word).toCharArray()
        for (i in 0 until c.size - 1) {
            val first = c[i].lowercaseChar()
            val second = c[i + 1].lowercaseChar()
            if (i + 2 < c.size && c[i + 2].isLetter()) continue
            val afterQ = i > 0 && c[i - 1].lowercaseChar() == 'q'
            val (base, tone, target) = when {
                first in O && second == 'a' -> Triple('o', O.indexOf(first), A)
                first in O && second == 'e' -> Triple('o', O.indexOf(first), E)
                first in U && second == 'y' && !afterQ -> Triple('u', U.indexOf(first), Y)
                else -> continue
            }
            c[i] = base.sameCaseAs(c[i])
            c[i + 1] = target[tone].sameCaseAs(c[i + 1])
        }
        return String(c)
    }

    /** So từng vị trí; ký tự thiếu hoặc thừa đều là lỗi. */
    fun score(expected: String, typed: String): WordScore {
        val e = canonical(expected)
        val t = canonical(typed)
        val correct = (0 until minOf(e.length, t.length)).count { e[it] == t[it] }
        return WordScore(correct, maxOf(e.length, t.length) - correct)
    }

    fun matches(expected: String, typed: String) = canonical(expected) == canonical(typed)

    fun cpm(correct: Int, millis: Long) = if (millis <= 0) 0.0 else correct * 60_000.0 / millis

    fun wpm(correct: Int, millis: Long) = cpm(correct, millis) / 5.0

    fun accuracy(correct: Int, errors: Int) =
        if (correct + errors == 0) 100.0 else correct * 100.0 / (correct + errors)

    /** Telex/VNI chỉ đổi vài ký tự mỗi lần gõ; văn bản dán vào thì tăng hoặc thay cả đoạn. */
    fun looksPasted(old: String, new: String): Boolean {
        val a = nfc(old)
        val b = nfc(new)
        if (b.length - a.length > 2) return true
        val prefix = a.commonPrefixWith(b).length
        val suffix = a.drop(prefix).commonSuffixWith(b.drop(prefix)).length
        return b.length - prefix - suffix > 8
    }
}
