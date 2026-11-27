package org.alyamani.almahdi.ui.common

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private const val SITE_HOST = "nasser-alyamani.org"

/**
 * The fallback renderer: when the parsers do not understand a page, it is shown
 * here, where it still works.
 *
 * Navigation is confined to the forum's own host, so a link in third-party post
 * content cannot walk this WebView somewhere else. JavaScript is on because the
 * forum's own navigation needs it, while DOM storage and file access stay off.
 */
@Composable
fun WebViewScreen(url: String, modifier: Modifier = Modifier) {
    // Track what we asked for, not what the WebView reports: vBulletin redirects to a
    // URL carrying a session id, so view.url never equals the requested url and a
    // comparison against it would reload on every recomposition — wiping scroll
    // position and anything typed into the page's form.
    val requested = remember { mutableStateOf<String?>(null) }
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest,
                    ): Boolean {
                        val host = request.url.host.orEmpty()
                        val onSite = host == SITE_HOST || host.endsWith(".$SITE_HOST")
                        // Returning true means "handled" — which, since we do
                        // nothing, blocks the navigation.
                        return !onSite
                    }
                }
            }
        },
        update = { view ->
            if (requested.value != url) {
                requested.value = url
                view.loadUrl(url)
            }
        },
    )
}
