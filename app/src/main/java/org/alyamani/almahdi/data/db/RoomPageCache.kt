package org.alyamani.almahdi.data.db

import org.alyamani.almahdi.data.PageCache
import org.alyamani.almahdi.parser.SiteUrls
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [PageCache] on Room, holding the most recently stored pages gzipped.
 *
 * Every operation is guarded: the cache is a convenience, and a failure to read or
 * write it must degrade to "no stored copy" rather than take down the screen that
 * asked. That matters most on the offline path, which is the one place a cache error
 * and a network error arrive together.
 */
@Singleton
class RoomPageCache @Inject constructor(
    private val dao: CachedPageDao,
) : PageCache {

    override suspend fun get(url: String): String? = runCatching {
        dao.gzippedHtml(SiteUrls.normalize(url))?.let(::gunzip)
    }.getOrNull()

    override suspend fun put(url: String, html: String) {
        runCatching {
            dao.upsert(
                CachedPageEntity(
                    url = SiteUrls.normalize(url),
                    gzippedHtml = gzip(html),
                    savedAt = System.currentTimeMillis(),
                ),
            )
            dao.trimTo(MAX_PAGES)
        }
    }

    private fun gzip(text: String): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(text.toByteArray(Charsets.UTF_8)) }
        return out.toByteArray()
    }

    private fun gunzip(bytes: ByteArray): String =
        GZIPInputStream(bytes.inputStream()).use { it.readBytes().toString(Charsets.UTF_8) }

    private companion object {
        /** Enough to hold a long reading session offline without growing without bound. */
        const val MAX_PAGES = 300
    }
}
