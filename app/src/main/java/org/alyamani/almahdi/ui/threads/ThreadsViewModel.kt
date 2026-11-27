package org.alyamani.almahdi.ui.threads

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
import org.alyamani.almahdi.parser.SectionContent
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.parser.ThreadSummary
import org.alyamani.almahdi.ui.nav.Routes
import javax.inject.Inject

data class ThreadsUiState(
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val subforums: List<ForumNode> = emptyList(),
    val pinned: List<ThreadSummary> = emptyList(),
    val threads: List<ThreadSummary> = emptyList(),
    val nextUrl: String? = null,
    val fromCache: Boolean = false,
    val offline: Boolean = false,
    /** Set when a "load more" failed; the rows already on screen stay. */
    val loadMoreFailed: Boolean = false,
    val webViewUrl: String? = null,
) {
    val hasMore: Boolean get() = nextUrl != null
    val isEmpty: Boolean get() = subforums.isEmpty() && pinned.isEmpty() && threads.isEmpty()
}

@HiltViewModel
class ThreadsViewModel @Inject constructor(
    private val repository: ForumRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val sectionUrl: String = SiteUrls.forum(
        requireNotNull(savedStateHandle.get<String>(Routes.ARG_FORUM_ID)?.toIntOrNull()) {
            "section route is missing its ${Routes.ARG_FORUM_ID}"
        },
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
                loadMoreFailed = false,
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
                    // A failed "load more" must not throw away what is already shown.
                    offline = !append,
                    loadMoreFailed = append,
                )
            }
        }
    }

    private fun merge(
        content: SectionContent,
        append: Boolean,
        fromCache: Boolean,
    ) {
        val current = _state.value
        _state.value = current.copy(
            loading = false,
            loadingMore = false,
            // Subsections and pinned threads belong to the section, not to a page:
            // vBulletin repeats the pinned block on every page, so only the first
            // page sets them.
            subforums = if (append) current.subforums else content.subforums,
            pinned = if (append) current.pinned else content.pinned,
            // distinctBy guards the remaining case the parser cannot: an active forum
            // can bump a thread between two fetches so it lands on both pages, and a
            // repeated key crashes a lazy list.
            threads = if (append) {
                (current.threads + content.threads).distinctBy { it.id }
            } else {
                content.threads
            },
            nextUrl = content.nextUrl,
            fromCache = fromCache,
            offline = false,
            loadMoreFailed = false,
        )
    }
}
