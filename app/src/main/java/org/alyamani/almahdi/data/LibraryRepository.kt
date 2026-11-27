package org.alyamani.almahdi.data

import kotlinx.coroutines.flow.Flow
import org.alyamani.almahdi.data.db.BookmarkDao
import org.alyamani.almahdi.data.db.BookmarkEntity
import org.alyamani.almahdi.data.db.ReadingDao
import org.alyamani.almahdi.data.db.ReadingEntity
import org.alyamani.almahdi.parser.SiteUrls
import javax.inject.Inject
import javax.inject.Singleton

/** What the reader saved and what they have been reading. */
@Singleton
class LibraryRepository @Inject constructor(
    private val bookmarks: BookmarkDao,
    private val reading: ReadingDao,
) : BookmarkStore {

    fun observeBookmarks(): Flow<List<BookmarkEntity>> = bookmarks.observeAll()

    override fun observeIsBookmarked(url: String): Flow<Boolean> =
        bookmarks.observeIsBookmarked(SiteUrls.normalize(url))

    fun observeRecent(limit: Int = RECENT_LIMIT): Flow<List<ReadingEntity>> =
        reading.observeRecent(limit)

    /** Adds the page or removes it, and returns whether it is saved afterwards. */
    override suspend fun toggleBookmark(url: String, title: String): Boolean {
        val key = SiteUrls.normalize(url)
        return if (bookmarks.isBookmarked(key)) {
            bookmarks.delete(key)
            false
        } else {
            bookmarks.upsert(BookmarkEntity(key, title, System.currentTimeMillis()))
            true
        }
    }

    override suspend fun recordRead(url: String, title: String) {
        reading.upsert(ReadingEntity(SiteUrls.normalize(url), title, System.currentTimeMillis()))
        reading.trimTo(HISTORY_LIMIT)
    }

    private companion object {
        const val RECENT_LIMIT = 30
        const val HISTORY_LIMIT = 200
    }
}
