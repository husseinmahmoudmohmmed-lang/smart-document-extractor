package com.example.sde.ui.screens.extraction

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sde.core.ocr.JobStatus
import com.example.sde.core.ocr.OcrPageResult
import com.example.sde.core.ocr.PageJob
import com.example.sde.core.ocr.PageMethod
import com.example.sde.ui.components.AppScaffold
import kotlin.math.roundToInt

private const val PREVIEW_CHARS = 300

@Composable
fun ExtractionScreen(
    onBack: () -> Unit,
    onNext: () -> Unit,
    vm: ExtractionViewModel = hiltViewModel(),
) {
    val jobs by vm.jobs.collectAsStateWithLifecycle()
    val documents by vm.documents.collectAsStateWithLifecycle()

    val running = jobs.any { it.status == JobStatus.RUNNING || it.status == JobStatus.PENDING }
    val done = jobs.count { it.status == JobStatus.DONE }
    val failed = jobs.count { it.status == JobStatus.FAILED }
    val finished = done + failed

    AppScaffold(title = "استخراج البيانات", onBack = onBack) { padding, _ ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (jobs.isEmpty()) {
                            "لم تبدأ المعالجة بعد"
                        } else {
                            "تمت معالجة $finished من ${jobs.size} صفحة" +
                                if (failed > 0) "، فشلت $failed" else ""
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    if (jobs.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { finished.toFloat() / jobs.size },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (jobs.isEmpty()) {
                EmptyHint(hasSources = documents.isNotEmpty())
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(jobs, key = { it.key }) { job ->
                        PageCard(job = job, onRetry = { vm.retry(job.key) })
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { vm.start() },
                    enabled = !running && documents.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Text(if (jobs.isEmpty()) "بدء الاستخراج" else "إعادة المعالجة من البداية")
                }
                if (failed > 0) {
                    OutlinedButton(
                        onClick = { jobs.filter { it.status == JobStatus.FAILED }.forEach { vm.retry(it.key) } },
                        enabled = !running,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("إعادة الصفحات الفاشلة فقط")
                    }
                }
                OutlinedButton(
                    onClick = onNext,
                    enabled = !running && done > 0,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("متابعة إلى المراجعة")
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(hasSources: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (hasSources) {
                "اضغط \"بدء الاستخراج\" لقراءة الملفات المختارة."
            } else {
                "لا توجد ملفات. ارجع إلى الرئيسية وأضف ملفات أولًا."
            },
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun PageCard(job: PageJob, onRetry: () -> Unit) {
    var expanded by rememberSaveable(job.key) { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${job.documentName} — صفحة ${job.pageNumber}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                StatusLabel(job.status)
            }

            job.result?.let { result ->
                Spacer(Modifier.height(8.dp))
                ResultDetails(result = result, expanded = expanded, onToggle = { expanded = !expanded })
            }

            job.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            if (job.status == JobStatus.FAILED) {
                TextButton(onClick = onRetry) { Text("إعادة المعالجة") }
            }
        }
    }
}

@Composable
private fun StatusLabel(status: JobStatus) {
    val (label, color) = when (status) {
        JobStatus.PENDING -> "في الانتظار" to MaterialTheme.colorScheme.onSurfaceVariant
        JobStatus.RUNNING -> "جارٍ المعالجة" to MaterialTheme.colorScheme.primary
        JobStatus.DONE -> "تمت" to MaterialTheme.colorScheme.primary
        JobStatus.FAILED -> "فشلت" to MaterialTheme.colorScheme.error
    }
    Text(text = label, color = color, style = MaterialTheme.typography.labelLarge)
}

@Composable
private fun ResultDetails(result: OcrPageResult, expanded: Boolean, onToggle: () -> Unit) {
    val methodLabel = if (result.method == PageMethod.TEXT_LAYER) {
        "نص مضمّن في الملف"
    } else {
        "تعرف ضوئي (OCR)"
    }
    Text(methodLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

    result.meanConfidence?.let {
        Text("الثقة: ${it.roundToInt()}%", style = MaterialTheme.typography.bodySmall)
    }
    Text(
        "الكلمات: ${result.wordCount}" +
            if (result.method == PageMethod.OCR) "، منخفضة الثقة: ${result.lowConfidenceWords}" else "",
        style = MaterialTheme.typography.bodySmall,
    )
    if (result.needsReview) {
        Text(
            "يحتاج مراجعة يدوية",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelLarge,
        )
    }

    result.tables.forEachIndexed { index, table ->
        Spacer(Modifier.height(8.dp))
        Text(
            "جدول ${index + 1}: ${table.rowCount} صفوف × ${table.columnCount} أعمدة",
            style = MaterialTheme.typography.labelLarge,
        )
        // الجدول يُعرض بترتيب فيزيائي من اليسار لليمين كما في الصفحة الأصلية
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column {
                table.rows.take(MAX_TABLE_PREVIEW_ROWS).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        row.forEach { cell ->
                            Text(
                                text = cell,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    .padding(4.dp),
                            )
                        }
                    }
                }
                if (table.rows.size > MAX_TABLE_PREVIEW_ROWS) {
                    Text(
                        "… ${table.rows.size - MAX_TABLE_PREVIEW_ROWS} صفوف أخرى",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }

    if (result.text.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        val shown = if (expanded || result.text.length <= PREVIEW_CHARS) {
            result.text
        } else {
            result.text.take(PREVIEW_CHARS) + "…"
        }
        Text(text = shown, style = MaterialTheme.typography.bodyMedium)
        if (result.text.length > PREVIEW_CHARS) {
            TextButton(onClick = onToggle) {
                Text(if (expanded) "إخفاء النص" else "عرض النص كاملًا")
            }
        }
    }
}

private const val MAX_TABLE_PREVIEW_ROWS = 6
