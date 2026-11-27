package org.alyamani.almahdi.ui.threads

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.alyamani.almahdi.data.ForumRepository
import org.alyamani.almahdi.data.Loaded
import org.alyamani.almahdi.parser.ForumNode
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.parser.ThreadSummary
import org.alyamani.almahdi.ui.nav.Routes
import javax.inject.Inject

data class ThreadsUiState(
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val subforums: List<ForumNode> = emptyList(),
    val threads: List<ThreadSummary> = emptyList(),
    val nextUrl: String? = null,
    val fromCache: Boolean = false,
    val offline: Boolean = false,
    val webViewUrl: String? = null,
) {
    val hasMore: Boolean get() = nextUrl != null
}

@HiltViewModel
class ThreadsViewModel @Inject constructor(
    private val repository: ForumRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val sectionUrl: String = SiteUrls.normalize(
        // The route carries the URL percent-encoded.
        Uri.decode(savedStateHandle.get<String>(Routes.ARG_URL).orEmpty()),
    )

    private val _state = MutableStateFlow(ThreadsUiState())
    val state: StateFlow<ThreadsUiState> = _state.asStateFlow()

    init {
        load(sectionUrl, append = false)
    }

    fun retry() = load(sectionUrl, append = false)

    /** Loads the next page and appends it, keeping what is already on screen. */
    fun loadMore() {
        val next = _state.value.nextUrl ?: return
        if (_state.value.loadingMore) return
        load(next, append = true)
    }

    fun webViewHandled() {
        _state.value = _state.value.copy(webViewUrl = null)
    }

    private fun load(url: String, append: Boolean) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = !append,
                loadingMore = append,
                offline = false,
            )
            when (val loaded = repository.section(url)) {
                is Loaded.Fresh -> merge(loaded.value, append, fromCache = false)
                is Loaded.Cached -> merge(loaded.value, append, fromCache = true)
                is Loaded.NeedsWebView -> _state.value = _state.value.copy(
                    loading = false,
                    loadingMore = false,
                    webViewUrl = loaded.url,
                )
                Loaded.Offline -> _state.value = _state.value.copy(
                    loading = false,
                    loadingMore = false,
                    offline = true,
                )
            }
        }
    }

    private fun merge(
        content: org.alyamani.almahdi.parser.SectionContent,
        append: Boolean,
        fromCache: Boolean,
    ) {
        val current = _state.value
        _state.value = current.copy(
            loading = false,
            loadingMore = false,
            // Subsections belong to the section itself, so only the first page sets them.
            subforums = if (append) current.subforums else content.subforums,
            threads = if (append) current.threads + content.threads else content.threads,
            nextUrl = content.nextUrl,
            fromCache = fromCache,
            offline = false,
        )
    }
}
