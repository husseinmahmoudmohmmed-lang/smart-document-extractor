package com.example.sde.core.ocr

/** مصدر نص الصفحة: نص مضمّن في PDF، أو تعرف ضوئي OCR على صورة. */
enum class PageMethod { TEXT_LAYER, OCR }

/** كلمة مع درجة ثقة من 0 إلى 100. */
data class OcrWord(val text: String, val confidence: Float)

/** نتيجة التعرف على كتلة نص واحدة. */
data class RecognizedBlock(
    val text: String,
    val meanConfidence: Float,
    val words: List<OcrWord>,
)

/**
 * جدول مستخرج. الصفوف مرتبة من أعلى لأسفل، والأعمدة بترتيبها الفيزيائي
 * من اليسار لليمين كما هي في الصفحة (لا نعكس الترتيب هنا).
 */
data class OcrTable(
    val rows: List<List<String>>,
    val lowConfidenceCells: Int,
) {
    val rowCount: Int get() = rows.size
    val columnCount: Int get() = rows.maxOfOrNull { it.size } ?: 0
}

data class OcrPageResult(
    val method: PageMethod,
    /** النص الخام كما قرأه المحرك. */
    val text: String,
    /** النص بعد تطبيع الأرقام إلى 0-9 (للمطابقة لاحقًا). */
    val normalizedText: String,
    val tables: List<OcrTable>,
    /** متوسط الثقة لكل الكلمات، أو null للنص المضمّن الذي لا يحمل ثقة. */
    val meanConfidence: Float?,
    val wordCount: Int,
    val lowConfidenceWords: Int,
    val skewDegrees: Float,
) {
    /** الصفحة تحتاج مراجعة يدوية إذا كانت ثقة OCR منخفضة أو وُجدت خلايا غير واضحة. */
    val needsReview: Boolean
        get() = method == PageMethod.OCR &&
            ((meanConfidence ?: 0f) < REVIEW_CONFIDENCE || tables.any { it.lowConfidenceCells > 0 })

    companion object {
        /** أي كلمة أقل من هذه الثقة تُعد غير واضحة. */
        const val LOW_WORD_CONFIDENCE = 60f
        /** الصفحة بأكملها تحتاج مراجعة إذا كان متوسط ثقتها أقل من هذه القيمة. */
        const val REVIEW_CONFIDENCE = 70f
    }
}
