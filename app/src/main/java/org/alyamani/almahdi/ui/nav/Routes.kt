package org.alyamani.almahdi.ui.nav

import android.net.Uri

/**
 * Screen addresses. A forum URL travels inside a route, so it is percent-encoded
 * on the way in and decoded on the way out.
 */
object Routes {
    const val SECTIONS = "sections"
    const val BOOKMARKS = "bookmarks"
    const val SEARCH = "search"
    const val SETTINGS = "settings"

    const val SECTION = "section/{url}"
    const val THREAD = "thread/{url}"
    const val WEB = "web/{url}"

    const val ARG_URL = "url"

    fun section(url: String): String = "section/${Uri.encode(url)}"
    fun thread(url: String): String = "thread/${Uri.encode(url)}"
    fun web(url: String): String = "web/${Uri.encode(url)}"
}
