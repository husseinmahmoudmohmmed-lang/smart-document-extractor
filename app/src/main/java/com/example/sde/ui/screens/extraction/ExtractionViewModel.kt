package com.example.sde.ui.screens.extraction

import androidx.lifecycle.ViewModel
import com.example.sde.core.ocr.ExtractionCoordinator
import com.example.sde.core.ocr.PageJob
import com.example.sde.data.SourceRepository
import com.example.sde.domain.SourceDocument
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ExtractionViewModel @Inject constructor(
    private val sources: SourceRepository,
    private val coordinator: ExtractionCoordinator,
) : ViewModel() {

    val documents: StateFlow<List<SourceDocument>> = sources.documents
    val jobs: StateFlow<List<PageJob>> = coordinator.jobs

    fun start() = coordinator.start(sources.documents.value)

    fun retry(key: String) = coordinator.retry(key)
}
