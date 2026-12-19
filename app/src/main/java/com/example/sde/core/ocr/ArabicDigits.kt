package com.example.sde.core.ocr

/**
 * تطبيع الأرقام: ٠-٩ (العربية-الهندية) و۰-۹ (الفارسية) تُحوَّل إلى 0-9 اللاتينية.
 * الفاصلة العشرية العربية ٫ تُحوَّل إلى نقطة. باقي النص لا يتغير.
 */
object ArabicDigits {
    fun normalize(text: String): String {
        val out = StringBuilder(text.length)
        for (ch in text) {
            out.append(
                when (ch) {
                    in '\u0660'..'\u0669' -> '0' + (ch - '\u0660')
                    in '\u06F0'..'\u06F9' -> '0' + (ch - '\u06F0')
                    '\u066B' -> '.'
                    else -> ch
                },
            )
        }
        return out.toString()
    }
}
