package org.alyamani.almahdi.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * The stored HTML of a page that parsed successfully, so it can be read again with
 * no network. The key is the normalized URL, so one page is one row whatever session
 * id it arrived with.
 *
 * The HTML is gzipped rather than stored as text. Pages on this forum run past a
 * megabyte — one saved thread page is 1.3 MB — and Android reads a row through a
 * CursorWindow of about 2 MB, so a plain TEXT column would throw
 * SQLiteBlobTooBigException on exactly the offline read it exists to serve. Gzip
 * takes those pages to a fraction of that.
 */
@Entity(tableName = "cached_pages")
data class CachedPageEntity(
    @PrimaryKey val url: String,
    val gzippedHtml: ByteArray,
    val savedAt: Long,
) {
    // ByteArray in a data class compares by reference; Room does not rely on equals,
    // and nothing else compares these rows.
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = url.hashCode()
}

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
