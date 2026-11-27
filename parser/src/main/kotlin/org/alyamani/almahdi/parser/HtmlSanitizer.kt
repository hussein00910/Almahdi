package org.alyamani.almahdi.parser

import org.jsoup.Jsoup
import org.jsoup.safety.Safelist

/**
 * Cleans a post's HTML before it is rendered.
 *
 * Post bodies are third-party HTML: they must not be able to run script, pull in a
 * frame, or submit a form. jsoup's relaxed safelist is used rather than a
 * hand-written tag filter, because an allow-list maintained upstream is far more
 * likely to be right than one written here.
 *
 * Two things are added to it. `font` with its colour and size attributes, plus
 * `style` and `dir`, are kept because the site marks Qur'anic verses and emphasis
 * that way and stripping them would flatten the reading experience. And relative
 * URLs are resolved against the site, so an image written as `images/x.png` still
 * loads once the HTML is out of its original page.
 */
object HtmlSanitizer {

    private val safelist: Safelist = Safelist.relaxed()
        .addTags("font")
        .addAttributes("font", "color", "size", "face")
        .addAttributes(":all", "style", "dir")
        .preserveRelativeLinks(false)

    fun clean(html: String, baseUrl: String = SiteUrls.BASE): String =
        Jsoup.clean(html, baseUrl, safelist)
}
