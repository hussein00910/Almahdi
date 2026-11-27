package org.alyamani.almahdi.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.alyamani.almahdi.data.LanguageSettings
import org.alyamani.almahdi.parser.SiteLanguage
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: LanguageSettings,
) : ViewModel() {

    val language: StateFlow<SiteLanguage> = settings.language.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SiteLanguage.AR,
    )

    fun choose(language: SiteLanguage) {
        viewModelScope.launch { settings.setLanguage(language) }
    }
}
