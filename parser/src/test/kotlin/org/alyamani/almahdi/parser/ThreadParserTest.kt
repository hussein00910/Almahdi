package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ThreadParserTest {

    private fun parse(fixture: String): ThreadContent {
        val result = ThreadParser.parse(Fixtures.load(fixture))
        assertIs<ParseResult.Success<ThreadContent>>(result)
        return result.value
    }

    @Test
    fun parsesSinglePost() {
        val page = parse(Fixtures.THREAD_P422668)
        assertEquals(1, page.posts.size)
        val post = page.posts.single()
        assertEquals(422668, post.id)
        assertEquals(1, post.number)
        // The site writes this with a non-breaking space; Text.squash flattens it.
        assertEquals("26-07-2023 - 07:46 AM", post.date)
        assertTrue(post.contentHtml.contains("الإمام المهديّ ناصر محمد اليمانيّ"))
        assertNull(page.nextUrl)
    }

    @Test
    fun severalPostsCanStillBeOnePage() {
        val page = parse(Fixtures.THREAD_6_POSTS)
        assertEquals(6, page.posts.size)
        assertNull(page.nextUrl)
    }

    @Test
    fun multipageHasNextUrl() {
        val page = parse(Fixtures.THREAD_MULTIPAGE)
        assertEquals(10, page.posts.size)
        assertEquals("${SiteUrls.BASE}/showthread.php?t=43755&page=2", page.nextUrl)
        assertEquals((1..10).toList(), page.posts.map { it.number })
    }

    @Test
    fun readsTheThreadTitleWithoutItsLabel() {
        val arabic = parse(Fixtures.THREAD_P422668).title
        assertTrue(arabic.startsWith("دَرَجات حَرارةِ المُنَاخ"))
        assertEquals(
            "The Series of Clarifications about Corona Virus and its Well-Concealed Secret",
            parse(Fixtures.THREAD_MULTIPAGE).title,
        )
    }

    @Test
    fun failsWithoutPostbit() {
        val result = ThreadParser.parse("<html><body><div>nothing</div></body></html>")
        assertIs<ParseResult.Failure>(result)
    }
}
