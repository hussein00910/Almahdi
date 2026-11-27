package org.alyamani.almahdi.ui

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
import org.alyamani.almahdi.data.LanguageSettings
import org.alyamani.almahdi.data.PageCache
import org.alyamani.almahdi.data.PageSource
import org.alyamani.almahdi.parser.SiteLanguage
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.ui.sections.SectionsError
import org.alyamani.almahdi.ui.sections.SectionsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SectionsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    private class FakeSettings(initial: SiteLanguage) : LanguageSettings {
        private val flow = MutableStateFlow(initial)
        override val language: Flow<SiteLanguage> = flow
        override suspend fun setLanguage(language: SiteLanguage) { flow.value = language }
        fun switch(language: SiteLanguage) { flow.value = language }
    }

    private class FakeSource(private val html: String?) : PageSource {
        override suspend fun fetch(url: String): Result<String> =
            html?.let { Result.success(it) } ?: Result.failure(IOException("offline"))
    }

    private class FakeCache : PageCache {
        private val stored = mutableMapOf<String, String>()
        override suspend fun get(url: String): String? = stored[url]
        override suspend fun put(url: String, html: String) { stored[url] = html }
    }

    private val frontPage = """
        <html><body><ol id="forums">
          <li class="forumbit_post" id="forum33"><h2 class="forumtitle"><a href="forumdisplay.php?f=33">عربي</a></h2></li>
          <li class="forumbit_post" id="forum24"><h2 class="forumtitle"><a href="forumdisplay.php?f=24">English</a></h2></li>
          <li class="forumbit_post" id="forum54"><h2 class="forumtitle"><a href="forumdisplay.php?f=54">فارسي</a></h2></li>
        </ol></body></html>
    """.trimIndent()

    private fun viewModel(
        html: String? = frontPage,
        settings: LanguageSettings = FakeSettings(SiteLanguage.AR),
    ) = SectionsViewModel(ForumRepository(FakeSource(html), FakeCache()), settings)

    @Test
    fun showsOnlyTheChosenLanguage() = runTest {
        val model = viewModel()
        advanceUntilIdle()

        assertEquals(listOf(33), model.state.value.nodes.map { it.id })
        assertNull(model.state.value.error)
    }

    @Test
    fun reloadsWhenLanguageChanges() = runTest {
        val settings = FakeSettings(SiteLanguage.AR)
        val model = viewModel(settings = settings)
        advanceUntilIdle()
        assertEquals(listOf(33), model.state.value.nodes.map { it.id })

        settings.switch(SiteLanguage.EN)
        advanceUntilIdle()

        assertEquals(listOf(24), model.state.value.nodes.map { it.id })
        assertEquals(SiteLanguage.EN, model.state.value.language)
    }

    @Test
    fun unparseablePageAsksForAWebView() = runTest {
        val model = viewModel(html = "<html><body>a template we do not know</body></html>")
        advanceUntilIdle()

        assertEquals("${SiteUrls.BASE}/", model.state.value.webViewUrl)
    }

    @Test
    fun offlineWithNoCopyReportsOffline() = runTest {
        val model = viewModel(html = null)
        advanceUntilIdle()

        assertEquals(SectionsError.OFFLINE, model.state.value.error)
    }
}
