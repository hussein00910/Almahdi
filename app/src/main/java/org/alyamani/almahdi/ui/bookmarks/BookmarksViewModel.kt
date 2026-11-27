package org.alyamani.almahdi.ui.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.alyamani.almahdi.data.LibraryRepository
import javax.inject.Inject

data class SavedItem(val url: String, val title: String)

data class LibraryUiState(
    val bookmarks: List<SavedItem> = emptyList(),
    val recent: List<SavedItem> = emptyList(),
)

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val library: LibraryRepository,
) : ViewModel() {

    val state: StateFlow<LibraryUiState> =
        combine(library.observeBookmarks(), library.observeRecent()) { saved, recent ->
            LibraryUiState(
                bookmarks = saved.map { SavedItem(it.url, it.title) },
                recent = recent.map { SavedItem(it.url, it.title) },
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState(),
        )
}
