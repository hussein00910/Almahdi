package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ThreadListParserTest {

    private val page: Page<ThreadSummary> by lazy {
        val result = ThreadListParser.parse(Fixtures.load(Fixtures.FORUM_F24))
        assertIs<ParseResult.Success<Page<ThreadSummary>>>(result)
        result.value
    }

    @Test
    fun parsesEveryThreadOnThePage() {
        assertEquals(40, page.items.size)
        assertTrue(page.items.all { it.title.isNotBlank() })
    }

    @Test
    fun parsesThreadFields() {
        val thread = page.items.single { it.id == 25652 }
        assertEquals("راضيه بالنعيم الاعظم", thread.author)
        assertTrue(thread.postTime!!.contains("02-02-2016"))
        assertTrue(thread.locked)
        assertTrue(thread.sticky)
        assertTrue(thread.title.isNotBlank())
    }

    @Test
    fun readsRepliesAndViews() {
        val thread = page.items.single { it.id == 25652 }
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
    fun failsWhenNoThreads() {
        val result = ThreadListParser.parse("<html><body><ol id=\"threads\"></ol></body></html>")
        assertIs<ParseResult.Failure>(result)
    }
}
