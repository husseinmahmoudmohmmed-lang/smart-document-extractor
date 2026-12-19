package com.example.sde.core.extraction

enum class FieldStatus { FOUND, REVIEW, MISSING }

/**
 * value: القيمة المستخرجة (null إذا لم توجد).
 * FOUND: قيمة واحدة واضحة.
 * REVIEW: أكثر من قيمة محتملة، أو قيمة لا تبدو صحيحة. تُعرض للمستخدم ولا تُحذف.
 * MISSING: لم تُعثر على الحقل، ولا نخمّن قيمة.
 */
data class FieldResult(val value: String?, val status: FieldStatus)

object FieldExtractor {

    private val NATIONAL_ID = Regex("(?<!\\d)\\d{14}(?!\\d)")
    private val PHONE = Regex("(?<!\\d)01[0125]\\d{8}(?!\\d)")
    private val DATE = Regex("(?<!\\d)\\d{1,2}[/\\-.]\\d{1,2}[/\\-.]\\d{2,4}(?!\\d)")
    private val AMOUNT_VALUE = Regex("^\\d+(?:[.,]\\d{1,2})?")
    private val TRIM_CHARS = charArrayOf(' ', ':', '-', '–', '،', '\t')

    fun extract(original: String, field: FieldType): FieldResult {
        val search = TextNormalizer.forSearch(original)
        return when (field) {
            FieldType.RAW_TEXT -> original.trim().takeIf { it.isNotEmpty() }
                ?.let { FieldResult(it, FieldStatus.FOUND) }
                ?: FieldResult(null, FieldStatus.MISSING)
            FieldType.NATIONAL_ID -> byPattern(search, NATIONAL_ID) { it.startsWith("2") || it.startsWith("3") }
            FieldType.PHONE -> byPattern(search, PHONE) { true }
            FieldType.DATE -> byPattern(search, DATE) { true }
            FieldType.AMOUNT -> byLabel(original, search, field) { _, s -> AMOUNT_VALUE.find(s.trimStart())?.value }
            FieldType.NAME, FieldType.ADDRESS, FieldType.NOTES ->
                byLabel(original, search, field) { o, _ -> o.takeIf { v -> v.any { it.isLetter() } } }
        }
    }

    private fun byPattern(search: String, regex: Regex, valid: (String) -> Boolean): FieldResult {
        val found = regex.findAll(search).map { it.value }.distinct().toList()
        return when {
            found.isEmpty() -> FieldResult(null, FieldStatus.MISSING)
            found.size == 1 && valid(found[0]) -> FieldResult(found[0], FieldStatus.FOUND)
            else -> FieldResult(found[0], FieldStatus.REVIEW)
        }
    }

    /**
     * يبحث عن كلمة الحقل في السطر ويأخذ ما بعدها كقيمة.
     * إذا كان السطر يحوي الكلمة فقط (مثل بطاقة الهوية)، تُؤخذ القيمة من السطر التالي.
     */
    private fun byLabel(
        original: String,
        search: String,
        field: FieldType,
        transform: (originalValue: String, searchValue: String) -> String?,
    ): FieldResult {
        val origLines = original.lines()
        val searchLines = search.lines()
        val candidates = mutableListOf<String>()

        for (i in searchLines.indices) {
            for (kw in field.keywords) {
                val key = TextNormalizer.forSearch(kw)
                val idx = searchLines[i].indexOf(key)
                if (idx < 0) continue
                val from = idx + key.length
                val origRest = origLines[i].substring(from).trimStart(*TRIM_CHARS).trimEnd()
                val searchRest = searchLines[i].substring(from).trimStart(*TRIM_CHARS)

                if (origRest.isNotEmpty()) {
                    transform(origRest, searchRest)?.let { candidates += it.trim() }
                } else if (i + 1 < searchLines.size && !searchLines[i + 1].contains(':')) {
                    // السطر التالي لا يحوي عنوانًا آخر (مثل "العنوان:")، فنأخذ قيمته
                    val nextOrig = origLines[i + 1].trim()
                    val nextSearch = searchLines[i + 1].trim()
                    transform(nextOrig, nextSearch)?.let { candidates += it.trim() }
                }
                break
            }
        }

        val distinct = candidates.filter { it.isNotEmpty() }.distinct()
        return when {
            distinct.isEmpty() -> FieldResult(null, FieldStatus.MISSING)
            distinct.size == 1 -> FieldResult(distinct[0], FieldStatus.FOUND)
            else -> FieldResult(distinct[0], FieldStatus.REVIEW)
        }
    }
}
