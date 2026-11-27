package org.alyamani.almahdi.ui.reader

import org.alyamani.almahdi.parser.HtmlSanitizer
import org.alyamani.almahdi.parser.Post

/**
 * Builds the HTML document a thread page is rendered from.
 *
 * Post bodies are sanitized first, then wrapped in a stylesheet of our own, so the
 * reader gets the site's own emphasis — coloured verses, images, tables — with
 * app-controlled typography, generous line height for diacritics, and a dark mode.
 * Rendering post bodies as plain text instead would silently drop every image on a
 * site that publishes a lot of them.
 */
internal object PostDocument {

    fun build(posts: List<Post>, dark: Boolean): String {
        val background = if (dark) "#12140F" else "#FBF7EE"
        val foreground = if (dark) "#E6E3DA" else "#14281D"
        val muted = if (dark) "#9AA093" else "#5C6B5F"
        val rule = if (dark) "#2A2E26" else "#E3DCCB"
        val accent = if (dark) "#8FD3AE" else "#1F6F4A"

        val body = posts.joinToString("\n") { post ->
            """
            <article>
              <header><span class="num">${post.number}</span><span class="date">${post.date.escape()}</span></header>
              <section>${HtmlSanitizer.clean(post.contentHtml)}</section>
            </article>
            """.trimIndent()
        }

        return """
            <!DOCTYPE html>
            <html dir="rtl" lang="ar">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
              :root { color-scheme: ${if (dark) "dark" else "light"}; }
              body {
                margin: 0; padding: 16px 14px 48px;
                background: $background; color: $foreground;
                font-size: 18px; line-height: 2.0;
                font-family: serif;
                word-wrap: break-word;
              }
              article { border-bottom: 1px solid $rule; padding-bottom: 20px; margin-bottom: 20px; }
              article:last-child { border-bottom: 0; }
              header { display: flex; gap: 10px; align-items: center; margin-bottom: 10px;
                       font-size: 13px; line-height: 1.4; color: $muted; font-family: sans-serif; }
              .num { color: $accent; font-weight: 700; }
              img { max-width: 100%; height: auto; }
              table { max-width: 100%; border-collapse: collapse; }
              a { color: $accent; }
              blockquote {
                margin: 12px 0; padding: 8px 14px;
                border-inline-start: 3px solid $accent; color: $muted;
              }
              pre { white-space: pre-wrap; }
            </style>
            </head>
            <body>$body</body>
            </html>
        """.trimIndent()
    }

    private fun String.escape(): String = this
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
