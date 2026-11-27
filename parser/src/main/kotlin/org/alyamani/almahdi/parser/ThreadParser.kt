package org.alyamani.almahdi.parser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Reads one page of posts from `showthread.php`.
 *
 * The post body lives in `div.pz-post-content`; `div.postbody div.content` is kept
 * as a fallback for the older template still used on some pages. [Post.contentHtml]
 * is raw site HTML — pass it through [HtmlSanitizer] before display.
 */
object ThreadParser {

    private val POST_ID = Regex("""^post_?(\d+)$""")

    fun parse(html: String): ParseResult<Page<Post>> =
        parse(Jsoup.parse(html, SiteUrls.BASE))

    internal fun parse(doc: Document): ParseResult<Page<Post>> {
        val posts = doc.select("li.postbit").mapNotNull { post(it) }
        return if (posts.isEmpty()) {
            // A deleted thread, a permissions page or an error page all land here.
            // The caller opens the same URL in a WebView rather than showing nothing.
            ParseResult.Failure("no li.postbit elements found")
        } else {
            ParseResult.Success(Page(items = posts, nextUrl = Pagination.nextUrl(doc)))
        }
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
