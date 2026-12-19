package com.example.sde.domain

enum class SourceKind { PDF, IMAGES }

/**
 * مستند مصدر مستورد. الملفات منسوخة داخل مساحة التطبيق الخاصة،
 * فلا نعتمد على صلاحيات الوصول الخارجية بعد الاستيراد.
 *  - PDF: ملف واحد يحوي عدة صفحات.
 *  - IMAGES: كل ملف يمثل صفحة واحدة (مثلًا صفحات التصوير المتتالي).
 */
data class SourceDocument(
    val id: String,
    val name: String,
    val kind: SourceKind,
    val files: List<String>,
    val pageCount: Int,
) {
    init {
        require(pageCount > 0) { "pageCount must be positive" }
        require(files.isNotEmpty()) { "files must not be empty" }
    }
}

/** ينقل المستند إلى موضع أعلى (delta=-1) أو أسفل (delta=+1) دون تغيير بقية الترتيب. */
fun List<SourceDocument>.moved(id: String, delta: Int): List<SourceDocument> {
    val from = indexOfFirst { it.id == id }
    val to = from + delta
    if (from < 0 || to !in indices) return this
    return toMutableList().also { list ->
        val item = list.removeAt(from)
        list.add(to, item)
    }
}
