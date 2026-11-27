package org.alyamani.almahdi.parser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Reads the list of sections from the front page or from a section page.
 *
 * Real sections are `li.forumbit_post` with an `id` of `forum<N>`. The page also
 * contains `li.forumbit_nopost` elements with an `id` of `cat<N>`: those are
 * grouping categories whose markup *nests* the real sections inside them, so
 * reading titles globally would report a category as if it were a section. The id
 * is therefore taken from the element's own `id` attribute, and only
 * `li.forumbit_post` is considered.
 */
object ForumListParser {

    private val FORUM_ID = Regex("""^forum(\d+)$""")

    fun parse(html: String): ParseResult<List<ForumNode>> =
        parse(Jsoup.parse(html, SiteUrls.BASE))

    internal fun parse(doc: Document): ParseResult<List<ForumNode>> {
        val nodes = doc.select("li.forumbit_post").mapNotNull { node(it) }
        return if (nodes.isEmpty()) {
            ParseResult.Failure("no li.forumbit_post elements found")
        } else {
            ParseResult.Success(nodes)
        }
    }

    private fun node(li: Element): ForumNode? {
        val link = li.selectFirst("h2.forumtitle a") ?: return null
        val id = FORUM_ID.find(li.id())?.groupValues?.get(1)?.toIntOrNull()
            ?: SiteUrls.forumIdOf(link.attr("href"))
            ?: return null
        val title = Text.squash(link.text()).orEmpty()
        if (title.isEmpty()) return null

        var threads: Int? = null
        var posts: Int? = null
        // A section page uses ul.forumstats_2; the front page uses ul.forumstats.
        for (stat in li.select("ul.forumstats li, ul.forumstats_2 li")) {
            val text = stat.text()
            when {
                text.contains("المواضيع") || text.contains("Threads", ignoreCase = true) ->
                    threads = Counts.parse(text)
                text.contains("المشاركات") || text.contains("Posts", ignoreCase = true) ->
                    posts = Counts.parse(text)
            }
        }
        return ForumNode(id = id, title = title, threadCount = threads, postCount = posts)
    }
}

/** Reads the first integer out of a label such as "المواضيع: 1,470". */
internal object Counts {
    private val NUMBER = Regex("""[\d٠-٩][\d,٬٠-٩]*""")

    fun parse(text: String): Int? {
        val raw = NUMBER.find(text)?.value ?: return null
        val digits = buildString {
            for (c in raw) when {
                c in '0'..'9' -> append(c)
                c in '٠'..'٩' -> append(c - '٠')  // Arabic-Indic digits
                else -> Unit                                      // thousands separators
            }
        }
        return digits.toIntOrNull()
    }
}
