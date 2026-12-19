package com.example.sde

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // PdfBox-Android يحتاج تحميل موارده (خرائط الترميز) قبل أول استخدام
        PDFBoxResourceLoader.init(applicationContext)
    }
}
