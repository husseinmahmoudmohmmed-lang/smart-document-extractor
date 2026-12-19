package com.example.sde.ui.screens.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sde.ui.components.AppScaffold
import com.example.sde.ui.components.ComingSoonNote
import kotlinx.coroutines.launch

private val exportFormats = listOf("Excel (XLSX)", "Word (DOCX)", "PDF", "CSV")

@Composable
fun ExportFormatScreen(onBack: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    AppScaffold(title = "اختيار صيغة التصدير", onBack = onBack) { padding, snackbar ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            exportFormats.forEachIndexed { index, name ->
                Card(
                    onClick = { selected = index },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected == index) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == index, onClick = { selected = index })
                        Spacer(Modifier.width(12.dp))
                        Text(name, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            ComingSoonNote("التصدير الفعلي إلى الملفات يُنفَّذ في المرحلة الخامسة.")

            Button(
                onClick = {
                    val index = selected
                    scope.launch {
                        if (index == null) {
                            snackbar.showSnackbar("اختر صيغة التصدير أولًا")
                        } else {
                            snackbar.showSnackbar("التصدير إلى ${exportFormats[index]} يُفعَّل في المرحلة الخامسة")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("تصدير")
            }
        }
    }
}
