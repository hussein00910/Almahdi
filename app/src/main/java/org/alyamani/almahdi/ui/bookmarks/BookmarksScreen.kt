package org.alyamani.almahdi.ui.bookmarks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.alyamani.almahdi.R
import org.alyamani.almahdi.ui.common.CenteredMessage

@Composable
fun BookmarksScreen(
    onOpenThread: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookmarksViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.bookmarks.isEmpty() && state.recent.isEmpty()) {
        CenteredMessage(stringResource(R.string.library_empty), modifier)
        return
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        if (state.bookmarks.isNotEmpty()) {
            item { Header(stringResource(R.string.bookmarks)) }
            items(state.bookmarks, key = { "saved-${it.url}" }) { item ->
                Row(item.title) { item.threadId?.let(onOpenThread) }
                HorizontalDivider()
            }
        }
        if (state.recent.isNotEmpty()) {
            item { Header(stringResource(R.string.recently_read)) }
            items(state.recent, key = { "recent-${it.url}" }) { item ->
                Row(item.title) { item.threadId?.let(onOpenThread) }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun Header(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

@Composable
private fun Row(title: String, onClick: () -> Unit) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    )
}
