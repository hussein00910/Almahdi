package org.alyamani.almahdi.parser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Reads a section page's thread rows from `forumdisplay.php`.
 *
 * The page holds two lists of `li.threadbit`: `ol#threads` is the thread list, and
 * `ol#stickies` is the pinned block. vBulletin re-renders the pinned block on
 * *every* page of the section, so [parse] returns the list alone and [parsePinned]
 * returns the pinned rows. Treating all forty rows as one list would append the same
 * twenty pinned threads on every page.
 */
object ThreadListParser {

    private val THREAD_ID = Regex("""^thread_?(\d+)$""")

    fun parse(html: String): ParseResult<Page<ThreadSummary>> =
        parse(Jsoup.parse(html, SiteUrls.BASE))

    internal fun parse(doc: Document): ParseResult<Page<ThreadSummary>> {
        val items = listRows(doc).mapNotNull { summary(it) }
        return if (items.isEmpty()) {
            ParseResult.Failure("no li.threadbit elements found outside the pinned block")
        } else {
            ParseResult.Success(Page(items = items, nextUrl = Pagination.nextUrl(doc)))
        }
    }

    /** The section's pinned threads, which belong to the section and not to a page. */
    internal fun parsePinned(doc: Document): List<ThreadSummary> =
        doc.select("ol#stickies li.threadbit").mapNotNull { summary(it) }

    /**
     * The thread list's own rows. Older templates carry no `ol#threads`, so anything
     * outside the pinned block counts as the list.
     */
    private fun listRows(doc: Document): List<Element> =
        if (doc.selectFirst("ol#threads") != null) {
            doc.select("ol#threads li.threadbit")
        } else {
            doc.select("li.threadbit").filter { row -> row.parents().none { it.id() == "stickies" } }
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
