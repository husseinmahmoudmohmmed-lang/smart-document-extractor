package com.example.sde.ui.sources

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sde.core.files.DocumentRenderer
import com.example.sde.core.files.SourceImporter
import com.example.sde.data.SourceRepository
import com.example.sde.domain.SourceDocument
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ImportProgress(val current: Int, val total: Int) {
    /** نسبة ما أُنجز قبل الملف الحالي. */
    val fraction: Float get() = (current - 1).toFloat() / total.coerceAtLeast(1)
}

/**
 * يدير الاستيراد وقائمة المصادر. مشترك بين شاشة الرئيسية وشاشة المعاينة
 * لأن الحالة محفوظة في المستودع (singleton)، فلا تضيع عند التنقل.
 */
@HiltViewModel
class SourcesViewModel @Inject constructor(
    private val repository: SourceRepository,
    private val importer: SourceImporter,
    private val renderer: DocumentRenderer,
) : ViewModel() {

    val documents: StateFlow<List<SourceDocument>> = repository.documents

    private val _progress = MutableStateFlow<ImportProgress?>(null)
    val progress: StateFlow<ImportProgress?> = _progress.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    /** يستورد الملفات واحدًا تلو الآخر ويبلغ التقدم. onFinished يُستدعى إذا نجح ملف واحد على الأقل. */
    fun importUris(uris: List<Uri>, onFinished: (added: Int) -> Unit = {}) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            var added = 0
            var failed = 0
            uris.forEachIndexed { index, uri ->
                _progress.value = ImportProgress(current = index + 1, total = uris.size)
                importer.import(uri)
                    .onSuccess {
                        repository.add(it)
                        added++
                    }
                    .onFailure { failed++ }
            }
            _progress.value = null
            if (failed > 0) {
                _messages.emit("تعذر استيراد $failed ملف. الأنواع المدعومة: PDF وJPG وPNG وWEBP")
            }
            if (added > 0) onFinished(added)
        }
    }

    fun moveUp(id: String) = repository.move(id, -1)
    fun moveDown(id: String) = repository.move(id, +1)
    fun remove(id: String) = repository.remove(id)

    suspend fun renderPage(document: SourceDocument, pageIndex: Int, maxSide: Int): Bitmap? =
        renderer.renderPage(document, pageIndex, maxSide)
}
