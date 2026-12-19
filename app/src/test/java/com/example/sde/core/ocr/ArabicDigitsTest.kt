package com.example.sde.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Test

class ArabicDigitsTest {
    @Test
    fun convertsArabicIndicDigits() {
        assertEquals("0123456789", ArabicDigits.normalize("٠١٢٣٤٥٦٧٨٩"))
    }

    @Test
    fun convertsPersianDigits() {
        assertEquals("123", ArabicDigits.normalize("۱۲۳"))
    }

    @Test
    fun keepsArabicTextAndLatinDigitsUnchanged() {
        assertEquals("الرقم القومي 29801011234567", ArabicDigits.normalize("الرقم القومي 29801011234567"))
    }

    @Test
    fun convertsArabicDecimalSeparator() {
        assertEquals("12.5", ArabicDigits.normalize("١٢٫٥"))
    }
}
