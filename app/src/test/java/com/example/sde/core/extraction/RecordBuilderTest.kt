package com.example.sde.core.extraction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordBuilderTest {

    private val pages = listOf(
        PageInput("a.pdf", 1, "الرقم القومي: 29801011234567\nالاسم: أحمد"),
        PageInput("a.pdf", 2, "الرقم القومي: 29801011234567\nالاسم: محمد"),
        PageInput("a.pdf", 3, "إلغاء"),
    )

    @Test
    fun skipsPagesAndFlagsDuplicates() {
        val out = RecordBuilder.build(pages, setOf(FieldType.NAME, FieldType.NATIONAL_ID), listOf("الغاء"))
        assertEquals(2, out.records.size)
        assertEquals(1, out.skippedPages)
        assertFalse(out.records[0].duplicate)
        assertTrue(out.records[1].duplicate)
    }

    @Test
    fun onlyRequestedFieldsAreExtracted() {
        val out = RecordBuilder.build(pages, setOf(FieldType.NAME), emptyList())
        assertEquals(setOf(FieldType.NAME), out.records[0].values.keys)
    }
}
