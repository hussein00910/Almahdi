package org.alyamani.almahdi.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedPageDao {

    @Query("SELECT gzippedHtml FROM cached_pages WHERE url = :url")
    suspend fun gzippedHtml(url: String): ByteArray?

    @Upsert
    suspend fun upsert(page: CachedPageEntity)

    @Query("SELECT COUNT(*) FROM cached_pages")
    suspend fun count(): Int

    /**
     * Drops everything but the [keep] most recently stored pages. Reading walks
     * through a lot of pages, and the cache is a convenience, not an archive.
     */
    @Query(
        """
        DELETE FROM cached_pages WHERE url NOT IN (
            SELECT url FROM cached_pages ORDER BY savedAt DESC LIMIT :keep
        )
        """,
    )
    suspend fun trimTo(keep: Int)

    @Query("DELETE FROM cached_pages")
    suspend fun clear()
}

@Dao
interface BookmarkDao {

    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE url = :url)")
    fun observeIsBookmarked(url: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE url = :url)")
    suspend fun isBookmarked(url: String): Boolean

    @Upsert
    suspend fun upsert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE url = :url")
    suspend fun delete(url: String)
}

@Dao
interface ReadingDao {

    @Query("SELECT * FROM reading_history ORDER BY readAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ReadingEntity>>

    @Upsert
    suspend fun upsert(entry: ReadingEntity)

    @Query(
        """
        DELETE FROM reading_history WHERE url NOT IN (
            SELECT url FROM reading_history ORDER BY readAt DESC LIMIT :keep
        )
        """,
    )
    suspend fun trimTo(keep: Int)
}
