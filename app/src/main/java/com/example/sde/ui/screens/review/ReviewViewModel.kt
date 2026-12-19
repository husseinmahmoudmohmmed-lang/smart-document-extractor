package com.example.sde.ui.screens.review

import androidx.lifecycle.ViewModel
import com.example.sde.core.extraction.BuildOutcome
import com.example.sde.core.extraction.CommandParser
import com.example.sde.core.extraction.FieldType
import com.example.sde.core.extraction.PageInput
import com.example.sde.core.extraction.RecordBuilder
import com.example.sde.core.ocr.ExtractionCoordinator
import com.example.sde.core.ocr.JobStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed interface Applied {
    data class Ok(val fields: Set<FieldType>, val outcome: BuildOutcome, val note: String?) : Applied
    data class Error(val message: String) : Applied
}

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val coordinator: ExtractionCoordinator,
) : ViewModel() {

    private val _command = MutableStateFlow("")
    val command: StateFlow<String> = _command.asStateFlow()

    private val _applied = MutableStateFlow<Applied?>(null)
    val applied: StateFlow<Applied?> = _applied.asStateFlow()

    fun onCommandChange(text: String) {
        _command.value = text
    }

    fun applyCommand() {
        val raw = _command.value.trim()
        val parsed = CommandParser.parse(raw.ifBlank { "كل الحقول" })

        // إذا لم يفهم التطبيق الأمر، نعرض النص كاملًا بدل رسالة خطأ
        val fields = if (parsed.understood) parsed.fields else setOf(FieldType.RAW_TEXT)
        val note = if (parsed.understood) null else "لم أفهم الأمر بالكامل، فعرضت النص كما قرأه التطبيق."

        val pages = coordinator.jobs.value
            .filter { it.status == JobStatus.DONE }
            .mapNotNull { job ->
                job.result?.let { PageInput(job.documentName, job.pageNumber, it.text) }
            }
        if (pages.isEmpty()) {
            _applied.value = Applied.Error("لا توجد صفحات مستخرجة بعد. ارجع وابدأ الاستخراج أولًا.")
            return
        }

        val outcome = RecordBuilder.build(pages, fields, parsed.skipPageWords)
        _applied.value = Applied.Ok(fields, outcome, note)
    }
}
