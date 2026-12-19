package com.example.sde.core.ocr

import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * يقدّر ميل النص بالبحث عن الزاوية التي تجعل إسقاط البكسلات الداكنة أكثر تركيزًا.
 * الزاوية الموجبة تعني أن السطور تنحدر لأسفل نحو اليمين.
 */
object SkewEstimator {

    private const val MAX_POINTS = 40_000
    private const val MIN_POINTS = 50

    fun estimateDegrees(img: BinaryImage, maxDegrees: Float = 4f, stepDegrees: Float = 0.25f): Float {
        val points = samplePoints(img)
        if (points.size < MIN_POINTS) return 0f

        val steps = (maxDegrees / stepDegrees).roundToInt()
        var bestAngle = 0f
        var bestScore = Double.NEGATIVE_INFINITY
        for (i in -steps..steps) {
            val angle = i * stepDegrees
            val rad = Math.toRadians(angle.toDouble())
            val score = projectionScore(points, sin(rad), cos(rad))
            if (score > bestScore) {
                bestScore = score
                bestAngle = angle
            }
        }
        return bestAngle
    }

    private class Points(val xs: IntArray, val ys: IntArray) {
        val size: Int get() = xs.size
    }

    private fun samplePoints(img: BinaryImage): Points {
        val stride = maxOf(1, sqrt((img.width.toDouble() * img.height) / MAX_POINTS).toInt())
        val xs = ArrayList<Int>()
        val ys = ArrayList<Int>()
        for (y in 0 until img.height step stride) {
            for (x in 0 until img.width step stride) {
                if (img.isDark(x, y)) {
                    xs += x
                    ys += y
                }
            }
        }
        return Points(xs.toIntArray(), ys.toIntArray())
    }

    private fun projectionScore(points: Points, sinA: Double, cosA: Double): Double {
        val projected = DoubleArray(points.size) { i ->
            -points.xs[i] * sinA + points.ys[i] * cosA
        }
        val min = projected.min()
        val max = projected.max()
        val bins = IntArray((max - min).toInt() + 2)
        for (v in projected) bins[(v - min).toInt()]++
        var score = 0.0
        for (count in bins) score += count.toDouble() * count
        return score
    }
}
