package com.example.sde.core.extraction

import org.junit.Assert.assertEquals
import org.junit.Test

class FieldExtractorTest {

    @Test
    fun findsNationalIdLatinDigits() {
        val r = FieldExtractor.extract("الرقم القومي: 29801011234567", FieldType.NATIONAL_ID)
        assertEquals(FieldStatus.FOUND, r.status)
        assertEquals("29801011234567", r.value)
    }

    @Test
    fun findsNationalIdArabicDigits() {
        val r = FieldExtractor.extract("الرقم القومي ٢٩٨٠١٠١١٢٣٤٥٦٧", FieldType.NATIONAL_ID)
        assertEquals(FieldStatus.FOUND, r.status)
        assertEquals("29801011234567", r.value)
    }

    @Test
    fun twoDifferentIdsNeedReview() {
        val r = FieldExtractor.extract("29801011234567 و 30001011234567", FieldType.NATIONAL_ID)
        assertEquals(FieldStatus.REVIEW, r.status)
    }

    @Test
    fun findsEgyptianPhone() {
        val r = FieldExtractor.extract("الموبايل 01012345678", FieldType.PHONE)
        assertEquals(FieldStatus.FOUND, r.status)
        assertEquals("01012345678", r.value)
    }

    @Test
    fun nameAfterLabelKeepsArabicLetters() {
        val r = FieldExtractor.extract("الاسم: أحمد محمد علي", FieldType.NAME)
        assertEquals(FieldStatus.FOUND, r.status)
        assertEquals("أحمد محمد علي", r.value)
    }

    @Test
    fun nameOnNextLineAfterLabelAlone() {
        val r = FieldExtractor.extract("الاسم\nأحمد محمد علي\nالعنوان: القاهرة", FieldType.NAME)
        assertEquals(FieldStatus.FOUND, r.status)
        assertEquals("أحمد محمد علي", r.value)
    }

    @Test
    fun missingFieldIsNotInvented() {
        val r = FieldExtractor.extract("لا يوجد شيء هنا", FieldType.NAME)
        assertEquals(FieldStatus.MISSING, r.status)
        assertEquals(null, r.value)
    }

    @Test
    fun amountReadsNumberAfterLabel() {
        val r = FieldExtractor.extract("المبلغ: ١٥٠٫٥٠ جنيه", FieldType.AMOUNT)
        assertEquals(FieldStatus.FOUND, r.status)
        assertEquals("150.50", r.value)
    }

    @Test
    fun rawTextReturnsWholeText() {
        val r = FieldExtractor.extract("سطر أول\nسطر ثاني", FieldType.RAW_TEXT)
        assertEquals(FieldStatus.FOUND, r.status)
        assertEquals("سطر أول\nسطر ثاني", r.value)
    }
}
