package com.example.sde.core.extraction

/**
 * نتيجة فهم الأمر.
 *  - fields: الحقول المطلوب استخراجها
 *  - skipPageWords: تجاهل أي صفحة تحوي إحدى هذه الكلمات
 *  - understood: هل فهم التطبيق الأمر
 */
data class ParsedCommand(
    val fields: Set<FieldType>,
    val skipPageWords: List<String>,
    val understood: Boolean,
)

/**
 * يفهم أوامر عربية بسيطة بالكلمات المفتاحية، مثل:
 *  - "استخرج الاسم والرقم القومي بس"
 *  - "تجاهل الملاحظات" أو "استخرج كل الحقول ما عدا التاريخ"
 *  - "استخرج الاسم والتاريخ من غير المبلغ"
 *  - "اقرأ كل النص"
 *  - "تجاهل الصفحات اللي فيها كلمة إلغاء"
 */
object CommandParser {

    private val STRUCTURED: Set<FieldType> = FieldType.entries.filter { it != FieldType.RAW_TEXT }.toSet()

    private val exclusionPhrases = listOf("من غير", "ما عدا", "مش عايز", "متجبش", "ماتجبش")
    private val exclusionWords = listOf("تجاهل", "بدون", "الا")
    private val onlyWords = listOf("بس", "فقط")
    private val allWords = listOf("كل", "جميع", "الكل")
    private val rawWords = listOf("النص", "نص", "اقرا")
    private val skipPattern = Regex("(?:فيها|فيه|فيهم|تحتوي على|يحتوي على)\\s+(?:كلمه\\s+)?(\\S+)")

    fun parse(command: String): ParsedCommand {
        val text = TextNormalizer.forSearch(command)

        // نستخرج أمر تجاهل الصفحات أولًا حتى لا تُفهم كلماته كحقول
        val skipMatch = skipPattern.find(text)?.takeIf { text.contains("صفح") }
        val skipWords = listOfNotNull(skipMatch?.groupValues?.get(1))
        val fieldText = if (skipMatch != null) {
            text.substring(0, skipMatch.range.first) + " " + text.substring(skipMatch.range.last + 1)
        } else {
            text
        }

        val exclusionAt = exclusionIndex(fieldText)
        val mentioned = FieldType.entries.mapNotNull { field ->
            field.keywords
                .mapNotNull { kw -> fieldText.indexOf(TextNormalizer.forSearch(kw)).takeIf { it >= 0 } }
                .minOrNull()
                ?.let { field to it }
        }
        val positive = mentioned.filter { exclusionAt == null || it.second < exclusionAt }.map { it.first }.toSet()
        val negative = mentioned.filter { exclusionAt != null && it.second > exclusionAt }.map { it.first }.toSet()
        val onlyMode = onlyWords.any { hasWord(fieldText, it) }
        val wantsAll = allWords.any { hasWord(fieldText, it) }
        val rawWanted = rawWords.any { hasWord(fieldText, it) }

        var fields: Set<FieldType> = when {
            onlyMode && positive.isNotEmpty() -> positive
            positive.isNotEmpty() -> positive - negative
            negative.isNotEmpty() || wantsAll -> STRUCTURED - negative
            else -> emptySet()
        }
        // "اقرأ كل النص" ونحوها: لا توجد حقول محددة، والمطلوب النص كاملًا
        if (mentioned.isEmpty() && rawWanted) fields = setOf(FieldType.RAW_TEXT)
        // أمر تجاهل صفحات فقط بدون تحديد حقول = كل الحقول
        if (fields.isEmpty() && skipWords.isNotEmpty()) fields = STRUCTURED

        return ParsedCommand(fields = fields, skipPageWords = skipWords, understood = fields.isNotEmpty())
    }

    private fun exclusionIndex(text: String): Int? {
        val phrases = exclusionPhrases.mapNotNull { text.indexOf(it).takeIf { i -> i >= 0 } }
        val words = exclusionWords.mapNotNull { indexOfWord(text, it) }
        return (phrases + words).minOrNull()
    }

    private fun hasWord(text: String, word: String): Boolean = indexOfWord(text, word) != null

    private fun indexOfWord(text: String, word: String): Int? =
        Regex("(?<!\\S)" + Regex.escape(word) + "(?!\\S)").find(text)?.range?.first
}
