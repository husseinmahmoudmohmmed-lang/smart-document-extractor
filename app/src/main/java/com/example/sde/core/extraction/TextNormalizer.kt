package com.example.sde.core.extraction

import com.example.sde.core.ocr.ArabicDigits

/**
 * يجهز النص للبحث فقط. كل حرف يُستبدل بحرف واحد، فيبقى الطول والفهارس كما هي،
 * وبذلك نستطيع البحث في النسخة المجهزة ثم قص القيمة من النص الأصلي.
 */
object TextNormalizer {
    fun forSearch(text: String): String {
        val digits = ArabicDigits.normalize(text)
        val out = StringBuilder(digits.length)
        for (c in digits) out.append(mapChar(c))
        return out.toString()
    }

    private fun mapChar(c: Char): Char = when (c) {
        'أ', 'إ', 'آ' -> 'ا'
        'ى' -> 'ي'
        'ة' -> 'ه'
        'ؤ' -> 'و'
        'ئ' -> 'ي'
        else -> Character.toLowerCase(c)
    }
}
