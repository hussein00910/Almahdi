package org.alyamani.almahdi.parser

import org.jsoup.parser.Parser

/**
 * Builds and normalizes URLs for nasser-alyamani.org.
 *
 * vBulletin appends a per-visitor session id (`s=...`) to almost every link, so the
 * same page arrives under many different URLs. Everything that keys on a URL — the
 * HTTP cache, bookmarks, "already read" state — would fragment without stripping it,
 * so [normalize] is applied before a URL is fetched, stored or compared.
 */
object SiteUrls {

    const val BASE: String = "https://nasser-alyamani.org"

    private const val HOST = "nasser-alyamani.org"
    private const val SESSION_PARAM = "s"

    fun forum(id: Int): String = "$BASE/forumdisplay.php?f=$id"

    fun thread(id: Int): String = "$BASE/showthread.php?t=$id"

    /**
     * Returns [url] as an absolute URL with the session parameter and any fragment
     * removed. Relative URLs resolve against [BASE]. Query parsing is done on the
     * query string itself rather than with a regex over the whole URL, so a value
     * that happens to contain `s=` is never mistaken for the session parameter.
     */
    fun normalize(url: String): String {
        val absolute = toAbsolute(decodeEntities(url))
        val withoutFragment = absolute.substringBefore('#')
        val path = withoutFragment.substringBefore('?')
        val query = withoutFragment.substringAfter('?', "")
        val kept = query.split('&')
            .filter { it.isNotEmpty() }
            .filterNot { it.substringBefore('=') == SESSION_PARAM }
        return if (kept.isEmpty()) path else path + "?" + kept.joinToString("&")
    }

    /** The `f` (section) id in [url], or null if it carries none. */
    fun forumIdOf(url: String): Int? = idParam(url, "f")

    /** The `t` (thread) id in [url], or null if it carries none. */
    fun threadIdOf(url: String): Int? = idParam(url, "t")

    private fun idParam(url: String, key: String): Int? {
        val query = toAbsolute(decodeEntities(url)).substringBefore('#').substringAfter('?', "")
        if (query.isEmpty()) return null
        for (pair in query.split('&')) {
            if (pair.isEmpty()) continue
            val name = pair.substringBefore('=')
            if (name == key) return pair.substringAfter('=', "").toIntOrNull()
        }
        // The front page also links sections as `forumdisplay.php?33`, with the id as
        // a bare query string and no parameter name.
        if (key == "f" && !query.contains('=') && !query.contains('&')) return query.toIntOrNull()
        return null
    }

    private fun decodeEntities(url: String): String =
        Parser.unescapeEntities(url.trim(), true)

    private fun toAbsolute(url: String): String = when {
        url.startsWith("https://", ignoreCase = true) -> url
        // The site is HTTPS-only and the app forbids cleartext, so an http link to
        // this host is upgraded rather than left to fail or split the cache key.
        url.startsWith("http://$HOST", ignoreCase = true) -> "https://" + url.removePrefix("http://")
        url.startsWith("http://", ignoreCase = true) -> url
        url.startsWith("//") -> "https:$url"
        url.startsWith("/") -> BASE + url
        else -> "$BASE/$url"
    }
}
