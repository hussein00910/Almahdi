package org.alyamani.almahdi.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LanguageTest {

    @Test
    fun englishSectionsAreEnglish() {
        assertEquals(SiteLanguage.EN, LanguageCatalog.languageOf(24))
        assertEquals(SiteLanguage.EN, LanguageCatalog.languageOf(149))
    }

    @Test
    fun otherLanguagesAreOutOfScope() {
        assertNull(LanguageCatalog.languageOf(54))  // فارسي
        assertNull(LanguageCatalog.languageOf(26))  // Français
    }

    @Test
    fun translationCategoryIsOutOfScope() {
        // Section 19 groups every language, so it is not an Arabic section.
        assertNull(LanguageCatalog.languageOf(19))
    }

    @Test
    fun remainingSectionsAreArabic() {
        assertEquals(SiteLanguage.AR, LanguageCatalog.languageOf(33))
    }

    @Test
    fun englishSubsectionsAreEnglish() {
        assertEquals(SiteLanguage.EN, LanguageCatalog.languageOf(155))  // Other Translations
        assertEquals(SiteLanguage.EN, LanguageCatalog.languageOf(69))   // Post your questions here
    }

    @Test
    fun languageSubsectionsAreOutOfScope() {
        assertNull(LanguageCatalog.languageOf(158))  // ترجمه‌های دیگر, inside فارسي
        assertNull(LanguageCatalog.languageOf(147))  // the per-language channel group
        assertNull(LanguageCatalog.languageOf(189))  // the per-language X account group
    }

    @Test
    fun englishAndExcludedSetsDoNotOverlap() {
        assertEquals(emptySet(), LanguageCatalog.englishRoots intersect LanguageCatalog.excludedRoots)
    }
}
