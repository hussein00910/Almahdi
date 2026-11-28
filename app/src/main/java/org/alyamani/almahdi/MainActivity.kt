package org.alyamani.almahdi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.alyamani.almahdi.parser.SiteLanguage
import org.alyamani.almahdi.ui.nav.AppNav
import org.alyamani.almahdi.ui.theme.AlmahdiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = hiltViewModel()
            val language by appViewModel.language.collectAsStateWithLifecycle()
            AlmahdiTheme {
                // Layout direction follows the language being read, so the English
                // sections are not laid out right-to-left.
                val direction = when (language) {
                    SiteLanguage.AR -> LayoutDirection.Rtl
                    SiteLanguage.EN -> LayoutDirection.Ltr
                }
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        AppNav()
                    }
                }
            }
        }
    }
}

