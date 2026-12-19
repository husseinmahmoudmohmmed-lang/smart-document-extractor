package com.example.sde.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SourceOrderingTest {

    private fun doc(id: String) =
        SourceDocument(id = id, name = id, kind = SourceKind.IMAGES, files = listOf("/x/$id"), pageCount = 1)

    private val base = listOf(doc("a"), doc("b"), doc("c"))

    @Test
    fun movesDocumentUp() {
        assertEquals(listOf("b", "a", "c"), base.moved("a", 1).map { it.id })
    }

    @Test
    fun movesDocumentDown() {
        assertEquals(listOf("a", "c", "b"), base.moved("b", 1).map { it.id })
    }

    @Test
    fun ignoresMovesBeyondEdges() {
        assertEquals(base, base.moved("a", -1))
        assertEquals(base, base.moved("c", 1))
    }

    @Test
    fun ignoresUnknownId() {
        assertEquals(base, base.moved("zzz", 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroPages() {
        SourceDocument("x", "x", SourceKind.PDF, listOf("/x/x.pdf"), pageCount = 0)
    }
}
