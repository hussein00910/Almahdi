package org.alyamani.almahdi.ui.sections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.alyamani.almahdi.data.ForumRepository
import org.alyamani.almahdi.data.LanguageSettings
import org.alyamani.almahdi.data.Loaded
import org.alyamani.almahdi.parser.ForumNode
import org.alyamani.almahdi.parser.SiteLanguage
import javax.inject.Inject

data class SectionsUiState(
    val loading: Boolean = true,
    val language: SiteLanguage = SiteLanguage.AR,
    val nodes: List<ForumNode> = emptyList(),
    val fromCache: Boolean = false,
    val error: SectionsError? = null,
    /** Set when the front page could not be parsed; the screen opens it in a WebView. */
    val webViewUrl: String? = null,
)

enum class SectionsError { OFFLINE }

@HiltViewModel
class SectionsViewModel @Inject constructor(
    private val repository: ForumRepository,
    private val settings: LanguageSettings,
) : ViewModel() {

    private val _state = MutableStateFlow(SectionsUiState())
    val state: StateFlow<SectionsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Re-reads the front page whenever the reader switches language.
            settings.language.collectLatest { language ->
                _state.value = _state.value.copy(loading = true, language = language, error = null)
                apply(language, repository.sections(language))
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val language = _state.value.language
            _state.value = _state.value.copy(loading = true, error = null)
            apply(language, repository.sections(language))
        }
    }

    fun webViewHandled() {
        _state.value = _state.value.copy(webViewUrl = null)
    }

    private fun apply(language: SiteLanguage, loaded: Loaded<List<ForumNode>>) {
        _state.value = when (loaded) {
            is Loaded.Fresh -> SectionsUiState(loading = false, language = language, nodes = loaded.value)
            is Loaded.Cached -> SectionsUiState(
                loading = false,
                language = language,
                nodes = loaded.value,
                fromCache = true,
            )
            is Loaded.NeedsWebView -> SectionsUiState(
                loading = false,
                language = language,
                webViewUrl = loaded.url,
            )
            Loaded.Offline -> SectionsUiState(
                loading = false,
                language = language,
                error = SectionsError.OFFLINE,
            )
        }
    }
}
