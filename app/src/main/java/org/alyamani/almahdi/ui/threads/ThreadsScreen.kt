package org.alyamani.almahdi.ui.threads

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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
import org.alyamani.almahdi.parser.ThreadSummary
import org.alyamani.almahdi.ui.common.CenteredMessage
import org.alyamani.almahdi.ui.common.LoadingPane

@Composable
fun ThreadsScreen(
    onOpenSection: (Int) -> Unit,
    onOpenThread: (Int) -> Unit,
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
        // The full-screen message is only for having nothing to show; a failed
        // "load more" keeps the rows that are already there.
        state.offline && state.isEmpty -> CenteredMessage(
            text = stringResource(R.string.offline_no_copy),
            modifier = modifier,
            onRetry = viewModel::retry,
        )
        state.isEmpty -> CenteredMessage(stringResource(R.string.section_empty), modifier)
        else -> LazyColumn(modifier = modifier.fillMaxSize()) {
            if (state.fromCache) {
                item { Notice(stringResource(R.string.showing_saved_copy)) }
            }
            if (state.subforums.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.subsections)) }
                items(state.subforums, key = { "forum-${it.id}" }) { node ->
                    Text(
                        text = node.title,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSection(node.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                    HorizontalDivider()
                }
            }
            if (state.pinned.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.pinned_threads)) }
                threadRows(state.pinned, prefix = "pinned", onOpenThread = onOpenThread)
            }
            if (state.threads.isNotEmpty()) {
                if (state.subforums.isNotEmpty() || state.pinned.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.threads)) }
                }
                threadRows(state.threads, prefix = "thread", onOpenThread = onOpenThread)
            }
            if (state.loadMoreFailed) {
                item {
                    Notice(stringResource(R.string.load_more_failed))
                    TextButton(
                        onClick = viewModel::loadMore,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    ) { Text(stringResource(R.string.try_again)) }
                }
            } else if (state.hasMore) {
                item {
                    if (state.loadingMore) {
                        Notice(stringResource(R.string.loading))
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

/** Keys are prefixed per group: a pinned thread also appears nowhere else, but the
 *  prefix keeps the two lists independent if that ever changes. */
private fun LazyListScope.threadRows(
    threads: List<ThreadSummary>,
    prefix: String,
    onOpenThread: (Int) -> Unit,
) {
    items(threads, key = { "$prefix-${it.id}" }) { thread ->
        ThreadRow(thread = thread, onClick = { onOpenThread(thread.id) })
        HorizontalDivider()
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
private fun Notice(text: String) {
    Text(
        text = text,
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
