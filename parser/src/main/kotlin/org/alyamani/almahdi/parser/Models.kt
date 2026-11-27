package org.alyamani.almahdi.parser

/** A forum section as listed on the site's front page or inside another section. */
data class ForumNode(
    val id: Int,
    val title: String,
    val threadCount: Int?,
    val postCount: Int?,
)

/** One row in a section's thread list. */
data class ThreadSummary(
    val id: Int,
    val title: String,
    val author: String?,
    val postTime: String?,
    val replies: Int?,
    val views: Int?,
    val sticky: Boolean,
    val locked: Boolean,
)

/** One post inside a thread. [contentHtml] is raw site HTML and must be sanitized before display. */
data class Post(
    val id: Int,
    val number: Int,
    val date: String,
    val contentHtml: String,
)

/**
 * One page of a paginated listing. [nextUrl] is already normalized, and is null on
 * the last page.
 */
data class Page<T>(
    val items: List<T>,
    val nextUrl: String?,
)

/**
 * The result of parsing a page. Parsers never throw on unexpected markup: the site
 * is a third-party vBulletin install that can change its templates at any time, and
 * the app answers a [Failure] by opening the same URL in a WebView instead.
 */
sealed interface ParseResult<out T> {
    data class Success<T>(val value: T) : ParseResult<T>
    data class Failure(val reason: String) : ParseResult<Nothing>
}
