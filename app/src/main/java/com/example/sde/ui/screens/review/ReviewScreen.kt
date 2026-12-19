package com.example.sde.ui.screens.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sde.core.extraction.ExtractedRecord
import com.example.sde.core.extraction.FieldResult
import com.example.sde.core.extraction.FieldStatus
import com.example.sde.ui.components.AppScaffold

private val examples = listOf(
    "استخرج الاسم والرقم القومي بس",
    "تجاهل الملاحظات",
    "اقرأ كل النص",
    "تجاهل الصفحات اللي فيها كلمة إلغاء",
)

@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    onNext: () -> Unit,
    vm: ReviewViewModel = hiltViewModel(),
) {
    val command by vm.command.collectAsStateWithLifecycle()
    val applied by vm.applied.collectAsStateWithLifecycle()

    AppScaffold(title = "مراجعة البيانات", onBack = onBack) { padding, _ ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            OutlinedTextField(
                value = command,
                onValueChange = vm::onCommandChange,
                label = { Text("اكتب ما تريد استخراجه") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Spacer(Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(examples) { example ->
                    AssistChip(
                        onClick = { vm.onCommandChange(example) },
                        label = { Text(example) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            Button(onClick = { vm.applyCommand() }, modifier = Modifier.fillMaxWidth()) {
                Text("تطبيق الأمر")
            }
            Spacer(Modifier.height(12.dp))

            when (val result = applied) {
                null -> Text(
                    "اكتب أمرك واضغط تطبيق. إذا تركته فارغًا، تُستخرج كل الحقول.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                is Applied.Error -> Text(
                    result.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                is Applied.Ok -> {
                    result.note?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        "تم استخراج ${result.outcome.records.size} سجل، وتم تجاهل ${result.outcome.skippedPages} صفحة.",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(result.outcome.records) { record -> RecordCard(record) }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text("متابعة إلى صيغة التصدير")
            }
        }
    }
}

@Composable
private fun RecordCard(record: ExtractedRecord) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${record.sourceName} — صفحة ${record.pageNumber}",
                style = MaterialTheme.typography.titleSmall,
            )
            if (record.duplicate) {
                Text(
                    "سجل مكرر: الرقم القومي موجود في سجل سابق",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(6.dp))
            record.values.forEach { (field, result) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        field.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = resultText(result),
                        style = MaterialTheme.typography.bodyMedium,
                        color = resultColor(result.status),
                        modifier = Modifier.weight(1.5f),
                    )
                }
            }
        }
    }
}

private fun resultText(result: FieldResult): String = when (result.status) {
    FieldStatus.FOUND -> result.value.orEmpty()
    FieldStatus.REVIEW -> "${result.value.orEmpty()} (يحتاج مراجعة)"
    FieldStatus.MISSING -> "غير موجود"
}

@Composable
private fun resultColor(status: FieldStatus) = when (status) {
    FieldStatus.FOUND -> MaterialTheme.colorScheme.onSurface
    FieldStatus.REVIEW -> MaterialTheme.colorScheme.tertiary
    FieldStatus.MISSING -> MaterialTheme.colorScheme.error
}
