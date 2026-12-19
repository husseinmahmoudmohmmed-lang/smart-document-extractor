package com.example.sde.core.extraction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandParserTest {

    private val structured = FieldType.entries.toSet() - FieldType.RAW_TEXT

    @Test
    fun onlyModeSelectsMentionedFields() {
        val p = CommandParser.parse("استخرج الاسم والرقم القومي بس")
        assertEquals(setOf(FieldType.NAME, FieldType.NATIONAL_ID), p.fields)
        assertTrue(p.understood)
    }

    @Test
    fun excludeAloneRemovesField() {
        val p = CommandParser.parse("تجاهل الملاحظات")
        assertEquals(structured - FieldType.NOTES, p.fields)
    }

    @Test
    fun allFieldsCommand() {
        assertEquals(structured, CommandParser.parse("استخرج كل الحقول").fields)
    }

    @Test
    fun allExceptAfterTrigger() {
        val p = CommandParser.parse("استخرج كل الحقول ما عدا التاريخ")
        assertEquals(structured - FieldType.DATE, p.fields)
    }

    @Test
    fun mentionedBeforeMinGhairAreKept() {
        val p = CommandParser.parse("استخرج الاسم والتاريخ من غير المبلغ")
        assertEquals(setOf(FieldType.NAME, FieldType.DATE), p.fields)
    }

    @Test
    fun readFullTextCommand() {
        val p = CommandParser.parse("اقرأ كل النص")
        assertEquals(setOf(FieldType.RAW_TEXT), p.fields)
        assertTrue(p.understood)
    }

    @Test
    fun skipPagesWithWord() {
        val p = CommandParser.parse("تجاهل الصفحات اللي فيها كلمة إلغاء")
        assertEquals(listOf("الغاء"), p.skipPageWords)
        assertEquals(structured, p.fields)
        assertTrue(p.understood)
    }

    @Test
    fun unknownCommandIsNotUnderstood() {
        assertFalse(CommandParser.parse("xyz qwerty").understood)
    }
}
