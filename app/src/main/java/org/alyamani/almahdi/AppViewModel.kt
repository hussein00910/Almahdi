package org.alyamani.almahdi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.alyamani.almahdi.data.LanguageSettings
import org.alyamani.almahdi.parser.SiteLanguage
import javax.inject.Inject

/** Holds the one setting the whole shell needs: which language is being read. */
@HiltViewModel
class AppViewModel @Inject constructor(
    settings: LanguageSettings,
) : ViewModel() {

    val language: StateFlow<SiteLanguage> = settings.language.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SiteLanguage.AR,
    )
}
