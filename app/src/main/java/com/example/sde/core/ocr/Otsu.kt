package com.example.sde.core.ocr

/** اختيار عتبة التحويل إلى الأبيض والأسود بطريقة Otsu. */
object Otsu {
    fun threshold(histogram: IntArray): Int {
        require(histogram.size == 256) { "histogram must have 256 bins" }
        val total = histogram.sum().toLong()
        if (total == 0L) return 127

        var sumAll = 0L
        for (t in 0..255) sumAll += t.toLong() * histogram[t]

        var weightBackground = 0L
        var sumBackground = 0L
        var bestVariance = -1.0
        var threshold = 127

        for (t in 0..255) {
            weightBackground += histogram[t]
            if (weightBackground == 0L) continue
            val weightForeground = total - weightBackground
            if (weightForeground == 0L) break

            sumBackground += t.toLong() * histogram[t]
            val meanBackground = sumBackground.toDouble() / weightBackground
            val meanForeground = (sumAll - sumBackground).toDouble() / weightForeground
            val diff = meanBackground - meanForeground
            val between = weightBackground.toDouble() * weightForeground * diff * diff
            if (between > bestVariance) {
                bestVariance = between
                threshold = t
            }
        }
        return threshold
    }
}
