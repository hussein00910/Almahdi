package org.alyamani.almahdi.data

import kotlinx.coroutines.test.runTest
import org.alyamani.almahdi.parser.SiteUrls
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ForumRepositoryTest {

    private class FakeSource(
        private val responses: MutableMap<String, Result<String>> = mutableMapOf(),
    ) : PageSource {
        var calls = 0
            private set

        fun serve(url: String, html: String) {
            responses[SiteUrls.normalize(url)] = Result.success(html)
        }

        fun fail(url: String) {
            responses[SiteUrls.normalize(url)] = Result.failure(IOException("offline"))
        }

        override suspend fun fetch(url: String): Result<String> {
            calls++
            return responses[SiteUrls.normalize(url)] ?: Result.failure(IOException("offline"))
        }
    }

    private class FakeCache : PageCache {
        val stored = mutableMapOf<String, String>()
        override suspend fun get(url: String): String? = stored[url]
        override suspend fun put(url: String, html: String) {
            stored[url] = html
        }
    }

    private val sectionHtml = """
        <html><body><ol id="forums">
          <li class="forumbit_post" id="forum33">
            <h2 class="forumtitle"><a href="forumdisplay.php?f=33">قسم</a></h2>
            <ul class="forumstats"><li>المواضيع: 1,470</li><li>المشاركات: 3,149</li></ul>
          </li>
        </ol></body></html>
    """.trimIndent()

    @Test
    fun parseFailureYieldsNeedsWebView() = runTest {
        val url = SiteUrls.forum(5)
        val source = FakeSource().apply { serve(url, "<html><body>a template we do not know</body></html>") }
        val cache = FakeCache()

        val loaded = ForumRepository(source, cache).section(url)

        assertEquals(Loaded.NeedsWebView(url), loaded)
        // An unparseable page must not be pinned in the cache.
        assertTrue(cache.stored.isEmpty())
    }

    @Test
    fun networkErrorWithCacheYieldsCached() = runTest {
        val url = SiteUrls.forum(33)
        val cache = FakeCache().apply { stored[SiteUrls.normalize(url)] = sectionHtml }
        val source = FakeSource().apply { fail(url) }

        val loaded = ForumRepository(source, cache).section(url)

        assertTrue(loaded is Loaded.Cached)
        assertEquals(33, (loaded as Loaded.Cached).value.subforums.single().id)
        assertTrue(loaded.value.pinned.isEmpty())
    }

    @Test
    fun networkErrorWithoutCacheYieldsOffline() = runTest {
        val url = SiteUrls.forum(33)
        val source = FakeSource().apply { fail(url) }

        val loaded = ForumRepository(source, FakeCache()).section(url)

        assertEquals(Loaded.Offline, loaded)
    }

    @Test
    fun urlsWithDifferentSessionShareOneCacheKey() = runTest {
        val plain = SiteUrls.forum(33)
        val withSession = "$plain&s=979d0e23c1d13c4743b4b4f2bdf703cd"
        val cache = FakeCache()
        val source = FakeSource().apply { serve(plain, sectionHtml) }
        val repository = ForumRepository(source, cache)

        assertTrue(repository.section(withSession) is Loaded.Fresh)
        assertEquals(setOf(plain), cache.stored.keys)

        // The same page without the session id must hit the stored copy.
        val offlineSource = FakeSource().apply { fail(plain) }
        val again = ForumRepository(offlineSource, cache).section(plain)
        assertTrue(again is Loaded.Cached)
    }

    @Test
    fun sectionsAreNarrowedToOneLanguage() = runTest {
        val frontPage = """
            <html><body><ol id="forums">
              <li class="forumbit_post" id="forum33"><h2 class="forumtitle"><a href="forumdisplay.php?f=33">عربي</a></h2></li>
              <li class="forumbit_post" id="forum24"><h2 class="forumtitle"><a href="forumdisplay.php?f=24">English</a></h2></li>
              <li class="forumbit_post" id="forum54"><h2 class="forumtitle"><a href="forumdisplay.php?f=54">فارسي</a></h2></li>
            </ol></body></html>
        """.trimIndent()
        val source = FakeSource().apply { serve(SiteUrls.BASE + "/", frontPage) }
        val repository = ForumRepository(source, FakeCache())

        val arabic = repository.sections(org.alyamani.almahdi.parser.SiteLanguage.AR)
        val english = repository.sections(org.alyamani.almahdi.parser.SiteLanguage.EN)

        assertEquals(listOf(33), (arabic as Loaded.Fresh).value.map { it.id })
        assertEquals(listOf(24), (english as Loaded.Fresh).value.map { it.id })
    }
}
