package org.alyamani.almahdi.data

/**
 * Where page HTML comes from. [SiteClient] is the real one; tests supply their own,
 * so repository behaviour can be pinned without standing up an HTTP server.
 */
interface PageSource {
    suspend fun fetch(url: String): Result<String>
}
