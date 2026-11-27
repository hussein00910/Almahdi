package org.alyamani.almahdi.parser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/** One page of a thread: its title, its posts, and the next page. */
data class ThreadContent(
    val title: String,
    val posts: List<Post>,
    val nextUrl: String?,
)

/**
 * Reads one page of posts from `showthread.php`.
 *
 * The post body lives in `div.pz-post-content`; `div.postbody div.content` is kept
 * as a fallback for the older template still used on some pages. [Post.contentHtml]
 * is raw site HTML — pass it through [HtmlSanitizer] before display.
 */
object ThreadParser {

    private val POST_ID = Regex("""^post_?(\d+)$""")

    fun parse(html: String): ParseResult<ThreadContent> =
        parse(Jsoup.parse(html, SiteUrls.BASE))

    internal fun parse(doc: Document): ParseResult<ThreadContent> {
        val posts = doc.select("li.postbit").mapNotNull { post(it) }
        return if (posts.isEmpty()) {
            // A deleted thread, a permissions page or an error page all land here.
            // The caller opens the same URL in a WebView rather than showing nothing.
            ParseResult.Failure("no li.postbit elements found")
        } else {
            ParseResult.Success(
                ThreadContent(
                    title = title(doc),
                    posts = posts,
                    nextUrl = Pagination.nextUrl(doc),
                ),
            )
        }
    }

    /**
     * The thread's title. `og:title` is the clean one: `<title>` arrives with a
     * leading space and can be truncated, and the `h1` carries a "الموضوع:" label.
     */
    private fun title(doc: Document): String {
        doc.selectFirst("meta[property=og:title]")?.attr("content")
            ?.let { Text.squash(it) }
            ?.takeIf { it.isNotEmpty() }
            ?.let { return it }

        Text.squash(doc.title())?.takeIf { it.isNotEmpty() }?.let { return it }

        val heading = Text.squash(doc.selectFirst("h1")?.text()).orEmpty()
        for (label in listOf("الموضوع:", "Thread:")) {
            if (heading.startsWith(label)) return heading.removePrefix(label).trim()
        }
        return heading
    }

    private fun post(li: Element): Post? {
        val counter = li.selectFirst("a.postcounter")
        val id = POST_ID.find(li.id())?.groupValues?.get(1)?.toIntOrNull()
            ?: counter?.attr("name")?.let { Counts.parse(it) }
            ?: return null
        val body = li.selectFirst("div.pz-post-content")
            ?: li.selectFirst("div.postbody div.content")
            ?: return null
        val date = li.selectFirst("span.postdate span.date") ?: li.selectFirst("span.date")

        return Post(
            id = id,
            number = counter?.text()?.let { Counts.parse(it) } ?: 0,
            date = Text.squash(date?.text()).orEmpty(),
            contentHtml = body.html(),
        )
    }
}
