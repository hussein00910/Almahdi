package org.alyamani.almahdi.data

import kotlinx.coroutines.flow.Flow

/**
 * The part of the library a reading screen needs. [LibraryRepository] is the real
 * one; a view model depends on this so it can be tested without a database.
 */
interface BookmarkStore {
    fun observeIsBookmarked(url: String): Flow<Boolean>
    suspend fun toggleBookmark(url: String, title: String): Boolean
    suspend fun recordRead(url: String, title: String)
}
