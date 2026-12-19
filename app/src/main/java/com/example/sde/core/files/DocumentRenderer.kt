package com.example.sde.core.files

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.exifinterface.media.ExifInterface
import com.example.sde.domain.SourceDocument
import com.example.sde.domain.SourceKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

/**
 * يعرض صفحات المستندات كصور Bitmap للمعاينة.
 * يحترم اتجاه الصور من بيانات EXIF، ويصغّر الصور الكبيرة لتوفير الذاكرة.
 */
@Singleton
class DocumentRenderer @Inject constructor() {

    // PdfRenderer يسمح بفتح صفحة واحدة في وقت واحد، لذا نستخدم قفلًا عامًا
    private val pdfLock = Any()

    fun pdfPageCount(file: File): Int = synchronized(pdfLock) {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { it.pageCount }
        }
    }

    fun isDecodableImage(file: File): Boolean {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, opts)
        return opts.outWidth > 0 && opts.outHeight > 0
    }

    /** يعيد صورة الصفحة بحيث يكون أكبر بُعد فيها maxSide تقريبًا، أو null عند الفشل. */
    suspend fun renderPage(document: SourceDocument, pageIndex: Int, maxSide: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                when (document.kind) {
                    SourceKind.PDF -> renderPdfPage(File(document.files.first()), pageIndex, maxSide)
                    SourceKind.IMAGES -> document.files.getOrNull(pageIndex)
                        ?.let { decodeImage(File(it), maxSide) }
                }
            }.getOrNull()
        }

    private fun renderPdfPage(file: File, index: Int, maxSide: Int): Bitmap? = synchronized(pdfLock) {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                if (index !in 0 until renderer.pageCount) return@use null
                renderer.openPage(index).use { page ->
                    val scale = maxSide.toFloat() / max(page.width, page.height)
                    val w = (page.width * scale).toInt().coerceAtLeast(1)
                    val h = (page.height * scale).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }
        }
    }

    private fun decodeImage(file: File, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val longest = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (longest / (sample * 2) >= maxSide) sample *= 2

        val bitmap = BitmapFactory.decodeFile(
            file.path,
            BitmapFactory.Options().apply { inSampleSize = sample },
        ) ?: return null

        val degrees = readRotation(file)
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun readRotation(file: File): Float {
        val orientation = runCatching {
            ExifInterface(file.path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }
}
