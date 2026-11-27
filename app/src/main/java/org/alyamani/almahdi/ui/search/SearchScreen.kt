package org.alyamani.almahdi.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.alyamani.almahdi.R
import org.alyamani.almahdi.parser.SiteUrls
import org.alyamani.almahdi.ui.common.WebViewScreen

/**
 * The forum's own search.
 *
 * The site's search form ends with a human-verification question, which is a bot
 * check: the app does not answer it. Search therefore runs on the site's own page,
 * where the reader fills the form, and results open from there.
 */
@Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.search_runs_on_site),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
        WebViewScreen(
            url = SiteUrls.BASE + "/search.php?search_type=1",
            // weight, not fillMaxSize: the notice above takes height, and filling the
            // parent would push the form's verification field and submit button off
            // the bottom of the screen.
            modifier = Modifier.weight(1f),
        )
    }
}
