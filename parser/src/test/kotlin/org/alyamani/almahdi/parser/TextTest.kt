package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TextTest {

    @Test
    fun flattensNonBreakingSpace() {
        assertEquals("26-07-2023 - 07:46 AM", Text.squash("26-07-2023 - 07:46 AM"))
    }

    @Test
    fun dropsBidiMarks() {
        assertEquals("02-02-2016 12:45 AM", Text.squash("‏ 02-02-2016 12:45 AM"))
    }

    @Test
    fun collapsesRunsOfWhitespace() {
        assertEquals("a b", Text.squash("  a \n\t b  "))
    }

    @Test
    fun nullStaysNull() {
        assertNull(Text.squash(null))
    }
}
