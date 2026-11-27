package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SiteUrlsTest {

    private val session = "979d0e23c1d13c4743b4b4f2bdf703cd"

    @Test
    fun normalizeDropsSessionParam() {
        assertEquals(
            "${SiteUrls.BASE}/forumdisplay.php?f=24&stickypage=2",
            SiteUrls.normalize("${SiteUrls.BASE}/forumdisplay.php?f=24&s=$session&stickypage=2"),
        )
    }

    @Test
    fun normalizeKeepsUrlWithoutSession() {
        val url = "${SiteUrls.BASE}/forumdisplay.php?f=24&stickypage=2"
        assertEquals(url, SiteUrls.normalize(url))
    }

    @Test
    fun normalizeMakesRelativeAbsolute() {
        assertEquals("${SiteUrls.BASE}/showthread.php?t=5", SiteUrls.normalize("showthread.php?t=5"))
    }

    @Test
    fun idsAreExtracted() {
        assertEquals(24, SiteUrls.forumIdOf("${SiteUrls.BASE}/forumdisplay.php?f=24&s=x"))
        assertEquals(
            46926,
            SiteUrls.threadIdOf("${SiteUrls.BASE}/showthread.php?t=46926&s=x&goto=newpost"),
        )
        assertNull(SiteUrls.forumIdOf("${SiteUrls.BASE}/showthread.php?t=5"))
        assertNull(SiteUrls.threadIdOf("${SiteUrls.BASE}/forumdisplay.php?f=24"))
    }

    @Test
    fun bareForumIdFormIsRead() {
        // The front page links sections as forumdisplay.php?33
        assertEquals(33, SiteUrls.forumIdOf("${SiteUrls.BASE}/forumdisplay.php?33"))
    }

    @Test
    fun sessionOnlyLeavesNoQuestionMark() {
        assertEquals(
            "${SiteUrls.BASE}/register.php",
            SiteUrls.normalize("${SiteUrls.BASE}/register.php?s=$session"),
        )
    }

    @Test
    fun fragmentIsDropped() {
        assertEquals(
            "${SiteUrls.BASE}/showthread.php?t=53529&p=513259",
            SiteUrls.normalize("${SiteUrls.BASE}/showthread.php?t=53529&s=$session&p=513259#post513259"),
        )
    }

    @Test
    fun samePageWithAndWithoutSessionShareOneKey() {
        assertTrue(
            SiteUrls.normalize("${SiteUrls.BASE}/forumdisplay.php?f=192&s=$session") ==
                SiteUrls.normalize("${SiteUrls.BASE}/forumdisplay.php?f=192"),
        )
    }

    @Test
    fun ampEntityInHrefIsDecoded() {
        assertEquals(
            "${SiteUrls.BASE}/forumdisplay.php?f=24",
            SiteUrls.normalize("forumdisplay.php?f=24&amp;s=$session"),
        )
    }

    @Test
    fun threadIdIsNotReadFromPostParam() {
        assertNull(SiteUrls.threadIdOf("${SiteUrls.BASE}/showthread.php?p=422668"))
    }

    @Test
    fun httpOnThisHostIsUpgradedToHttps() {
        assertEquals(
            "${SiteUrls.BASE}/forumdisplay.php?f=24",
            SiteUrls.normalize("http://nasser-alyamani.org/forumdisplay.php?f=24"),
        )
    }

    @Test
    fun buildersProduceNormalizedUrls() {
        assertEquals(SiteUrls.forum(24), SiteUrls.normalize(SiteUrls.forum(24)))
        assertEquals(SiteUrls.thread(5), SiteUrls.normalize(SiteUrls.thread(5)))
    }
}
