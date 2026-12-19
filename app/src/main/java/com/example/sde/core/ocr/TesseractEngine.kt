package com.example.sde.core.ocr

import android.graphics.Bitmap
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File

/**
 * غلاف رفيع حول Tesseract. ليس آمنًا للاستخدام المتزامن، لذا يُستخدم من مسار واحد فقط.
 */
class TesseractEngine private constructor(private val api: TessBaseAPI) : AutoCloseable {

    /** يتعرف على نص الصورة. pageSegMode: 3 تلقائي، 6 كتلة، 7 سطر واحد. */
    fun recognize(bitmap: Bitmap, pageSegMode: Int): RecognizedBlock {
        api.setPageSegMode(pageSegMode)
        api.setImage(bitmap)
        val text = api.getUTF8Text().orEmpty()
        val mean = api.meanConfidence().toFloat()
        val words = readWords()
        api.clear()
        return RecognizedBlock(text = text.trim(), meanConfidence = mean, words = words)
    }

    private fun readWords(): List<OcrWord> {
        val iterator = api.getResultIterator() ?: return emptyList()
        val words = ArrayList<OcrWord>()
        val level = TessBaseAPI.PageIteratorLevel.RIL_WORD
        do {
            val word = iterator.getUTF8Text(level)
            if (!word.isNullOrBlank()) {
                words += OcrWord(word.trim(), iterator.confidence(level))
            }
        } while (iterator.next(level))
        return words
    }

    override fun close() {
        api.recycle()
    }

    companion object {
        /** dataDir: المجلد الذي يحوي tessdata. اللغات: العربية مع الإنجليزية للأرقام واللاتينية. */
        fun create(dataDir: File, languages: String = "ara+eng"): TesseractEngine {
            val api = TessBaseAPI()
            if (!api.init(dataDir.path, languages)) {
                api.recycle()
                throw IllegalStateException("Tesseract initialization failed")
            }
            api.setVariable("preserve_interword_spaces", "1")
            return TesseractEngine(api)
        }
    }
}
