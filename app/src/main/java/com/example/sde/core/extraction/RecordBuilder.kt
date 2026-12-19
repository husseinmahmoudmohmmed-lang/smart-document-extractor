package com.example.sde.core.extraction

data class PageInput(val sourceName: String, val pageNumber: Int, val text: String)

/**
 * duplicate: السجل يحمل رقمًا قوميًا سبق ظهوره. لا نحذف أي سجل، فقط نعلّمه.
 */
data class ExtractedRecord(
    val sourceName: String,
    val pageNumber: Int,
    val values: Map<FieldType, FieldResult>,
    val duplicate: Boolean,
)

data class BuildOutcome(val records: List<ExtractedRecord>, val skippedPages: Int)

object RecordBuilder {

    fun build(pages: List<PageInput>, fields: Set<FieldType>, skipWords: List<String>): BuildOutcome {
        val ordered = FieldType.entries.filter { it in fields }
        val skipKeys = skipWords.map { TextNormalizer.forSearch(it) }.filter { it.isNotEmpty() }
        val seenIds = mutableSetOf<String>()
        val records = mutableListOf<ExtractedRecord>()
        var skipped = 0

        for (page in pages) {
            val search = TextNormalizer.forSearch(page.text)
            if (skipKeys.any { search.contains(it) }) {
                skipped++
                continue
            }
            val id = FieldExtractor.extract(page.text, FieldType.NATIONAL_ID)
                .takeIf { it.status == FieldStatus.FOUND }?.value
            val duplicate = id != null && !seenIds.add(id)
            val values = ordered.associateWith { FieldExtractor.extract(page.text, it) }
            records += ExtractedRecord(page.sourceName, page.pageNumber, values, duplicate)
        }
        return BuildOutcome(records, skipped)
    }
}
