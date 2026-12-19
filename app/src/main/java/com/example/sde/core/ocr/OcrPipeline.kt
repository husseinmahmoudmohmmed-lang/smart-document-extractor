package com.example.sde.core.ocr

import android.graphics.Bitmap
import kotlin.math.max
import kotlin.math.min

/**
 * خط معالجة صفحة صورية: تكبير الصغير ← تجهيز ← كشف الجدول ← OCR ← تجميع النتيجة.
 * إذا كانت الثقة منخفضة في صفحة بدون جدول، نجرب قراءة ثانية على النسخة الثنائية ونأخذ الأفضل.
 */
class OcrPipeline(private val engine: TesseractEngine) {

    fun recognizePage(source: Bitmap): OcrPageResult {
        val scaled = limitSize(source, MAX_SIDE)
        val enlarged = enlargeIfSmall(scaled)
        try {
            val prepared = ImagePreprocessor.prepare(enlarged)
            val gray = prepared.gray
            val grid = TableDetector.detect(prepared.binary)

            val textBlocks = mutableListOf<RecognizedBlock>()
            val tables = mutableListOf<OcrTable>()

            if (grid == null) {
                var best = engine.recognize(gray, PSM_AUTO)
                if (best.meanConfidence < RETRY_BELOW) {
                    val alt = engine.recognize(ImagePreprocessor.toBitmap(prepared.binary), PSM_BLOCK)
                    if (alt.meanConfidence > best.meanConfidence) best = alt
                }
                textBlocks += best
            } else {
                gray.cropped(0, 0, gray.width, grid.top) { engine.recognize(it, PSM_BLOCK) }
                    ?.let { textBlocks += it }
                gray.cropped(0, grid.bottom, gray.width, gray.height - grid.bottom) {
                    engine.recognize(it, PSM_AUTO)
                }?.let { textBlocks += it }
                tables += recognizeTable(gray, grid)
            }

            return assemble(textBlocks, tables, prepared.skewDegrees)
        } finally {
            if (enlarged !== scaled && enlarged !== source) enlarged.recycle()
            if (scaled !== source) scaled.recycle()
        }
    }

    private fun recognizeTable(gray: Bitmap, grid: TableGrid): OcrTable {
        val rows = mutableListOf<List<String>>()
        var lowCells = 0
        for (r in 0 until grid.rowCount) {
            val row = mutableListOf<String>()
            for (c in 0 until grid.colCount) {
                val x = grid.xLines[c] + CELL_INSET
                val y = grid.yLines[r] + CELL_INSET
                val cw = grid.xLines[c + 1] - grid.xLines[c] - 2 * CELL_INSET
                val ch = grid.yLines[r + 1] - grid.yLines[r] - 2 * CELL_INSET
                val cell = gray.cropped(x, y, cw, ch) { crop ->
                    engine.recognize(crop, if (ch < SINGLE_LINE_MAX_HEIGHT) PSM_SINGLE_LINE else PSM_BLOCK)
                }
                if (cell != null) {
                    row += cell.text
                    if (cell.meanConfidence < OcrPageResult.LOW_WORD_CONFIDENCE) lowCells++
                } else {
                    row += ""
                }
            }
            rows += row
        }
        return OcrTable(rows = rows, lowConfidenceCells = lowCells)
    }

    private fun assemble(
        blocks: List<RecognizedBlock>,
        tables: List<OcrTable>,
        skew: Float,
    ): OcrPageResult {
        val text = blocks.map { it.text }.filter { it.isNotBlank() }.joinToString("\n")
        val allWords = blocks.flatMap { it.words }
        val weightedMean = blocks
            .filter { it.words.isNotEmpty() }
            .let { list ->
                val total = list.sumOf { it.words.size }
                if (total == 0) null
                else (list.sumOf { it.meanConfidence.toDouble() * it.words.size } / total).toFloat()
            }
        return OcrPageResult(
            method = PageMethod.OCR,
            text = text,
            normalizedText = ArabicDigits.normalize(text),
            tables = tables,
            meanConfidence = weightedMean,
            wordCount = allWords.size,
            lowConfidenceWords = allWords.count { it.confidence < OcrPageResult.LOW_WORD_CONFIDENCE },
            skewDegrees = skew,
        )
    }

    companion object {
        /** أكبر بُعد للصورة قبل OCR، لتوازن بين الدقة والذاكرة. */
        const val MAX_SIDE = 2400
        /** الصور التي أصغر من هذا تُكبَّر قبل القراءة، لأن Tesseract يقرأ الخط الكبير بدقة أعلى. */
        private const val MIN_SIDE = 1600
        private const val MAX_ENLARGE_FACTOR = 2.5f
        /** إذا كانت الثقة أقل من هذه القيمة نجرب قراءة ثانية. */
        private const val RETRY_BELOW = 75f

        const val PSM_AUTO = 3
        const val PSM_BLOCK = 6
        const val PSM_SINGLE_LINE = 7
        private const val CELL_INSET = 4
        private const val SINGLE_LINE_MAX_HEIGHT = 60
        private const val MIN_CROP = 8

        private fun limitSize(bitmap: Bitmap, maxSide: Int): Bitmap {
            val longest = max(bitmap.width, bitmap.height)
            if (longest <= maxSide) return bitmap
            val scale = maxSide.toFloat() / longest
            return Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true,
            )
        }

        private fun enlargeIfSmall(bitmap: Bitmap): Bitmap {
            val longest = max(bitmap.width, bitmap.height)
            if (longest >= MIN_SIDE) return bitmap
            val factor = min(MAX_ENLARGE_FACTOR, MIN_SIDE.toFloat() / longest)
            return Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * factor).toInt().coerceAtLeast(1),
                (bitmap.height * factor).toInt().coerceAtLeast(1),
                true,
            )
        }

        /** يقص مستطيلًا بأمان (ضمن الحدود)، وينفذ الكتلة ثم يحرر الجزء المقصوص. */
        private inline fun <T> Bitmap.cropped(x: Int, y: Int, w: Int, h: Int, block: (Bitmap) -> T): T? {
            val left = x.coerceIn(0, width - 1)
            val top = y.coerceIn(0, height - 1)
            val cw = minOf(w, width - left)
            val ch = minOf(h, height - top)
            if (cw < MIN_CROP || ch < MIN_CROP) return null
            val crop = Bitmap.createBitmap(this, left, top, cw, ch)
            return try {
                block(crop)
            } finally {
                crop.recycle()
            }
        }
    }
}
