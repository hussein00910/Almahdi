package org.alyamani.almahdi.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.alyamani.almahdi.parser.SiteUrls
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fetches pages from the forum.
 *
 * Requests are serialized with a minimum gap between them. The site is someone
 * else's shared vBulletin install, and a reader that scrolls fast could otherwise
 * fire a burst of requests at it; one page at a time, paced, is both polite and
 * plenty for reading.
 */
@Singleton
class SiteClient @Inject constructor(
    private val client: OkHttpClient,
) : PageSource {
    private val gate = Mutex()
    private var lastRequestAtMillis = 0L

    override suspend fun fetch(url: String): Result<String> = withContext(Dispatchers.IO) {
        val target = SiteUrls.normalize(url)
        runCatching {
            gate.withLock {
                val sinceLast = System.currentTimeMillis() - lastRequestAtMillis
                if (sinceLast in 0 until MIN_REQUEST_GAP_MILLIS) {
                    kotlinx.coroutines.delay(MIN_REQUEST_GAP_MILLIS - sinceLast)
                }
                lastRequestAtMillis = System.currentTimeMillis()
            }
            val request = Request.Builder()
                .url(target)
                .header("User-Agent", USER_AGENT)
                .header("Accept-Language", "ar,en;q=0.8")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code} for $target")
                }
                response.body.string()
            }
        }
    }

    private companion object {
        const val MIN_REQUEST_GAP_MILLIS = 500L
        const val USER_AGENT = "AlmahdiApp/1.0 (Android; reader)"
    }
}
