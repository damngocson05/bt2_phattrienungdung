package com.gonhanh.app

import com.gonhanh.app.domain.VietnameseNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer

class VietnameseNormalizerTest {

    @Test
    fun `nfc and nfd representations are treated as equal`() {
        val nfc = Normalizer.normalize("tiếng Việt", Normalizer.Form.NFC)
        val nfd = Normalizer.normalize("tiếng Việt", Normalizer.Form.NFD)
        assertTrue(VietnameseNormalizer.areEquivalent(nfc, nfd))
        assertEquals(nfc, VietnameseNormalizer.normalizeForComparison(nfd))
    }

    @Test
    fun `oa open syllables accept both old and new tone placement`() {
        assertTrue(VietnameseNormalizer.areEquivalent("hòa", "hoà"))
        assertTrue(VietnameseNormalizer.areEquivalent("xóa", "xoá"))
        assertTrue(VietnameseNormalizer.areEquivalent("tỏa", "toả"))
        assertTrue(VietnameseNormalizer.areEquivalent("lõa", "loã"))
        assertTrue(VietnameseNormalizer.areEquivalent("họa", "hoạ"))
    }

    @Test
    fun `oe and uy open syllables accept both tone placements`() {
        assertTrue(VietnameseNormalizer.areEquivalent("hòe", "hoè"))
        assertTrue(VietnameseNormalizer.areEquivalent("khỏe", "khoẻ"))
        assertTrue(VietnameseNormalizer.areEquivalent("thủy", "thuỷ"))
        assertTrue(VietnameseNormalizer.areEquivalent("tùy", "tuỳ"))
        assertTrue(VietnameseNormalizer.areEquivalent("lũy", "luỹ"))
        assertTrue(VietnameseNormalizer.areEquivalent("ngụy", "nguỵ"))
        assertTrue(VietnameseNormalizer.areEquivalent("túy", "tuý"))
    }

    @Test
    fun `uppercase and attached punctuation still match equivalently`() {
        assertTrue(VietnameseNormalizer.areEquivalent("Hòa", "Hoà"))
        assertTrue(VietnameseNormalizer.areEquivalent("THỦY", "THUỶ"))
        assertTrue(VietnameseNormalizer.areEquivalent("hòa,", "hoà,"))
        assertTrue(VietnameseNormalizer.areEquivalent("thủy.", "thuỷ."))
    }

    @Test
    fun `different tones or missing tones are not equal`() {
        assertFalse(VietnameseNormalizer.areEquivalent("hòa", "hoá"))
        assertFalse(VietnameseNormalizer.areEquivalent("hòa", "hoa"))
        assertFalse(VietnameseNormalizer.areEquivalent("thủy", "thuy"))
    }

    @Test
    fun `qu onset and closed syllables are not altered erroneously`() {
        assertTrue(VietnameseNormalizer.areEquivalent("quý", "quý"))
        assertFalse(VietnameseNormalizer.areEquivalent("quý", "qúy"))
        assertFalse(VietnameseNormalizer.areEquivalent("quả", "qủa"))
        assertFalse(VietnameseNormalizer.areEquivalent("hoàn", "hòan"))
        assertTrue(VietnameseNormalizer.areEquivalent("khuỷu", "khuỷu"))
    }
}
