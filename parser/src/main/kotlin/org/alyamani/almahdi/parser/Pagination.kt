package org.alyamani.almahdi.parser

import org.jsoup.nodes.Document

/**
 * Finds the "next page" link.
 *
 * vBulletin marks it with `rel="next"` on both `forumdisplay.php` and
 * `showthread.php`, so one helper serves the thread list and the thread itself.
 *
 * A forum page also carries a `div.pagination` block, but that one pages through
 * the section's *pinned* threads (`stickypage=N`). Following it would walk the
 * announcements instead of the thread list, so it is deliberately ignored.
 */
internal object Pagination {
    fun nextUrl(doc: Document): String? =
        doc.selectFirst("a[rel=next][href]")
            ?.attr("href")
            ?.takeIf { it.isNotBlank() }
            ?.let(SiteUrls::normalize)
}
