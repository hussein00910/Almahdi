package org.alyamani.almahdi.ui

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.alyamani.almahdi.data.ForumRepository
import org.alyamani.almahdi.data.PageCache
import org.alyamani.almahdi.data.PageSource
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.ui.nav.Routes
import org.alyamani.almahdi.ui.reader.ReaderNotice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ReaderViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    /** A thread page with [count] posts, optionally advertising a next page. */
    private fun threadHtml(count: Int, nextPage: String? = null): String {
        val posts = (1..count).joinToString("\n") { n ->
            """
            <li class="postbit" id="post_${1000 + n}">
              <span class="postcount"><a class="postcounter" name="post${1000 + n}">$n</a></span>
              <span class="postdate"><span class="date">26-07-2023 - 07:46 AM</span></span>
              <div class="postbody"><div class="pz-post-content">نص المشاركة $n</div></div>
            </li>
            """.trimIndent()
        }
        val next = nextPage?.let { """<a rel="next" href="$it">2</a>""" }.orEmpty()
        return """
            <html><head><meta property="og:title" content="عنوان الموضوع"></head>
            <body>$next<ol id="posts">$posts</ol></body></html>
        """.trimIndent()
    }

    private class FakeSource(private val pages: Map<String, String>) : PageSource {
        override suspend fun fetch(url: String): Result<String> =
            pages[SiteUrls.normalize(url)]?.let { Result.success(it) }
                ?: Result.failure(IOException("offline"))
    }

    private class FakeCache(seed: Map<String, String> = emptyMap()) : PageCache {
        private val stored = seed.toMutableMap()
        override suspend fun get(url: String): String? = stored[url]
        override suspend fun put(url: String, html: String) { stored[url] = html }
    }

    private class FakeBookmarks : org.alyamani.almahdi.data.BookmarkStore {
        private val saved = MutableStateFlow(false)
        var titleSaved: String? = null
            private set
        override fun observeIsBookmarked(url: String): Flow<Boolean> = saved
        override suspend fun toggleBookmark(url: String, title: String): Boolean {
            saved.value = !saved.value
            titleSaved = title
            return saved.value
        }
        override suspend fun recordRead(url: String, title: String) = Unit
    }

    private val threadUrl = SiteUrls.thread(5)
    private val page2 = "${SiteUrls.BASE}/showthread.php?t=5&page=2"

    private fun viewModel(
        pages: Map<String, String> = mapOf(threadUrl to threadHtml(3, nextPage = page2)),
        cache: PageCache = FakeCache(),
        bookmarks: FakeBookmarks = FakeBookmarks(),
    ) = org.alyamani.almahdi.ui.reader.ReaderViewModel(
        repository = ForumRepository(FakeSource(pages), cache),
        library = bookmarks,
        // the route carries the thread id, so no android.net.Uri is involved
        savedStateHandle = SavedStateHandle(mapOf(Routes.ARG_THREAD_ID to "5")),
    )

    @Test
    fun readsTitlePostsAndNextPage() = runTest {
        val model = viewModel()
        advanceUntilIdle()

        assertEquals("عنوان الموضوع", model.state.value.title)
        assertEquals(3, model.state.value.posts.size)
        assertTrue(model.state.value.hasMore)
        assertFalse(model.state.value.hasPrevious)
    }

    @Test
    fun loadsNextPageWhenNextUrlPresent() = runTest {
        val model = viewModel(
            pages = mapOf(
                threadUrl to threadHtml(3, nextPage = page2),
                page2 to threadHtml(2),
            ),
        )
        advanceUntilIdle()

        model.loadNext()
        advanceUntilIdle()

        // pages replace one another rather than appending
        assertEquals(2, model.state.value.posts.size)
        assertFalse(model.state.value.hasMore)
        assertTrue(model.state.value.hasPrevious)

        model.loadPrevious()
        advanceUntilIdle()
        assertEquals(3, model.state.value.posts.size)
    }

    @Test
    fun showsCacheNoticeWhenServedFromCache() = runTest {
        val model = viewModel(
            pages = emptyMap(),
            cache = FakeCache(mapOf(threadUrl to threadHtml(1))),
        )
        advanceUntilIdle()

        assertEquals(ReaderNotice.FromCache, model.state.value.notice)
        assertEquals(1, model.state.value.posts.size)
    }

    @Test
    fun offlineWithNoCopyReportsOffline() = runTest {
        val model = viewModel(pages = emptyMap())
        advanceUntilIdle()

        assertEquals(ReaderNotice.Offline, model.state.value.notice)
        assertTrue(model.state.value.posts.isEmpty())
    }

    @Test
    fun toggleBookmarkUpdatesStateAndSavesTheTitle() = runTest {
        val bookmarks = FakeBookmarks()
        val model = viewModel(bookmarks = bookmarks)
        advanceUntilIdle()
        assertFalse(model.state.value.bookmarked)

        model.toggleBookmark()
        advanceUntilIdle()

        assertTrue(model.state.value.bookmarked)
        assertEquals("عنوان الموضوع", bookmarks.titleSaved)
    }

    @Test
    fun unparseablePageAsksForAWebView() = runTest {
        val model = viewModel(pages = mapOf(threadUrl to "<html><body>unknown</body></html>"))
        advanceUntilIdle()

        assertEquals(threadUrl, model.state.value.webViewUrl)
    }
}
