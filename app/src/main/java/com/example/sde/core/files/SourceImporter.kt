package com.example.sde.core.files

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.sde.domain.SourceDocument
import com.example.sde.domain.SourceKind
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

class UnsupportedFormatException(val fileName: String) : Exception("unsupported format")
class CorruptFileException(val fileName: String) : Exception("corrupt file")

/**
 * ينسخ الملف المختار إلى مساحة التطبيق الخاصة ثم يتحقق من أنه صالح.
 * أي ملف فاشل يُحذف فورًا ولا يبقى منه شيء.
 */
@Singleton
class SourceImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storage: SourceStorage,
    private val renderer: DocumentRenderer,
) {
    suspend fun import(uri: Uri): Result<SourceDocument> = withContext(Dispatchers.IO) {
        val name = displayName(uri) ?: "مستند"
        val extension = resolveExtension(uri, name)
            ?: return@withContext Result.failure(UnsupportedFormatException(name))

        val target = storage.newFile(extension)
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("cannot open input stream")
            input.use { src -> target.outputStream().use { dst -> src.copyTo(dst) } }

            val document = if (extension == "pdf") {
                val pages = renderer.pdfPageCount(target)
                if (pages <= 0) throw CorruptFileException(name)
                SourceDocument(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    kind = SourceKind.PDF,
                    files = listOf(target.path),
                    pageCount = pages,
                )
            } else {
                if (!renderer.isDecodableImage(target)) throw CorruptFileException(name)
                SourceDocument(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    kind = SourceKind.IMAGES,
                    files = listOf(target.path),
                    pageCount = 1,
                )
            }
            Result.success(document)
        } catch (e: Exception) {
            target.delete()
            Result.failure(e)
        }
    }

    private fun displayName(uri: Uri): String? =
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }

    /** نوع الملف من MIME، وعند غيابه من امتداد الاسم. الأنواع غير المدعومة تُرفض. */
    private fun resolveExtension(uri: Uri, name: String): String? {
        val mime = context.contentResolver.getType(uri)?.lowercase()
        return when (mime) {
            "application/pdf" -> "pdf"
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            null, "application/octet-stream" -> fromName(name)
            else -> null
        }
    }

    private fun fromName(name: String): String? =
        when (name.substringAfterLast('.', "").lowercase()) {
            "pdf" -> "pdf"
            "jpg", "jpeg" -> "jpg"
            "png" -> "png"
            "webp" -> "webp"
            else -> null
        }
}
