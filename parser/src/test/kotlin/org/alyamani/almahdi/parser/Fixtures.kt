package org.alyamani.almahdi.parser

/** Real pages saved from the live forum, used by every parser test. */
object Fixtures {
    const val FORUM_F24 = "forumdisplay_f24.html"
    const val THREAD_P422668 = "showthread_p422668.html"
    const val THREAD_MULTIPAGE = "showthread_multipage.html"

    fun load(name: String): String =
        requireNotNull(Fixtures::class.java.classLoader.getResourceAsStream(name)) {
            "fixture $name is missing from parser/src/test/resources"
        }.use { it.readBytes().toString(Charsets.UTF_8) }
}
