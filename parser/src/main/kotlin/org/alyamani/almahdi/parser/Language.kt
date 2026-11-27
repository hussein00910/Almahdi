package org.alyamani.almahdi.parser

/** The two site languages this app carries. */
enum class SiteLanguage { AR, EN }

/**
 * Maps a section id to the language it belongs to.
 *
 * The forum publishes the same material in more than twenty languages. This app
 * ships Arabic and English only, so every other language's section is listed here
 * and reported as `null` (out of scope) rather than shown.
 *
 * Ids were read off the live front page on 2026-11-27. A section added later and
 * not listed here falls through to [SiteLanguage.AR]: the site is Arabic-first and
 * its own new sections are Arabic, so that is the safe default. If a new language
 * section appears, add its id to [excludedRoots].
 */
object LanguageCatalog {

    /** Sections written in English: the English forum, its channels and its X account. */
    val englishRoots: Set<Int> = setOf(24, 149, 186, 191)

    /** Sections in a language this app does not carry. */
    val excludedRoots: Set<Int> = setOf(
        19,                             // أقسام الترجمة — the category grouping every language
        54, 151,                        // Persian: section, channel
        26, 150,                        // French: section, channel
        57,                             // Turkish
        25, 63, 64, 154,                // German, Italian, Spanish, Spanish channel
        90, 98, 184, 185,               // Russian, Kurdish, Oluganda, Pashto
        100, 170,                       // Swahili: section, channel
        135, 139, 171,                  // Dutch, Chinese, Chinese channel
        141, 138, 67,                   // Hebrew, Norwegian, Malay
        142,                            // لغات أخرى / Other languages
    )

    /** The language of [forumId], or null when the section is out of scope. */
    fun languageOf(forumId: Int): SiteLanguage? = when (forumId) {
        in excludedRoots -> null
        in englishRoots -> SiteLanguage.EN
        else -> SiteLanguage.AR
    }
}
