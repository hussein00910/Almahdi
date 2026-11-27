package org.alyamani.almahdi.data

import kotlinx.coroutines.flow.Flow
import org.alyamani.almahdi.parser.SiteLanguage

/**
 * The reader's language choice. [SettingsStore] is the real one; a view model
 * depends on this so it can be tested without an Android Context.
 */
interface LanguageSettings {
    val language: Flow<SiteLanguage>
    suspend fun setLanguage(language: SiteLanguage)
}
