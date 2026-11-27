package org.alyamani.almahdi.ui.reader

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.alyamani.almahdi.R
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.ui.common.CenteredMessage
import org.alyamani.almahdi.ui.common.LoadingPane

@Composable
fun ReaderScreen(
    onOpenWebView: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReaderViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val dark = isSystemInDarkTheme()

    LaunchedEffect(state.webViewUrl) {
        state.webViewUrl?.let {
            onOpenWebView(it)
            viewModel.webViewHandled()
        }
    }

    when {
        state.loading && state.posts.isEmpty() -> LoadingPane(modifier)
        state.notice == ReaderNotice.Offline && state.posts.isEmpty() ->
            CenteredMessage(
                text = stringResource(R.string.offline_no_copy),
                modifier = modifier,
                onRetry = viewModel::retry,
            )
        state.posts.isEmpty() -> CenteredMessage(stringResource(R.string.thread_empty), modifier)
        else -> Column(modifier = modifier.fillMaxSize()) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                IconButton(onClick = viewModel::toggleBookmark) {
                    Icon(
                        imageVector = if (state.bookmarked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(
                            if (state.bookmarked) R.string.remove_bookmark else R.string.add_bookmark,
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                if (state.notice == ReaderNotice.FromCache) {
                    Text(
                        text = stringResource(R.string.showing_saved_copy),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
            PostsView(
                html = remember(state.posts, dark) { PostDocument.build(state.posts, dark) },
                modifier = Modifier.weight(1f),
            )
            if (state.hasPrevious || state.hasMore) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.hasMore) {
                        Button(
                            onClick = viewModel::loadNext,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(stringResource(R.string.next_page)) }
                    }
                    if (state.hasPrevious) {
                        OutlinedButton(
                            onClick = viewModel::loadPrevious,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(stringResource(R.string.previous_page)) }
                    }
                }
            }
        }
    }
}

/**
 * Renders the already-sanitized post document. JavaScript stays off: the HTML has
 * been through the sanitizer, so there is nothing here that needs to run, and any
 * link taps are handed back to the app.
 */
@Composable
private fun PostsView(html: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                setBackgroundColor(0)
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest,
                    ): Boolean = true  // post content links are not followed in place
                }
            }
        },
        update = { view ->
            view.loadDataWithBaseURL(SiteUrls.BASE, html, "text/html", "utf-8", null)
        },
    )
}
