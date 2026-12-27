package com.gonhanh.app

import com.gonhanh.app.domain.TypingCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TypingCalculatorTest {

    @Test
    fun `evaluateWord counts exact match and dual tone placement`() {
        val eval = TypingCalculator.evaluateWord(target = "hòa", typed = "hoà")
        assertTrue(eval.isExactMatch)
        assertEquals(3, eval.correctChars)
        assertEquals(0, eval.errorChars)
    }

    @Test
    fun `evaluateCommittedWordWithSpace adds 1 correct char for space after right word`() {
        val eval = TypingCalculator.evaluateCommittedWordWithSpace(target = "nhanh", typed = "nhanh")
        assertTrue(eval.isExactMatch)
        assertEquals(6, eval.correctChars)
        assertEquals(0, eval.errorChars)
    }

    @Test
    fun `evaluateCommittedWordWithSpace does not add space char after wrong word`() {
        val eval = TypingCalculator.evaluateCommittedWordWithSpace(target = "nhanh", typed = "nhah")
        assertFalse(eval.isExactMatch)
        // n==n, h==h, a==a, n!=h, missing h => 3 đúng, 2 lỗi
        assertEquals(3, eval.correctChars)
        assertEquals(2, eval.errorChars)
    }

    @Test
    fun `evaluateWord counts missing and extra characters as errors`() {
        val missingEval = TypingCalculator.evaluateWord(target = "hello", typed = "hel")
        assertFalse(missingEval.isExactMatch)
        assertEquals(3, missingEval.correctChars)
        assertEquals(2, missingEval.errorChars)

        val extraEval = TypingCalculator.evaluateWord(target = "cat", typed = "cats!")
        assertFalse(extraEval.isExactMatch)
        assertEquals(3, extraEval.correctChars)
        assertEquals(2, extraEval.errorChars)
    }

    @Test
    fun `wpm and cpm formulas match specification`() {
        // 250 ký tự đúng trong 60 giây (1 phút) => CPM = 250, WPM = 50
        val wpm = TypingCalculator.calculateWpm(correctChars = 250, elapsedMillis = 60_000L)
        val cpm = TypingCalculator.calculateCpm(correctChars = 250, elapsedMillis = 60_000L)
        assertEquals(50.0, wpm, 0.001)
        assertEquals(250.0, cpm, 0.001)
    }

    @Test
    fun `accuracy and errorRate formulas match specification`() {
        val accuracy = TypingCalculator.calculateAccuracy(correctChars = 90, errorChars = 10)
        val errorRate = TypingCalculator.calculateErrorRate(correctChars = 90, errorChars = 10)
        assertEquals(90.0, accuracy, 0.001)
        assertEquals(10.0, errorRate, 0.001)
    }

    @Test
    fun `zero inputs do not divide by zero`() {
        assertEquals(0.0, TypingCalculator.calculateWpm(0, 0L), 0.001)
        assertEquals(0.0, TypingCalculator.calculateWpm(100, 0L), 0.001)
        assertEquals(0.0, TypingCalculator.calculateCpm(100, 0L), 0.001)
        assertEquals(100.0, TypingCalculator.calculateAccuracy(0, 0), 0.001)
        assertEquals(0.0, TypingCalculator.calculateErrorRate(0, 0), 0.001)
    }
}
