package org.alyamani.almahdi.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.alyamani.almahdi.parser.SiteLanguage
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settings: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Which language's sections the reader wants to see. Arabic unless they change it. */
@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : LanguageSettings {
    override val language: Flow<SiteLanguage> = context.settings.data.map { prefs ->
        when (prefs[LANGUAGE]) {
            SiteLanguage.EN.name -> SiteLanguage.EN
            else -> SiteLanguage.AR
        }
    }

    override suspend fun setLanguage(language: SiteLanguage) {
        context.settings.edit { it[LANGUAGE] = language.name }
    }

    private companion object {
        val LANGUAGE = stringPreferencesKey("language")
    }
}
