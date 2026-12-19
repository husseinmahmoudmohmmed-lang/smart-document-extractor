package com.example.sde.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sde.ui.components.AppScaffold
import com.example.sde.ui.components.rememberImportLaunchers
import com.example.sde.ui.navigation.Route
import com.example.sde.ui.sources.ImportProgressBar
import com.example.sde.ui.sources.SourcesViewModel

@Composable
fun HomeScreen(
    onNewFileExtraction: () -> Unit,
    onTemplateExtraction: () -> Unit,
    onHistory: () -> Unit,
    onCamera: () -> Unit,
    onImported: () -> Unit,
    vm: SourcesViewModel = hiltViewModel(),
) {
    val progress by vm.progress.collectAsStateWithLifecycle()
    val importers = rememberImportLaunchers { uris ->
        vm.importUris(uris) { onImported() }
    }

    AppScaffold(
        title = Route.Home.title,
        onBack = null,
        actions = {
            IconButton(onClick = onHistory) {
                Icon(Icons.Default.History, contentDescription = "سجل العمليات")
            }
        },
    ) { padding, snackbar ->
        LaunchedEffect(Unit) {
            vm.messages.collect { snackbar.showSnackbar(it) }
        }

        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            progress?.let { p -> item { ImportProgressBar(p) } }

            item { SectionTitle("القسم الأول: استخراج البيانات وإنشاء ملف جديد") }
            item {
                ModeCard(
                    icon = Icons.Default.Description,
                    title = "استخراج البيانات وإنشاء ملف جديد",
                    subtitle = "اقرأ الصور وملفات PDF واستخرج البيانات ثم صدّرها إلى Excel أو Word أو PDF أو CSV",
                    onClick = onNewFileExtraction,
                )
            }

            item { Spacer(Modifier.height(8.dp)) }
            item { SectionTitle("القسم الثاني: استخراج البيانات وتعبئة قالب موجود") }
            item {
                ModeCard(
                    icon = Icons.Default.TableChart,
                    title = "استخراج البيانات وتعبئة قالب موجود",
                    subtitle = "اختر قالبًا من Excel أو Word أو PDF وعبّئه بالبيانات دون تعديل الملف الأصلي",
                    onClick = onTemplateExtraction,
                )
            }

            item { Spacer(Modifier.height(8.dp)) }
            item { SectionTitle("إضافة مصادر الملفات") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ActionTile(
                        icon = Icons.Default.FileOpen,
                        label = "اختيار ملف",
                        modifier = Modifier.weight(1f),
                        onClick = { importers.pickOne() },
                    )
                    ActionTile(
                        icon = Icons.Default.CameraAlt,
                        label = "فتح الكاميرا",
                        modifier = Modifier.weight(1f),
                        onClick = onCamera,
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ActionTile(
                        icon = Icons.Default.PhotoLibrary,
                        label = "استيراد صور",
                        modifier = Modifier.weight(1f),
                        onClick = { importers.pickGallery() },
                    )
                    ActionTile(
                        icon = Icons.Default.AddPhotoAlternate,
                        label = "إضافة ملفات متعددة",
                        modifier = Modifier.weight(1f),
                        onClick = { importers.pickMany() },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun ModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ActionTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 88.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = null)
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}
