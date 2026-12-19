package com.example.sde.data

import com.example.sde.core.files.SourceStorage
import com.example.sde.domain.SourceDocument
import com.example.sde.domain.moved
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * قائمة المستندات المصدرية في الجلسة الحالية. ستُحفظ في Room في المرحلة السابعة.
 */
@Singleton
class SourceRepository @Inject constructor(
    private val storage: SourceStorage,
) {
    private val _documents = MutableStateFlow<List<SourceDocument>>(emptyList())
    val documents: StateFlow<List<SourceDocument>> = _documents.asStateFlow()

    fun add(document: SourceDocument) {
        _documents.update { it + document }
    }

    fun remove(id: String) {
        val target = _documents.value.firstOrNull { it.id == id } ?: return
        _documents.update { list -> list.filterNot { it.id == id } }
        storage.delete(target.files)
    }

    fun move(id: String, delta: Int) {
        _documents.update { it.moved(id, delta) }
    }
}
