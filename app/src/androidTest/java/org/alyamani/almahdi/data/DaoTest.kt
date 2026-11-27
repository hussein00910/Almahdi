package org.alyamani.almahdi.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.alyamani.almahdi.data.db.AppDatabase
import org.alyamani.almahdi.data.db.RoomPageCache
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DaoTest {

    private lateinit var db: AppDatabase

    @Before
    fun open() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
    }

    @After
    fun close() = db.close()

    @Test
    fun putThenGetReturnsHtml() = runTest {
        val cache = RoomPageCache(db.cachedPages())
        cache.put("https://nasser-alyamani.org/forumdisplay.php?f=24&s=abc", "<html>hi</html>")

        // stored under the normalized url, so the session-free url finds it
        assertEquals("<html>hi</html>", cache.get("https://nasser-alyamani.org/forumdisplay.php?f=24"))
        assertNull(cache.get("https://nasser-alyamani.org/forumdisplay.php?f=25"))
    }

    @Test
    fun cacheKeepsOnlyTheNewestPages() = runTest {
        val cache = RoomPageCache(db.cachedPages())
        repeat(305) { i ->
            cache.put("https://nasser-alyamani.org/p$i", "<html>$i</html>")
        }

        assertEquals(300, db.cachedPages().count())
        assertNull(cache.get("https://nasser-alyamani.org/p0"))
        assertEquals("<html>304</html>", cache.get("https://nasser-alyamani.org/p304"))
    }

    @Test
    fun storesAPageFarLargerThanACursorWindow() = runTest {
        // A real thread page on this forum is over a megabyte, and Android reads a row
        // through a ~2MB CursorWindow. Gzipped, a page this size is a fraction of that.
        val cache = RoomPageCache(db.cachedPages())
        val huge = "<html><body>" + "ذكر ".repeat(400_000) + "</body></html>"
        cache.put("https://nasser-alyamani.org/huge", huge)

        assertEquals(huge, cache.get("https://nasser-alyamani.org/huge"))
    }

    @Test
    fun toggleBookmarkTwiceRemoves() = runTest {
        val library = LibraryRepository(db.bookmarks(), db.reading())
        val url = "https://nasser-alyamani.org/showthread.php?t=5"

        assertTrue(library.toggleBookmark(url, "عنوان"))
        assertEquals(1, library.observeBookmarks().first().size)

        assertFalse(library.toggleBookmark(url, "عنوان"))
        assertTrue(library.observeBookmarks().first().isEmpty())
    }

    @Test
    fun recentOrderIsNewestFirst() = runTest {
        val library = LibraryRepository(db.bookmarks(), db.reading())
        library.recordRead("https://nasser-alyamani.org/showthread.php?t=1", "أول")
        Thread.sleep(5)
        library.recordRead("https://nasser-alyamani.org/showthread.php?t=2", "ثان")

        val recent = library.observeRecent().first()
        assertEquals(listOf("ثان", "أول"), recent.map { it.title })
    }
}
