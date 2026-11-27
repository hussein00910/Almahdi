package org.alyamani.almahdi.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.alyamani.almahdi.data.ForumRepository
import org.alyamani.almahdi.data.BookmarkStore
import org.alyamani.almahdi.data.Loaded
import org.alyamani.almahdi.parser.Post
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.parser.ThreadContent
import org.alyamani.almahdi.ui.nav.Routes
import javax.inject.Inject

enum class ReaderNotice { Offline, FromCache }

data class ReaderUiState(
    val loading: Boolean = true,
    val title: String = "",
    val posts: List<Post> = emptyList(),
    val nextUrl: String? = null,
    val previousUrls: List<String> = emptyList(),
    val bookmarked: Boolean = false,
    val notice: ReaderNotice? = null,
    val webViewUrl: String? = null,
) {
    val hasMore: Boolean get() = nextUrl != null
    val hasPrevious: Boolean get() = previousUrls.isNotEmpty()
}

/**
 * Drives one thread, a page at a time.
 *
 * Pages replace one another rather than appending: the site paginates threads
 * itself, a page starts at its first post, and that keeps the rendered document
 * small enough to stay responsive on a long thread.
 */
@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val repository: ForumRepository,
    private val library: BookmarkStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val threadUrl: String = SiteUrls.thread(
        requireNotNull(savedStateHandle.get<String>(Routes.ARG_THREAD_ID)?.toIntOrNull()) {
            "thread route is missing its ${Routes.ARG_THREAD_ID}"
        },
    )

    private val _state = MutableStateFlow(ReaderUiState())
    val state: StateFlow<ReaderUiState> = _state.asStateFlow()

    private var currentUrl: String = threadUrl

    init {
        load(threadUrl, previous = emptyList())
        viewModelScope.launch {
            library.observeIsBookmarked(threadUrl).collect { saved ->
                _state.value = _state.value.copy(bookmarked = saved)
            }
        }
    }

    fun retry() = load(currentUrl, _state.value.previousUrls)

    fun loadNext() {
        val next = _state.value.nextUrl ?: return
        load(next, _state.value.previousUrls + currentUrl)
    }

    fun loadPrevious() {
        val previous = _state.value.previousUrls.lastOrNull() ?: return
        load(previous, _state.value.previousUrls.dropLast(1))
    }

    fun toggleBookmark() {
        viewModelScope.launch {
            library.toggleBookmark(threadUrl, _state.value.title.ifEmpty { threadUrl })
        }
    }

    fun webViewHandled() {
        _state.value = _state.value.copy(webViewUrl = null)
    }

    private fun load(url: String, previous: List<String>) {
        currentUrl = url
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, notice = null)
            when (val loaded = repository.thread(url)) {
                is Loaded.Fresh -> show(loaded.value, previous, null)
                is Loaded.Cached -> show(loaded.value, previous, ReaderNotice.FromCache)
                is Loaded.NeedsWebView -> _state.value = _state.value.copy(
                    loading = false,
                    webViewUrl = loaded.url,
                )
                Loaded.Offline -> _state.value = _state.value.copy(
                    loading = false,
                    notice = ReaderNotice.Offline,
                )
            }
        }
    }

    private fun show(content: ThreadContent, previous: List<String>, notice: ReaderNotice?) {
        _state.value = _state.value.copy(
            loading = false,
            title = content.title,
            posts = content.posts,
            nextUrl = content.nextUrl,
            previousUrls = previous,
            notice = notice,
        )
        // Only the thread's own address is remembered, not the page within it.
        viewModelScope.launch {
            library.recordRead(threadUrl, content.title.ifEmpty { threadUrl })
        }
    }
}
