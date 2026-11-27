package org.alyamani.almahdi.ui.nav

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.alyamani.almahdi.R
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import org.alyamani.almahdi.ui.bookmarks.BookmarksScreen
import org.alyamani.almahdi.ui.common.WebViewScreen
import org.alyamani.almahdi.ui.reader.ReaderScreen
import org.alyamani.almahdi.ui.search.SearchScreen
import org.alyamani.almahdi.ui.settings.SettingsScreen
import org.alyamani.almahdi.ui.sections.SectionsScreen
import org.alyamani.almahdi.ui.threads.ThreadsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNav(navController: NavHostController = rememberNavController()) {
    val entry by navController.currentBackStackEntryAsState()
    val canGoBack = entry?.destination?.route != Routes.SECTIONS

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { navController.navigate(Routes.SEARCH) }) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.search),
                        )
                    }
                    IconButton(onClick = { navController.navigate(Routes.BOOKMARKS) }) {
                        Icon(
                            imageVector = Icons.Filled.Bookmarks,
                            contentDescription = stringResource(R.string.bookmarks),
                        )
                    }
                    IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
                navigationIcon = {
                    if (canGoBack) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SECTIONS,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.SECTIONS) {
                SectionsScreen(
                    onOpenSection = { navController.navigate(Routes.section(it)) },
                    onOpenWebView = { navController.navigate(Routes.web(it)) },
                )
            }
            composable(Routes.SECTION) {
                ThreadsScreen(
                    onOpenSection = { navController.navigate(Routes.section(it)) },
                    onOpenThread = { navController.navigate(Routes.thread(it)) },
                    onOpenWebView = { navController.navigate(Routes.web(it)) },
                )
            }
            composable(Routes.THREAD) {
                ReaderScreen(
                    onOpenWebView = { navController.navigate(Routes.web(it)) },
                )
            }
            composable(Routes.BOOKMARKS) {
                BookmarksScreen(
                    onOpenThread = { navController.navigate(Routes.thread(it)) },
                )
            }
            composable(Routes.SEARCH) { SearchScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
            composable(Routes.WEB) { backStackEntry ->
                val url = backStackEntry.arguments?.getString(Routes.ARG_URL).orEmpty()
                WebViewScreen(url = Uri.decode(url))
            }
        }
    }
}
