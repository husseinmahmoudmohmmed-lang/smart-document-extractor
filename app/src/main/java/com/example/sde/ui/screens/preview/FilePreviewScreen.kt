package com.example.sde.ui.screens.preview

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sde.domain.SourceDocument
import com.example.sde.domain.SourceKind
import com.example.sde.ui.components.AppScaffold
import com.example.sde.ui.components.rememberImportLaunchers
import com.example.sde.ui.sources.ImportProgressBar
import com.example.sde.ui.sources.SourcesViewModel

@Composable
fun FilePreviewScreen(
    onBack: () -> Unit,
    onNext: () -> Unit,
    vm: SourcesViewModel = hiltViewModel(),
) {
    val documents by vm.documents.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val importers = rememberImportLaunchers { uris -> vm.importUris(uris) }
    var viewing by remember { mutableStateOf<SourceDocument?>(null) }

    AppScaffold(title = "معاينة الملفات", onBack = onBack) { padding, snackbar ->
        LaunchedEffect(Unit) {
            vm.messages.collect { snackbar.showSnackbar(it) }
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            progress?.let { ImportProgressBar(it) }

            if (documents.isEmpty()) {
                EmptyState(
                    onPickFiles = { importers.pickMany() },
                    onPickGallery = { importers.pickGallery() },
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(documents, key = { _, doc -> doc.id }) { index, doc ->
                        DocumentCard(
                            index = index,
                            total = documents.size,
                            document = doc,
                            vm = vm,
                            onOpen = { viewing = doc },
                            onUp = { vm.moveUp(doc.id) },
                            onDown = { vm.moveDown(doc.id) },
                            onDelete = { vm.remove(doc.id) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { importers.pickMany() },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("إضافة المزيد")
                }
                Button(
                    onClick = onNext,
                    enabled = documents.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("متابعة")
                }
            }
        }
    }

    viewing?.let { doc ->
        PageViewerDialog(document = doc, vm = vm, onDismiss = { viewing = null })
    }
}

@Composable
private fun EmptyState(
    onPickFiles: () -> Unit,
    onPickGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))
        Text("لم تُضف أي ملفات بعد", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "أضف ملفات PDF أو صورًا من الجهاز، أو التقط صورًا بالكاميرا من الشاشة الرئيسية.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onPickFiles, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("اختيار ملفات")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onPickGallery, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("استيراد صور من المعرض")
        }
    }
}

@Composable
private fun DocumentCard(
    index: Int,
    total: Int,
    document: SourceDocument,
    vm: SourcesViewModel,
    onOpen: () -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Thumbnail(document = document, vm = vm)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${kindLabel(document.kind)} • ${document.pageCount} صفحة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onUp, enabled = index > 0) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "نقل لأعلى")
            }
            IconButton(onClick = onDown, enabled = index < total - 1) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "نقل لأسفل")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "حذف")
            }
        }
    }
}

@Composable
private fun Thumbnail(document: SourceDocument, vm: SourcesViewModel) {
    val bitmap by produceState<Bitmap?>(initialValue = null, document.id) {
        value = vm.renderPage(document, 0, 240)
    }
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        val current = bitmap
        if (current != null) {
            Image(
                bitmap = current.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        }
    }
}

@Composable
private fun PageViewerDialog(
    document: SourceDocument,
    vm: SourcesViewModel,
    onDismiss: () -> Unit,
) {
    var page by remember(document.id) { mutableIntStateOf(0) }
    val bitmap by produceState<Bitmap?>(initialValue = null, document.id, page) {
        value = vm.renderPage(document, page, 1600)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp, max = 480.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val current = bitmap
                    if (current != null) {
                        Image(
                            bitmap = current.asImageBitmap(),
                            contentDescription = "الصفحة ${page + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        CircularProgressIndicator()
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // في واجهة RTL: زر "السابق" يظهر على اليمين ويشير لليمين تلقائيًا
                    IconButton(onClick = { page = page - 1 }, enabled = page > 0) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "الصفحة السابقة")
                    }
                    Text(
                        text = "${page + 1} / ${document.pageCount}",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    IconButton(
                        onClick = { page = page + 1 },
                        enabled = page < document.pageCount - 1,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "الصفحة التالية")
                    }
                }
            }
        }
    }
}

private fun kindLabel(kind: SourceKind): String = when (kind) {
    SourceKind.PDF -> "ملف PDF"
    SourceKind.IMAGES -> "صور"
}
