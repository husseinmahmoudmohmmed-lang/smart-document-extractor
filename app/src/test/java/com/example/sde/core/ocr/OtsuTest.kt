package com.example.sde.core.ocr

import org.junit.Assert.assertTrue
import org.junit.Test

class OtsuTest {
    @Test
    fun separatesTwoClustersOfIntensity() {
        val histogram = IntArray(256)
        histogram[10] = 500      // حبر داكن
        histogram[230] = 500     // ورق فاتح
        val t = Otsu.threshold(histogram)
        assertTrue("threshold $t must separate 10 from 230", t in 10 until 230)
    }

    @Test
    fun emptyHistogramReturnsMidpoint() {
        assertTrue(Otsu.threshold(IntArray(256)) == 127)
    }
}
