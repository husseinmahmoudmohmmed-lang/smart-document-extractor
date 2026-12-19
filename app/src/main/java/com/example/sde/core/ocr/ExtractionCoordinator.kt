package com.example.sde.core.ocr

import android.graphics.Bitmap
import com.example.sde.core.files.DocumentRenderer
import com.example.sde.core.pdf.PdfTextLayer
import com.example.sde.domain.SourceDocument
import com.example.sde.domain.SourceKind
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

enum class JobStatus { PENDING, RUNNING, DONE, FAILED }

data class PageJob(
    val key: String,
    val documentId: String,
    val documentName: String,
    val pageIndex: Int,
    val status: JobStatus = JobStatus.PENDING,
    val result: OcrPageResult? = null,
    val error: String? = null,
) {
    val pageNumber: Int get() = pageIndex + 1
}

class OcrUnavailableException : Exception("OCR engine unavailable")

/**
 * ينفذ معالجة الصفحات واحدة تلو الأخرى في الخلفية، ويحدّث حالة كل صفحة.
 * الحالة في الذاكرة فقط، وتبقى حتى تبدأ عملية جديدة.
 *
 * لماذا تسلسلية؟ محرك Tesseract ليس آمنًا للتشغيل المتوازي، والذاكرة محدودة على الهواتف.
 */
@Singleton
class ExtractionCoordinator @Inject constructor(
    @ApplicationContext private val context: android.content.Context,
    private val renderer: DocumentRenderer,
    private val installer: TessdataInstaller,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()
    private var runJob: Job? = null
    private val documents = ConcurrentHashMap<String, SourceDocument>()

    private val _jobs = MutableStateFlow<List<PageJob>>(emptyList())
    val jobs: StateFlow<List<PageJob>> = _jobs.asStateFlow()

    /** يبدأ معالجة كل صفحات المستندات، ويلغي أي معالجة سابقة لم تكتمل. */
    fun start(sources: List<SourceDocument>) {
        runJob?.cancel()
        documents.clear()
        sources.forEach { documents[it.id] = it }
        val pages = sources.flatMap { doc ->
            (0 until doc.pageCount).map { page ->
                PageJob(key(doc.id, page), doc.id, doc.name, page)
            }
        }
        _jobs.value = pages
        enqueue(pages.map { it.key })
    }

    /** يعيد معالجة صفحة واحدة فشلت أو تريد إعادة تحليلها. */
    fun retry(key: String) {
        enqueue(listOf(key))
    }

    private fun enqueue(keys: List<String>) {
        updateJobs { list ->
            list.map { if (it.key in keys) it.copy(status = JobStatus.PENDING, error = null) else it }
        }
        runJob = scope.launch { mutex.withLock { processAll(keys) } }
    }

    private suspend fun processAll(keys: List<String>) {
        var layer: PdfTextLayer? = null
        var layerDocId: String? = null
        var engine: TesseractEngine? = null
        try {
            for (key in keys) {
                val job = _jobs.value.firstOrNull { it.key == key } ?: continue
                val doc = documents[job.documentId] ?: continue

                updateJobs { list -> list.map { if (it.key == key) it.copy(status = JobStatus.RUNNING) else it } }
                try {
                    // نص PDF المضمّن أولًا، وإن كان فارغًا نلجأ إلى OCR
                    if (doc.kind == SourceKind.PDF && layerDocId != doc.id) {
                        layer?.close()
                        layer = PdfTextLayer.open(File(doc.files.first()))
                        layerDocId = doc.id
                    }
                    val embedded = if (doc.kind == SourceKind.PDF) {
                        layer?.textOf(job.pageIndex).orEmpty()
                    } else {
                        ""
                    }

                    val result = if (embedded.trim().length >= TEXT_LAYER_MIN_CHARS) {
                        textLayerResult(embedded)
                    } else {
                        val eng = engine ?: createEngine().also { engine = it }
                        val bitmap = renderer.renderPage(doc, job.pageIndex, RENDER_SIDE)
                            ?: throw IllegalStateException("render failed")
                        try {
                            withContext(Dispatchers.Default) { OcrPipeline(eng).recognizePage(bitmap) }
                        } finally {
                            bitmap.recycle()
                        }
                    }

                    updateJobs { list ->
                        list.map { if (it.key == key) it.copy(status = JobStatus.DONE, result = result) else it }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val message = if (e is OcrUnavailableException) {
                        "محرك OCR غير جاهز. تأكد من وجود ملفات اللغة."
                    } else {
                        "تعذرت معالجة هذه الصفحة"
                    }
                    updateJobs { list ->
                        list.map { if (it.key == key) it.copy(status = JobStatus.FAILED, error = message) else it }
                    }
                }
            }
        } finally {
            layer?.close()
            engine?.close()
        }
    }

    private suspend fun createEngine(): TesseractEngine = withContext(Dispatchers.IO) {
        try {
            TesseractEngine.create(installer.ensureInstalled())
        } catch (e: Exception) {
            throw OcrUnavailableException()
        }
    }

    private fun textLayerResult(raw: String): OcrPageResult {
        val text = raw.trim()
        return OcrPageResult(
            method = PageMethod.TEXT_LAYER,
            text = text,
            normalizedText = ArabicDigits.normalize(text),
            tables = emptyList(),
            meanConfidence = null,
            wordCount = text.split(Regex("\\s+")).count { it.isNotBlank() },
            lowConfidenceWords = 0,
            skewDegrees = 0f,
        )
    }

    private fun updateJobs(transform: (List<PageJob>) -> List<PageJob>) {
        _jobs.update(transform)
    }

    private fun key(documentId: String, page: Int) = "$documentId#$page"

    companion object {
        private const val TEXT_LAYER_MIN_CHARS = 25
        /** أكبر بُعد عند تحويل صفحة PDF المصوّرة إلى صورة للـ OCR. */
        private const val RENDER_SIDE = 2400
    }
}
