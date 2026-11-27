package org.alyamani.almahdi.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * The stored HTML of a page that parsed successfully, so it can be read again with
 * no network. The key is the normalized URL, so one page is one row whatever
 * session id it arrived with.
 */
@Entity(tableName = "cached_pages")
data class CachedPageEntity(
    @PrimaryKey val url: String,
    val html: String,
    val savedAt: Long,
)

/** A page the reader saved. */
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val url: String,
    val title: String,
    val savedAt: Long,
)

/** A thread the reader opened, newest first, so they can pick up where they left off. */
@Entity(tableName = "reading_history")
data class ReadingEntity(
    @PrimaryKey val url: String,
    val title: String,
    val readAt: Long,
)
