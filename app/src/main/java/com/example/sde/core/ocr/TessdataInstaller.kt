package com.example.sde.core.ocr

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ينسخ ملفات اللغة من assets إلى مساحة التطبيق، لأن Tesseract يقرأها من مسار ملف حقيقي.
 * يعيد المجلد الذي يحوي المجلد الفرعي tessdata.
 */
@Singleton
class TessdataInstaller @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun ensureInstalled(): File {
        val root = context.filesDir
        val dir = File(root, "tessdata").apply { mkdirs() }
        val names = context.assets.list("tessdata").orEmpty()
            .filter { it.endsWith(".traineddata") }

        for (name in names) {
            val target = File(dir, name)
            if (target.exists() && target.length() > 0) continue
            // نكتب إلى ملف مؤقت ثم نعيد التسمية، حتى لا يبقى ملف ناقص بعد انقطاع
            val temp = File(dir, "$name.part")
            context.assets.open("tessdata/$name").use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            if (!temp.renameTo(target)) throw IllegalStateException("cannot install $name")
        }
        check(File(dir, "ara.traineddata").exists()) { "Arabic language data missing" }
        return root
    }
}
