package org.alyamani.almahdi.ui.nav

import android.net.Uri

/**
 * Screen addresses.
 *
 * Sections and threads travel as plain ids, not as percent-encoded URLs: the forum
 * addresses both by id, so an id needs no encoding, cannot be double-decoded, and
 * keeps `android.net.Uri` out of the view models — which also makes them testable as
 * plain JVM unit tests. Only the WebView route carries a full URL, because it has to.
 */
object Routes {
    const val SECTIONS = "sections"
    const val BOOKMARKS = "bookmarks"
    const val SEARCH = "search"
    const val SETTINGS = "settings"

    const val SECTION = "section/{forumId}"
    const val THREAD = "thread/{threadId}"
    const val WEB = "web/{url}"

    const val ARG_FORUM_ID = "forumId"
    const val ARG_THREAD_ID = "threadId"
    const val ARG_URL = "url"

    fun section(forumId: Int): String = "section/$forumId"
    fun thread(threadId: Int): String = "thread/$threadId"
    fun web(url: String): String = "web/${Uri.encode(url)}"
}
