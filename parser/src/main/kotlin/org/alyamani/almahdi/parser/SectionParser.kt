package org.alyamani.almahdi.parser

import org.jsoup.Jsoup

/** What one `forumdisplay.php` page holds. */
data class SectionContent(
    val subforums: List<ForumNode>,
    /** The section's pinned threads. They repeat on every page, so they are not part of [threads]. */
    val pinned: List<ThreadSummary>,
    val threads: List<ThreadSummary>,
    val nextUrl: String?,
)

/**
 * Reads a section page whole.
 *
 * A section page carries subsections, a pinned block and a thread list, and any of
 * them can be absent: the front page is all sections and no threads, while most
 * sections are all threads and no subsections. Parsing them together means one fetch
 * and one parse for a screen that shows all three, and it only fails when the page
 * holds none — which is the signal to fall back to a WebView.
 */
object SectionParser {

    fun parse(html: String): ParseResult<SectionContent> {
        val doc = Jsoup.parse(html, SiteUrls.BASE)
        val subforums = (ForumListParser.parse(doc) as? ParseResult.Success)?.value.orEmpty()
        val threadPage = (ThreadListParser.parse(doc) as? ParseResult.Success)?.value
        val pinned = ThreadListParser.parsePinned(doc)

        if (subforums.isEmpty() && threadPage == null && pinned.isEmpty()) {
            return ParseResult.Failure("page holds neither sections nor threads")
        }
        return ParseResult.Success(
            SectionContent(
                subforums = subforums,
                pinned = pinned,
                threads = threadPage?.items.orEmpty(),
                nextUrl = threadPage?.nextUrl ?: Pagination.nextUrl(doc),
            ),
        )
    }
}
