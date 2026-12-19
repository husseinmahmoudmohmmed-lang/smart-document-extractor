# قواعد ProGuard/R8 للمكتبات التي تعتمد على الانعكاس (Reflection) ستُضاف في المراحل اللاحقة
# مثل PdfBox-Android و Tesseract. لا تُسجَّل فيها أي بيانات حساسة.

# Tesseract4Android: واجهة JNI تُستدعى من الكود الأصلي
-keep class com.googlecode.tesseract.android.** { *; }
# PdfBox-Android
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn com.tom_roush.pdfbox.**
-dontwarn org.bouncycastle.**
