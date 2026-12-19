package com.example.sde.core.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.Closeable
import java.io.File

/** يقرأ النص المضمّن في ملفات PDF النصية، دون OCR. */
class PdfTextLayer private constructor(private val document: PDDocument) : Closeable {

    val pageCount: Int get() = document.numberOfPages

    fun textOf(pageIndex: Int): String {
        val stripper = PDFTextStripper()
        stripper.startPage = pageIndex + 1
        stripper.endPage = pageIndex + 1
        return stripper.getText(document).orEmpty()
    }

    override fun close() {
        document.close()
    }

    companion object {
        fun open(file: File): PdfTextLayer = PdfTextLayer(PDDocument.load(file))
    }
}
