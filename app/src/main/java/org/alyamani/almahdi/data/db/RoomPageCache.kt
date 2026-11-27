package org.alyamani.almahdi.data.db

import org.alyamani.almahdi.data.PageCache
import org.alyamani.almahdi.parser.SiteUrls
import javax.inject.Inject
import javax.inject.Singleton

/** [PageCache] on Room, keeping only the most recently stored pages. */
@Singleton
class RoomPageCache @Inject constructor(
    private val dao: CachedPageDao,
) : PageCache {

    override suspend fun get(url: String): String? = dao.html(SiteUrls.normalize(url))

    override suspend fun put(url: String, html: String) {
        dao.upsert(
            CachedPageEntity(
                url = SiteUrls.normalize(url),
                html = html,
                savedAt = System.currentTimeMillis(),
            ),
        )
        dao.trimTo(MAX_PAGES)
    }

    private companion object {
        /** Enough to hold a long reading session offline without growing without bound. */
        const val MAX_PAGES = 300
    }
}
