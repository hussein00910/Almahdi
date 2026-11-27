package org.alyamani.almahdi.data

/**
 * Stores the raw HTML of pages that were parsed successfully, keyed by normalized
 * URL, so a page read once can be read again with no network.
 *
 * The interface lives with the repository that depends on it; Room supplies the
 * implementation.
 */
interface PageCache {
    suspend fun get(url: String): String?
    suspend fun put(url: String, html: String)
}
