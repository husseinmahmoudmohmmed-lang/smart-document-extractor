package com.example.sde.ui.screens.camera

import androidx.lifecycle.ViewModel
import com.example.sde.core.files.SourceStorage
import com.example.sde.data.SourceRepository
import com.example.sde.domain.SourceDocument
import com.example.sde.domain.SourceKind
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

/**
 * صفحات الجلسة الحالية للتصوير. تتجمع الصفحات في مستند واحد عند الإنهاء.
 * إذا خرج المستخدم دون إنهاء، تُحذف الصفحات الملتقطة فورًا.
 */
@HiltViewModel
class CameraViewModel @Inject constructor(
    private val repository: SourceRepository,
    private val storage: SourceStorage,
) : ViewModel() {

    private val _pages = MutableStateFlow<List<String>>(emptyList())
    val pages: StateFlow<List<String>> = _pages.asStateFlow()

    fun newPageFile(): File = storage.newFile("jpg")

    fun addPage(path: String) {
        _pages.update { it + path }
    }

    fun finish() {
        val captured = _pages.value
        if (captured.isEmpty()) return
        val stamp = SimpleDateFormat("yyyy-MM-dd HH-mm", Locale.ENGLISH).format(Date())
        repository.add(
            SourceDocument(
                id = UUID.randomUUID().toString(),
                name = "مسح ضوئي $stamp",
                kind = SourceKind.IMAGES,
                files = captured,
                pageCount = captured.size,
            ),
        )
        _pages.value = emptyList()
    }

    override fun onCleared() {
        storage.delete(_pages.value)
        _pages.value = emptyList()
        super.onCleared()
    }
}
