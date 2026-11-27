package org.alyamani.almahdi.parser

import org.jsoup.Jsoup

/** What one `forumdisplay.php` page holds: subsections, threads, and the next page. */
data class SectionContent(
    val subforums: List<ForumNode>,
    val threads: List<ThreadSummary>,
    val nextUrl: String?,
)

/**
 * Reads a section page whole.
 *
 * A section page carries both subsections and a thread list, and either can be
 * absent: the front page is all sections and no threads, while most sections are
 * all threads and no subsections. Parsing them together means one fetch and one
 * parse for a screen that shows both, and it only fails when the page holds
 * neither — which is the signal to fall back to a WebView.
 */
object SectionParser {

    fun parse(html: String): ParseResult<SectionContent> {
        val doc = Jsoup.parse(html, SiteUrls.BASE)
        val subforums = (ForumListParser.parse(doc) as? ParseResult.Success)?.value.orEmpty()
        val threadPage = (ThreadListParser.parse(doc) as? ParseResult.Success)?.value

        if (subforums.isEmpty() && threadPage == null) {
            return ParseResult.Failure("page holds neither sections nor threads")
        }
        return ParseResult.Success(
            SectionContent(
                subforums = subforums,
                threads = threadPage?.items.orEmpty(),
                nextUrl = threadPage?.nextUrl ?: Pagination.nextUrl(doc),
            ),
        )
    }
}
