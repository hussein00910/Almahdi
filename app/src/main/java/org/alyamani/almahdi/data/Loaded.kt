package org.alyamani.almahdi.data

/**
 * The outcome of asking the repository for a page.
 *
 * [NeedsWebView] is the important one: the site is a third-party vBulletin install
 * whose templates can change under us, so a page the parsers no longer understand
 * is not an error to show the reader — it is a page to open in a WebView, where it
 * still works.
 */
sealed interface Loaded<out T> {
    /** Parsed from a fresh response. */
    data class Fresh<T>(val value: T) : Loaded<T>

    /** Parsed from the stored copy, because the network was unreachable. */
    data class Cached<T>(val value: T) : Loaded<T>

    /** The page loaded but could not be parsed; open [url] in a WebView instead. */
    data class NeedsWebView(val url: String) : Loaded<Nothing>

    /** No network and nothing stored for this page. */
    data object Offline : Loaded<Nothing>
}
