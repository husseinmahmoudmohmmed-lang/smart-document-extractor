package com.example.sde.core.ocr

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OcrPageResultTest {

    private fun result(method: PageMethod, mean: Float?, lowCells: Int = 0) = OcrPageResult(
        method = method,
        text = "نص",
        normalizedText = "نص",
        tables = listOf(OcrTable(rows = listOf(listOf("a")), lowConfidenceCells = lowCells)),
        meanConfidence = mean,
        wordCount = 1,
        lowConfidenceWords = 0,
        skewDegrees = 0f,
    )

    @Test
    fun lowOcrConfidenceNeedsReview() {
        assertTrue(result(PageMethod.OCR, mean = 50f).needsReview)
    }

    @Test
    fun highConfidenceDoesNotNeedReview() {
        assertFalse(result(PageMethod.OCR, mean = 90f, lowCells = 0).needsReview)
    }

    @Test
    fun unclearTableCellNeedsReview() {
        assertTrue(result(PageMethod.OCR, mean = 90f, lowCells = 1).needsReview)
    }

    @Test
    fun embeddedTextNeverNeedsReview() {
        assertFalse(result(PageMethod.TEXT_LAYER, mean = null, lowCells = 3).needsReview)
    }
}
