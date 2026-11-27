package org.alyamani.almahdi.ui.threads

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.alyamani.almahdi.R
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.parser.ThreadSummary
import org.alyamani.almahdi.ui.common.CenteredMessage
import org.alyamani.almahdi.ui.common.LoadingPane

@Composable
fun ThreadsScreen(
    onOpenSection: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenWebView: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ThreadsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.webViewUrl) {
        state.webViewUrl?.let {
            onOpenWebView(it)
            viewModel.webViewHandled()
        }
    }

    when {
        state.loading -> LoadingPane(modifier)
        state.offline -> CenteredMessage(stringResource(R.string.offline_no_copy), modifier)
        state.subforums.isEmpty() && state.threads.isEmpty() ->
            CenteredMessage(stringResource(R.string.section_empty), modifier)
        else -> LazyColumn(modifier = modifier.fillMaxSize()) {
            if (state.fromCache) {
                item {
                    Text(
                        text = stringResource(R.string.showing_saved_copy),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                    )
                }
            }
            if (state.subforums.isNotEmpty()) {
                item {
                    SectionHeader(stringResource(R.string.subsections))
                }
                items(state.subforums, key = { "forum-${it.id}" }) { node ->
                    Text(
                        text = node.title,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSection(SiteUrls.forum(node.id)) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                    HorizontalDivider()
                }
                item { SectionHeader(stringResource(R.string.threads)) }
            }
            items(state.threads, key = { "thread-${it.id}" }) { thread ->
                ThreadRow(thread = thread, onClick = { onOpenThread(SiteUrls.thread(thread.id)) })
                HorizontalDivider()
            }
            if (state.hasMore) {
                item {
                    if (state.loadingMore) {
                        LoadingRow()
                    } else {
                        TextButton(
                            onClick = viewModel::loadMore,
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                        ) { Text(stringResource(R.string.load_more)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

@Composable
private fun LoadingRow() {
    Text(
        text = stringResource(R.string.loading),
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    )
}

@Composable
private fun ThreadRow(thread: ThreadSummary, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row {
            if (thread.sticky) Text("📌 ", style = MaterialTheme.typography.bodyMedium)
            if (thread.locked) Text("🔒 ", style = MaterialTheme.typography.bodyMedium)
            Text(text = thread.title, style = MaterialTheme.typography.titleMedium)
        }
        val meta = listOfNotNull(
            thread.author,
            thread.postTime,
            thread.replies?.let { stringResource(R.string.replies_count, it) },
        ).joinToString(" · ")
        if (meta.isNotEmpty()) {
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }
}
