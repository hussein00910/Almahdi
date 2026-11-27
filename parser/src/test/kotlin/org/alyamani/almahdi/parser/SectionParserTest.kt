package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SectionParserTest {

    private fun parse(fixture: String): SectionContent {
        val result = SectionParser.parse(Fixtures.load(fixture))
        assertIs<ParseResult.Success<SectionContent>>(result)
        return result.value
    }

    @Test
    fun readsSubsectionsAndThreadsFromOnePage() {
        val section = parse(Fixtures.FORUM_F24)
        assertEquals(2, section.subforums.size)
        assertEquals(20, section.threads.size)
        assertEquals(20, section.pinned.size)
        // the two groups never share a row
        val listIds = section.threads.map { it.id }.toSet()
        assertTrue(section.pinned.none { it.id in listIds })
        assertEquals("${SiteUrls.BASE}/forumdisplay.php?f=24&page=2", section.nextUrl)
    }

    @Test
    fun frontPageHasSectionsButNoThreads() {
        val section = parse(Fixtures.INDEX)
        assertEquals(97, section.subforums.size)
        assertTrue(section.threads.isEmpty())
        assertTrue(section.pinned.isEmpty())
    }

    @Test
    fun failsWhenPageHoldsNeither() {
        assertIs<ParseResult.Failure>(SectionParser.parse("<html><body>x</body></html>"))
    }
}
