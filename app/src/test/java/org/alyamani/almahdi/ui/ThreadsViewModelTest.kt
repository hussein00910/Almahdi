package org.alyamani.almahdi.ui

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import org.alyamani.almahdi.ui.threads.ThreadsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ThreadsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    /**
     * A section page in the shape the real site uses: a pinned block that repeats on
     * every page, a thread list that does not, and a next-page link.
     */
    private fun sectionHtml(
        listIds: List<Int>,
        pinnedIds: List<Int> = listOf(900, 901),
        nextPage: String? = null,
    ): String {
        fun rows(ids: List<Int>, sticky: Boolean) = ids.joinToString("\n") { id ->
            val wrapper = if (sticky) """<div class="rating0 sticky">""" else "<div>"
            """
            <li class="threadbit" id="thread_$id">$wrapper
              <h3 class="threadtitle"><a href="showthread.php?t=$id">موضوع $id</a></h3>
            </div></li>
            """.trimIndent()
        }
        val next = nextPage?.let { """<a rel="next" href="$it">2</a>""" }.orEmpty()
        return """
            <html><body>$next
              <ol id="stickies">${rows(pinnedIds, sticky = true)}</ol>
              <ol id="threads">${rows(listIds, sticky = false)}</ol>
            </body></html>
        """.trimIndent()
    }

    private class FakeSource(private val pages: Map<String, String>) : PageSource {
        override suspend fun fetch(url: String): Result<String> =
            pages[SiteUrls.normalize(url)]?.let { Result.success(it) }
                ?: Result.failure(IOException("offline"))
    }

    private class FakeCache : PageCache {
        private val stored = mutableMapOf<String, String>()
        override suspend fun get(url: String): String? = stored[url]
        override suspend fun put(url: String, html: String) { stored[url] = html }
    }

    private val sectionUrl = SiteUrls.forum(24)
    private val page2 = "${SiteUrls.BASE}/forumdisplay.php?f=24&page=2"

    private fun viewModel(pages: Map<String, String>) = ThreadsViewModel(
        repository = ForumRepository(FakeSource(pages), FakeCache()),
        savedStateHandle = SavedStateHandle(mapOf(Routes.ARG_FORUM_ID to "24")),
    )

    @Test
    fun pinnedThreadsAreKeptOutOfTheList() = runTest {
        val model = viewModel(mapOf(sectionUrl to sectionHtml(listIds = listOf(1, 2, 3))))
        advanceUntilIdle()

        assertEquals(listOf(1, 2, 3), model.state.value.threads.map { it.id })
        assertEquals(listOf(900, 901), model.state.value.pinned.map { it.id })
    }

    @Test
    fun loadMoreDoesNotRepeatThePinnedBlock() = runTest {
        val model = viewModel(
            mapOf(
                sectionUrl to sectionHtml(listIds = listOf(1, 2), nextPage = page2),
                page2 to sectionHtml(listIds = listOf(3, 4)),
            ),
        )
        advanceUntilIdle()
        model.loadMore()
        advanceUntilIdle()

        // The pinned block is rendered again on page 2; it must not be appended.
        assertEquals(listOf(1, 2, 3, 4), model.state.value.threads.map { it.id })
        assertEquals(listOf(900, 901), model.state.value.pinned.map { it.id })
    }

    @Test
    fun aThreadBumpedOntoBothPagesIsNotDuplicated() = runTest {
        // An active forum can move a thread between the two fetches. A repeated key
        // crashes a lazy list, so the append deduplicates.
        val model = viewModel(
            mapOf(
                sectionUrl to sectionHtml(listIds = listOf(1, 2), nextPage = page2),
                page2 to sectionHtml(listIds = listOf(2, 3)),
            ),
        )
        advanceUntilIdle()
        model.loadMore()
        advanceUntilIdle()

        val ids = model.state.value.threads.map { it.id }
        assertEquals(listOf(1, 2, 3), ids)
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun aFailedLoadMoreKeepsTheRowsAlreadyShown() = runTest {
        val model = viewModel(
            mapOf(sectionUrl to sectionHtml(listIds = listOf(1, 2), nextPage = page2)),
        )
        advanceUntilIdle()
        model.loadMore()   // page 2 is not served and nothing is cached
        advanceUntilIdle()

        assertEquals(listOf(1, 2), model.state.value.threads.map { it.id })
        assertTrue(model.state.value.loadMoreFailed)
        assertFalse(model.state.value.offline)
        assertFalse(model.state.value.isEmpty)
    }

    @Test
    fun offlineFirstLoadWithNoCopyIsReportedAsOffline() = runTest {
        val model = viewModel(emptyMap())
        advanceUntilIdle()

        assertTrue(model.state.value.offline)
        assertTrue(model.state.value.isEmpty)
    }
}
