package com.example.sde.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TableDetectorTest {

    /** شبكة 3 خطوط أفقية و3 رأسية على صفحة 40×30. */
    private fun gridImage(): BinaryImage {
        val hLines = setOf(5, 15, 25)
        val vLines = setOf(2, 20, 37)
        return BinaryImage.build(40, 30) { x, y ->
            (y in hLines && x in 2..37) || (x in vLines && y in 5..25)
        }
    }

    @Test
    fun detectsGridLines() {
        val grid = TableDetector.detect(gridImage())
        assertEquals(listOf(2, 20, 37), grid?.xLines)
        assertEquals(listOf(5, 15, 25), grid?.yLines)
        assertEquals(2, grid?.rowCount)
        assertEquals(2, grid?.colCount)
    }

    @Test
    fun returnsNullWhenThereIsNoTable() {
        val blank = BinaryImage.build(40, 30) { _, _ -> false }
        assertNull(TableDetector.detect(blank))
    }

    @Test
    fun mergesThickLinesIntoOneCenter() {
        // خط سميك من 3 بكسلات يجب أن يعطي مركزًا واحدًا
        val centers = TableDetector.lineCenters(intArrayOf(0, 40, 40, 40, 0, 40), 30.0)
        assertEquals(listOf(2, 5), centers)
    }
}
