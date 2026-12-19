package com.example.sde.core.ocr

/**
 * شبكة جدول: إحداثيات خطوطه الرأسية والأفقية (بالبكسل).
 * xLines من اليسار لليمين، yLines من الأعلى للأسفل.
 */
data class TableGrid(val xLines: List<Int>, val yLines: List<Int>) {
    val rowCount: Int get() = yLines.size - 1
    val colCount: Int get() = xLines.size - 1
    val top: Int get() = yLines.first()
    val bottom: Int get() = yLines.last()
    val left: Int get() = xLines.first()
    val right: Int get() = xLines.last()
}

/**
 * يكشف الجداول من الخطوط المرسومة: خط أفقي = صف يحوي تشغيلًا داكنًا طويلًا،
 * وخط رأسي = عمود يحوي تشغيلًا داكنًا طويلًا. يتعامل مع الخطوط السميكة بتجميع البكسلات المتجاورة.
 *
 * حدود معروفة: يكشف جدولًا واحدًا لكل صفحة. إذا وُجدت عدة جداول، تُخلط خطوطها.
 * الجداول بلا خطوط (محاذاة نصية فقط) لا تُكشف، وتُعالج كنص عادي.
 */
object TableDetector {

    fun detect(
        img: BinaryImage,
        minHorizontalRatio: Double = 0.4,
        minVerticalRatio: Double = 0.25,
    ): TableGrid? {
        val horizontalRuns = IntArray(img.height)
        for (y in 0 until img.height) {
            var run = 0
            var best = 0
            for (x in 0 until img.width) {
                if (img.isDark(x, y)) {
                    run++
                    if (run > best) best = run
                } else {
                    run = 0
                }
            }
            horizontalRuns[y] = best
        }

        val verticalRuns = IntArray(img.width)
        for (x in 0 until img.width) {
            var run = 0
            var best = 0
            for (y in 0 until img.height) {
                if (img.isDark(x, y)) {
                    run++
                    if (run > best) best = run
                } else {
                    run = 0
                }
            }
            verticalRuns[x] = best
        }

        val yLines = lineCenters(horizontalRuns, img.width * minHorizontalRatio)
        val xLines = lineCenters(verticalRuns, img.height * minVerticalRatio)
        if (yLines.size < 2 || xLines.size < 2) return null
        return TableGrid(xLines = xLines, yLines = yLines)
    }

    /** يجمع المؤشرات المتجاورة التي تتجاوز العتبة، ويعيد مركز كل مجموعة. */
    internal fun lineCenters(runs: IntArray, threshold: Double): List<Int> {
        val centers = mutableListOf<Int>()
        var start = -1
        for (i in runs.indices) {
            val hit = runs[i] >= threshold
            if (hit && start < 0) start = i
            if (!hit && start >= 0) {
                centers += (start + i - 1) / 2
                start = -1
            }
        }
        if (start >= 0) centers += (start + runs.size - 1) / 2
        return centers
    }
}
