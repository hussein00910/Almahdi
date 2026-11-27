package org.alyamani.almahdi.parser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Reads one page of a section's thread list from `forumdisplay.php`.
 *
 * Pinned threads appear in the same list, flagged by a `sticky` wrapper, and a
 * closed thread carries the `lock` class on the row itself.
 */
object ThreadListParser {

    private val THREAD_ID = Regex("""^thread_?(\d+)$""")

    fun parse(html: String): ParseResult<Page<ThreadSummary>> =
        parse(Jsoup.parse(html, SiteUrls.BASE))

    internal fun parse(doc: Document): ParseResult<Page<ThreadSummary>> {
        val items = doc.select("li.threadbit").mapNotNull { summary(it) }
        return if (items.isEmpty()) {
            ParseResult.Failure("no li.threadbit elements found")
        } else {
            ParseResult.Success(Page(items = items, nextUrl = Pagination.nextUrl(doc)))
        }
    }

    private fun summary(li: Element): ThreadSummary? {
        val link = li.selectFirst("h3.threadtitle a") ?: return null
        val id = THREAD_ID.find(li.id())?.groupValues?.get(1)?.toIntOrNull()
            ?: SiteUrls.threadIdOf(link.attr("href"))
            ?: return null
        val title = Text.squash(link.text()).orEmpty()
        if (title.isEmpty()) return null

        var replies: Int? = null
        var views: Int? = null
        for (stat in li.select("ul.threadstats li")) {
            val text = stat.text()
            when {
                text.contains("تعليق") || text.contains("ردود") ||
                    text.contains("Replies", ignoreCase = true) -> replies = Counts.parse(text)

                text.contains("المشاهدات") ||
                    text.contains("Views", ignoreCase = true) -> views = Counts.parse(text)
            }
        }

        return ThreadSummary(
            id = id,
            title = title,
            author = Text.squash(
                (li.selectFirst("div.name_of_author a.username") ?: li.selectFirst("a.username"))?.text(),
            )?.takeIf { it.isNotEmpty() },
            postTime = Text.squash(li.selectFirst("div.post_time")?.text())?.takeIf { it.isNotEmpty() },
            replies = replies,
            views = views,
            sticky = li.selectFirst("div.sticky") != null,
            locked = li.hasClass("lock"),
        )
    }
}
