package org.alyamani.almahdi.parser

/**
 * Metadata text on this site carries non-breaking spaces and bidi control marks
 * (RLM/LRM around dates, for instance). They are invisible but they break equality
 * checks, date formatting and search, so every short text field a parser returns is
 * squashed to single plain spaces.
 *
 * Post content HTML is never passed through here: its markup and its bidi marks are
 * part of the document.
 */
internal object Text {

    private const val BIDI_MARKS = "‎‏‪‫‬⁦⁧⁨⁩"
    private val WHITESPACE = Regex("""\s+""")

    fun squash(text: String?): String? {
        if (text == null) return null
        val stripped = buildString(text.length) {
            for (c in text) when {
                c == '\u00a0' -> append(' ')  // NBSP: the \s class does not match it
                c in BIDI_MARKS -> Unit
                else -> append(c)
            }
        }
        return WHITESPACE.replace(stripped, " ").trim()
    }
}
