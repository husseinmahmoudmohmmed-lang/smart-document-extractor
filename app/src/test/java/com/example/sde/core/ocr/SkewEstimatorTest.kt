package com.example.sde.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs
import kotlin.math.tan

class SkewEstimatorTest {

    @Test
    fun straightTextHasNoSkew() {
        val img = BinaryImage.build(300, 200) { _, y -> y % 20 in 8..9 }
        assertEquals(0f, SkewEstimator.estimateDegrees(img), 0.01f)
    }

    @Test
    fun detectsTiltedLines() {
        val angleDeg = 2.0
        val slope = tan(Math.toRadians(angleDeg))
        // سطور مائلة: y = x·tan(θ) + k·20، بسماكة بكسلين
        val img = BinaryImage.build(300, 200) { x, y ->
            (0 until 9).any { k ->
                val center = Math.round(x * slope + k * 20.0).toInt()
                y == center || y == center + 1
            }
        }
        val estimated = SkewEstimator.estimateDegrees(img)
        assertEquals(angleDeg, estimated.toDouble(), 0.26)
        assert(abs(estimated) > 0.5f)
    }
}
