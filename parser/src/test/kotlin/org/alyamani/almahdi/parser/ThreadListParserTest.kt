package org.alyamani.almahdi.parser

import org.jsoup.Jsoup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ThreadListParserTest {

    private val doc = Jsoup.parse(Fixtures.load(Fixtures.FORUM_F24), SiteUrls.BASE)

    private val page: Page<ThreadSummary> by lazy {
        val result = ThreadListParser.parse(doc)
        assertIs<ParseResult.Success<Page<ThreadSummary>>>(result)
        result.value
    }

    private val pinned: List<ThreadSummary> by lazy { ThreadListParser.parsePinned(doc) }

    @Test
    fun theListHoldsOnlyTheThreadList() {
        // The page carries 40 li.threadbit: 20 in ol#threads and 20 in ol#stickies.
        assertEquals(20, page.items.size)
        assertTrue(page.items.all { it.title.isNotBlank() })
        assertTrue(page.items.none { it.sticky })
    }

    @Test
    fun pinnedThreadsAreReturnedSeparately() {
        // vBulletin re-renders the pinned block on every page of the section, so
        // appending it with the list would duplicate twenty rows per page.
        assertEquals(20, pinned.size)
        assertTrue(pinned.all { it.sticky })
        val listIds = page.items.map { it.id }.toSet()
        assertTrue(pinned.none { it.id in listIds })
    }

    @Test
    fun parsesThreadFields() {
        val thread = pinned.single { it.id == 25652 }
        assertEquals("راضيه بالنعيم الاعظم", thread.author)
        assertTrue(thread.postTime!!.contains("02-02-2016"))
        assertTrue(thread.locked)
        assertTrue(thread.sticky)
        assertTrue(thread.title.isNotBlank())
    }

    @Test
    fun readsRepliesAndViews() {
        val thread = pinned.single { it.id == 25652 }
        assertEquals(1, thread.replies)
        assertEquals(152173, thread.views)
    }

    @Test
    fun nextUrlIsTheThreadListPageNotThePinnedPagination() {
        assertEquals("${SiteUrls.BASE}/forumdisplay.php?f=24&page=2", page.nextUrl)
        // div.pagination on this page walks the pinned threads; following it would
        // page through announcements instead of the thread list.
        assertFalse(page.nextUrl!!.contains("stickypage"))
    }

    @Test
    fun readsRowsFromATemplateWithoutOlThreads() {
        val legacy = """
            <html><body><ol id="x"><li class="threadbit" id="thread_7">
              <h3 class="threadtitle"><a href="showthread.php?t=7">عنوان</a></h3>
            </li></ol></body></html>
        """.trimIndent()
        val result = ThreadListParser.parse(legacy)
        assertIs<ParseResult.Success<Page<ThreadSummary>>>(result)
        assertEquals(listOf(7), result.value.items.map { it.id })
    }

    @Test
    fun failsWhenNoThreads() {
        val result = ThreadListParser.parse("<html><body><ol id=\"threads\"></ol></body></html>")
        assertIs<ParseResult.Failure>(result)
    }
}
