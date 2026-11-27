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
        assertEquals(40, section.threads.size)
        assertEquals("${SiteUrls.BASE}/forumdisplay.php?f=24&page=2", section.nextUrl)
    }

    @Test
    fun frontPageHasSectionsButNoThreads() {
        val section = parse(Fixtures.INDEX)
        assertEquals(97, section.subforums.size)
        assertTrue(section.threads.isEmpty())
    }

    @Test
    fun failsWhenPageHoldsNeither() {
        assertIs<ParseResult.Failure>(SectionParser.parse("<html><body>x</body></html>"))
    }
}
