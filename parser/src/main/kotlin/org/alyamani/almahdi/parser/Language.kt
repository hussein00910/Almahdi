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
 * Ids come from the site's own section list on its search page (search.php), read
 * on 2026-11-27 — the one place the forum publishes every section with its parent.
 * A section added later and not listed here falls through to [SiteLanguage.AR]: the
 * site is Arabic-first and its own new sections are Arabic, so that is the safe
 * default. If a new language section appears, add its id to [excludedRoots].
 */
object LanguageCatalog {

    /**
     * Sections written in English: the English forum and its two subsections, the
     * English YouTube channel sections, and the English X account section.
     */
    val englishRoots: Set<Int> = setOf(24, 69, 155, 149, 186, 191)

    /** Sections in a language this app does not carry. */
    val excludedRoots: Set<Int> = setOf(
        // Groups that hold sections in several languages at once.
        19,                             // *** International Section ***
        147,                            // the YouTube channel sections, one per language
        189,                            // the X account sections, one per language
        54, 151, 158,                   // Persian: section, channel, other translations
        26, 150, 156, 157,              // French: section, channel, questions, translations
        57,                             // Turkish
        25,                             // German
        63, 169,                        // Italian: section, questions
        64, 154, 159, 161,              // Spanish: section, channel, translations, questions
        90,                             // Russian
        98, 168,                        // Kurdish: section, other translations
        184, 185,                       // Oluganda, Pashto
        100, 170,                       // Swahili: section, channel
        135,                            // Dutch
        139, 171,                       // Chinese: section, channel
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
