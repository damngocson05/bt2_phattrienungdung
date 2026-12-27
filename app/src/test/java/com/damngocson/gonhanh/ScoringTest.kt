package com.damngocson.gonhanh

import org.junit.Assert.*
import org.junit.Test

class ScoringTest {
    @Test fun toneStyles() {
        assertTrue(Scoring.matches("hòa", "hoà"))
        assertTrue(Scoring.matches("Thủy,", "Thuỷ,"))
        assertFalse(Scoring.matches("hoàn", "hòan"))
        assertFalse(Scoring.matches("quỳ", "qùy"))
    }

    @Test fun missingAndExtraAreErrors() {
        assertEquals(WordScore(3, 1), Scoring.score("nhà,", "nhà"))
        assertEquals(WordScore(3, 2), Scoring.score("cat", "catss"))
    }

    @Test fun noDivisionByZero() {
        assertEquals(0.0, Scoring.wpm(10, 0), 0.0)
        assertEquals(100.0, Scoring.accuracy(0, 0), 0.0)
        assertEquals(12.0, Scoring.wpm(60, 60_000), 0.001)
    }

    @Test fun pasteVersusTelex() {
        assertFalse(Scoring.looksPasted("hòa", "hoàn"))
        assertFalse(Scoring.looksPasted("duo", "dươ"))
        assertTrue(Scoring.looksPasted("", "xin chào"))
    }

    @Test fun passageLengths() {
        val ranges = mapOf(Difficulty.EASY to 20..30, Difficulty.MEDIUM to 35..50, Difficulty.HARD to 50..70)
        for (language in Language.entries) for ((difficulty, range) in ranges) {
            val list = Passages.of(language, difficulty)
            assertTrue(list.size >= 5)
            list.forEach { assertTrue("${it.split(" ").size}: $it", it.split(" ").size in range) }
        }
    }
}
