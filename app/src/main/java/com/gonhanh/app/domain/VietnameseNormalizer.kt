package com.gonhanh.app.domain

import java.text.Normalizer

object VietnameseNormalizer {

    private val TONE_MARKS = setOf(
        '\u0300', // huyền
        '\u0301', // sắc
        '\u0309', // hỏi
        '\u0303', // ngã
        '\u0323'  // nặng
    )

    private val OTHER_COMBINING_MARKS = setOf(
        '\u0302', // mũ ^
        '\u0306', // trăng ă
        '\u031B'  // móc ư, ơ
    )

    /**
     * Chuẩn hóa Unicode NFC và đồng nhất cách đặt dấu thanh ở cuối âm tiết mở (oa, oe, uy):
     * - hòa <-> hoà, xóa <-> xoá, tỏa <-> toả, họa <-> hoạ
     * - hòe <-> hoè, khỏe <-> khoẻ
     * - thủy <-> thuỷ, tùy <-> tuỳ, lũy <-> luỹ, ngụy <-> nguỵ
     * Không áp dụng cho âm đầu "qu" (quý, quả) hoặc âm tiết có phụ âm cuối (hoàn, toàn).
     */
    fun normalizeForComparison(input: String): String {
        if (input.isEmpty()) return input
        val nfd = Normalizer.normalize(input, Normalizer.Form.NFD)
        val chars = nfd.toCharArray()
        val result = StringBuilder(chars.size)

        var i = 0
        while (i < chars.size) {
            if (i + 2 < chars.size) {
                val c0 = chars[i]
                val c1 = chars[i + 1]
                val c2 = chars[i + 2]

                val isToneAt1 = c1 in TONE_MARKS
                val isPair = isDualToneVowelPair(c0, c2)

                if (isToneAt1 && isPair && isEndOfSyllable(chars, i + 3)) {
                    val isQuOnset = (c0 == 'u' || c0 == 'U') &&
                        result.isNotEmpty() &&
                        (result.last() == 'q' || result.last() == 'Q')

                    if (!isQuOnset) {
                        // Đổi từ V1 + tone + V2 -> V1 + V2 + tone
                        result.append(c0)
                        result.append(c2)
                        result.append(c1)
                        i += 3
                        continue
                    }
                }
            }
            result.append(chars[i])
            i++
        }

        return Normalizer.normalize(result.toString(), Normalizer.Form.NFC)
    }

    fun areEquivalent(first: String, second: String): Boolean {
        return normalizeForComparison(first) == normalizeForComparison(second)
    }

    private fun isDualToneVowelPair(v1: Char, v2: Char): Boolean {
        val l1 = v1.lowercaseChar()
        val l2 = v2.lowercaseChar()
        return (l1 == 'o' && l2 == 'a') ||
            (l1 == 'o' && l2 == 'e') ||
            (l1 == 'u' && l2 == 'y')
    }

    private fun isEndOfSyllable(chars: CharArray, nextIndex: Int): Boolean {
        if (nextIndex >= chars.size) return true
        val next = chars[nextIndex]
        if (next in TONE_MARKS || next in OTHER_COMBINING_MARKS) return false
        return !next.isLetter()
    }
}
