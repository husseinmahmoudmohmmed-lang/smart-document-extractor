package com.example.sde.core.files

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * مكان تخزين الملفات المستوردة داخل مساحة التطبيق الخاصة فقط.
 * لا تُنسخ الملفات إلى مجلدات عامة، وتُحذف عند إزالتها من الجلسة.
 */
@Singleton
class SourceStorage @Inject constructor(
    @ApplicationContext context: Context,
) {
    val directory: File = File(context.filesDir, "imports").apply { mkdirs() }

    fun newFile(extension: String): File =
        File(directory, "${UUID.randomUUID()}.$extension")

    /** يحذف الملفات داخل مجلد الاستيراد فقط، كإجراء أمان إضافي. */
    fun delete(paths: List<String>) {
        paths.forEach { path ->
            val file = File(path)
            if (file.parentFile == directory) file.delete()
        }
    }
}
