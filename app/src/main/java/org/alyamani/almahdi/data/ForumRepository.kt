package org.alyamani.almahdi.data

import org.alyamani.almahdi.parser.ForumNode
import org.alyamani.almahdi.parser.LanguageCatalog
import org.alyamani.almahdi.parser.ParseResult
import org.alyamani.almahdi.parser.SectionContent
import org.alyamani.almahdi.parser.SectionParser
import org.alyamani.almahdi.parser.SiteLanguage
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.parser.ThreadContent
import org.alyamani.almahdi.parser.ThreadParser
import javax.inject.Inject
import javax.inject.Singleton

/** Reads the forum: sections, section contents and threads. */
@Singleton
class ForumRepository @Inject constructor(
    private val client: PageSource,
    private val cache: PageCache,
) {

    /** The front page's sections, narrowed to [language]. */
    suspend fun sections(language: SiteLanguage): Loaded<List<ForumNode>> =
        when (val loaded = load(SiteUrls.BASE + "/", SectionParser::parse)) {
            is Loaded.Fresh -> Loaded.Fresh(loaded.value.subforums.inLanguage(language))
            is Loaded.Cached -> Loaded.Cached(loaded.value.subforums.inLanguage(language))
            is Loaded.NeedsWebView -> loaded
            Loaded.Offline -> Loaded.Offline
        }

    /** One page of a section: its subsections, its threads and the next page. */
    suspend fun section(url: String): Loaded<SectionContent> = load(url, SectionParser::parse)

    /** One page of a thread's posts. */
    suspend fun thread(url: String): Loaded<ThreadContent> = load(url, ThreadParser::parse)

    private fun List<ForumNode>.inLanguage(language: SiteLanguage): List<ForumNode> =
        filter { LanguageCatalog.languageOf(it.id) == language }

    /**
     * Fetch, parse, and store on success; on a network failure fall back to the
     * stored copy. A page that parses to a [ParseResult.Failure] is reported as
     * [Loaded.NeedsWebView] and deliberately not cached, so a template change does
     * not pin an unparseable page in the cache.
     */
    private suspend fun <T> load(
        url: String,
        parse: (String) -> ParseResult<T>,
    ): Loaded<T> {
        val key = SiteUrls.normalize(url)
        val fetched = client.fetch(key)
        fetched.getOrNull()?.let { html ->
            return when (val parsed = parse(html)) {
                is ParseResult.Success -> {
                    // Storing is best effort: a full disk must not fail a good page.
                    runCatching { cache.put(key, html) }
                    Loaded.Fresh(parsed.value)
                }
                is ParseResult.Failure -> Loaded.NeedsWebView(key)
            }
        }
        val stored = runCatching { cache.get(key) }.getOrNull() ?: return Loaded.Offline
        return when (val parsed = parse(stored)) {
            is ParseResult.Success -> Loaded.Cached(parsed.value)
            is ParseResult.Failure -> Loaded.Offline
        }
    }
}
