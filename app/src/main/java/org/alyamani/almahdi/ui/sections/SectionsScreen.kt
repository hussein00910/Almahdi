package org.alyamani.almahdi.ui.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.alyamani.almahdi.R
import org.alyamani.almahdi.parser.ForumNode
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.ui.common.CenteredMessage
import org.alyamani.almahdi.ui.common.LoadingPane

@Composable
fun SectionsScreen(
    onOpenSection: (String) -> Unit,
    onOpenWebView: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SectionsViewModel = hiltViewModel(),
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
        state.error == SectionsError.OFFLINE ->
            CenteredMessage(stringResource(R.string.offline_no_copy), modifier)
        state.nodes.isEmpty() ->
            CenteredMessage(stringResource(R.string.no_sections), modifier)
        else -> LazyColumn(modifier = modifier.fillMaxSize()) {
            items(state.nodes, key = { it.id }) { node ->
                SectionRow(node = node, onClick = { onOpenSection(SiteUrls.forum(node.id)) })
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun SectionRow(node: ForumNode, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(text = node.title, style = MaterialTheme.typography.titleMedium)
        val threads = node.threadCount
        val posts = node.postCount
        if (threads != null || posts != null) {
            Text(
                text = stringResource(R.string.section_counts, threads ?: 0, posts ?: 0),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }
}
