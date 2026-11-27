package org.alyamani.almahdi.ui.common

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
            if (view.url != url) view.loadUrl(url)
        },
    )
}
