package com.example.sde.ui.navigation

/**
 * كل شاشات التطبيق. المسارات ثابتة ومعرّفة في مكان واحد.
 */
sealed class Route(val path: String, val title: String) {
    data object Home : Route("home", "مستخرج المستندات الذكي")
    data object Camera : Route("camera", "التصوير")
    data object FilePreview : Route("preview", "معاينة الملفات")
    data object Extraction : Route("extraction", "استخراج البيانات")
    data object Review : Route("review", "مراجعة البيانات")
    data object ExportFormat : Route("export", "صيغة التصدير")
    data object TemplatePicker : Route("template", "اختيار القالب")
    data object FieldMapping : Route("mapping", "ربط الحقول")
    data object FinalPreview : Route("final_preview", "المعاينة النهائية")
    data object History : Route("history", "سجل العمليات")

    companion object {
        val all: List<Route> = listOf(
            Home, Camera, FilePreview, Extraction, Review, ExportFormat,
            TemplatePicker, FieldMapping, FinalPreview, History,
        )
    }
}
