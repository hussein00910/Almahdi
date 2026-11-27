package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HtmlSanitizerTest {

    @Test
    fun removesScriptAndIframe() {
        val clean = HtmlSanitizer.clean("<p>hello</p><script>steal()</script><iframe src='//evil.test'></iframe>")
        assertFalse(clean.contains("script", ignoreCase = true))
        assertFalse(clean.contains("iframe", ignoreCase = true))
        assertTrue(clean.contains("hello"))
    }

    @Test
    fun removesEventHandlers() {
        val clean = HtmlSanitizer.clean("<img src='images/a.png' onerror='x()'>")
        assertFalse(clean.contains("onerror", ignoreCase = true))
    }

    @Test
    fun absolutizesRelativeImagesAndLinks() {
        val clean = HtmlSanitizer.clean(
            "<img src='images/a.png'><a href='showthread.php?t=5'>go</a>",
        )
        assertTrue(clean.contains("${SiteUrls.BASE}/images/a.png"))
        assertTrue(clean.contains("${SiteUrls.BASE}/showthread.php?t=5"))
    }

    @Test
    fun keepsFontColourUsedForVerses() {
        val clean = HtmlSanitizer.clean("""<font color="#008000">نص</font>""")
        assertTrue(clean.contains("color"))
        assertTrue(clean.contains("نص"))
    }

    @Test
    fun dropsInlineStyleThatCouldCoverTheReader() {
        // Posts are member-written and render in a WebView, so arbitrary CSS is not
        // allowed through; the text itself survives.
        val clean = HtmlSanitizer.clean(
            """<div style="position:fixed;inset:0;background:red">نص</div>""",
        )
        assertFalse(clean.contains("position:fixed"))
        assertFalse(clean.contains("style"))
        assertTrue(clean.contains("نص"))
    }

    @Test
    fun realPostContentSurvives() {
        val result = ThreadParser.parse(Fixtures.load(Fixtures.THREAD_P422668))
        val post = (result as ParseResult.Success).value.posts.single()
        val clean = HtmlSanitizer.clean(post.contentHtml)
        assertTrue(clean.contains("الإمام المهديّ"))
        assertFalse(clean.contains("<script", ignoreCase = true))
    }
}
