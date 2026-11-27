package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertTrue

class SmokeTest {
    @Test
    fun fixturesAreReadable() {
        for (name in listOf(Fixtures.FORUM_F24, Fixtures.THREAD_P422668)) {
            val html = Fixtures.load(name)
            assertTrue(html.contains("<html"), "$name should contain an <html tag")
        }
    }
}
