package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ForumListParserTest {

    private fun parse(fixture: String): List<ForumNode> {
        val result = ForumListParser.parse(Fixtures.load(fixture))
        assertIs<ParseResult.Success<List<ForumNode>>>(result)
        return result.value
    }

    @Test
    fun parsesSubforumsOfEnglishSection() {
        val nodes = parse(Fixtures.FORUM_F24)
        assertEquals(2, nodes.size)
        assertTrue(ForumNode(155, "Other Translations", 7, 9) in nodes)
    }

    @Test
    fun parsesFrontPageSections() {
        val nodes = parse(Fixtures.INDEX)
        assertEquals(97, nodes.size)
        assertTrue(nodes.any { it.id == 24 && it.title == "English" })
    }

    @Test
    fun readsCountsWithThousandsSeparator() {
        val encyclopaedia = parse(Fixtures.INDEX).single { it.id == 33 }
        assertEquals(1470, encyclopaedia.threadCount)
        assertEquals(3149, encyclopaedia.postCount)
    }

    @Test
    fun skipsGroupingCategories() {
        // li#cat19 nests every language section; it must not be reported itself.
        assertTrue(parse(Fixtures.INDEX).none { it.id == 19 })
    }

    @Test
    fun frontPageSplitsIntoTheTwoLanguagesAndTheRest() {
        val nodes = parse(Fixtures.INDEX)
        val byLanguage = nodes.groupBy { LanguageCatalog.languageOf(it.id) }
        assertEquals(listOf(24, 149, 186, 191), byLanguage[SiteLanguage.EN]!!.map { it.id }.sorted())
        assertEquals(71, byLanguage[SiteLanguage.AR]!!.size)
        // the front page lists every language; filtering is what keeps the app to two
        assertEquals(22, byLanguage[null]!!.size)
    }

    @Test
    fun returnsFailureOnUnrelatedHtml() {
        val result = ForumListParser.parse("<html><body>x</body></html>")
        assertIs<ParseResult.Failure>(result)
    }
}
