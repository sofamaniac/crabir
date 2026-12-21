package com.sofamaniac.crabir.settings

import android.annotation.SuppressLint
import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewComfy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.sofamaniac.crabir.BuildConfig
import com.sofamaniac.crabir.R
import com.sofamaniac.crabir.data.local.dao.VisitedPostsDao
import com.sofamaniac.crabir.data.remote.interceptors.CountInterceptor
import com.sofamaniac.crabir.navigation.LocalNavController
import com.sofamaniac.crabir.navigation.routes.SettingsRoute
import com.sofamaniac.crabir.ui.components.BackButton
import com.sofamaniac.crabir.ui.components.ListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.annotation.KoinViewModel

data class SettingsPageItem(
    @param:StringRes val title: Int,
    val route: SettingsRoute,
    val icon: ImageVector,
)

fun constructSettingsItems(): List<SettingsPageItem> {
    return buildList {
        add(
            SettingsPageItem(
                R.string.general_settings_title,
                SettingsRoute.General.Main,
                Icons.Default.Settings
            )
        )
        add(
            SettingsPageItem(
                R.string.theme_settings_title,
                SettingsRoute.Theme.Main,
                Icons.Default.Palette
            )
        )
        add(
            SettingsPageItem(
                R.string.filter_settings_name,
                SettingsRoute.Filters,
                Icons.Default.FilterList
            )
        )
        add(
            SettingsPageItem(
                R.string.data_settings_name,
                SettingsRoute.Data,
                Icons.Default.DataUsage
            )
        )
        add(
            SettingsPageItem(
                R.string.history_settings_tile,
                SettingsRoute.History,
                Icons.Default.History
            )
        )
        add(
            SettingsPageItem(
                R.string.api_settings_tile,
                SettingsRoute.Api,
                Icons.Default.Api
            )
        )
        if (BuildConfig.DEBUG) {
            add(
                SettingsPageItem(
                    R.string.debug_options_tile,
                    SettingsRoute.DebugOptions,
                    Icons.Default.BugReport
                )
            )
        }
        add(
            SettingsPageItem(
                R.string.licenses,
                SettingsRoute.Licenses,
                Icons.Outlined.Info
            )
        )

    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun SettingsPageAdaptive() {
    val settingsItems = constructSettingsItems()
    val navigator = LocalNavController.current
    val selected =
        remember(navigator?.state) {
            Log.d("SettingsPageAdaptive", "updating selected")
            navigator?.currentStack?.findLast { it is SettingsRoute.General }
        }


    Surface(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.settings_title)) },
                    navigationIcon = {
                        BackButton { navigator?.goBack() }
                    }
                )
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier.padding(padding),
            ) {
                items(settingsItems.size) { index ->
                    val item = settingsItems[index]
                    ListItem(
                        selected = selected == item.route,
                        leadingContent = { Icon(item.icon, contentDescription = null) },
                        content = { Text(stringResource(item.title)) },
                        onClick = {
                            navigator?.navigate(item.route)
                        }
                    )
                }
            }
        }

    }
}


@Composable
fun GeneralSettingsPage(
    selected: SettingsRoute.General,
    navigateTo: (SettingsRoute) -> Unit,
    navigateBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    BackButton { navigateBack() }
                }
            )
        },
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                ListItem(
                    selected = selected == SettingsRoute.General.Feeds,
                    leadingContent = {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = null
                        )
                    },
                    content = { Text(stringResource(R.string.feeds_settings_tile_label)) },
                    onClick = {
                        navigateTo(SettingsRoute.General.Feeds)
                    }
                )
            }
            item {
                ListItem(
                    selected = selected == SettingsRoute.General.Posts,
                    leadingContent = {
                        Icon(
                            Icons.AutoMirrored.Filled.Article,
                            contentDescription = null
                        )
                    },
                    content = { Text(stringResource(R.string.posts_settings_name)) },
                    onClick = {
                        navigateTo(SettingsRoute.General.Posts)
                    }
                )
            }
            item {
                ListItem(
                    selected = selected == SettingsRoute.General.Comments,
                    leadingContent = {
                        Icon(
                            Icons.AutoMirrored.Filled.Comment,
                            contentDescription = null
                        )
                    },
                    content = { Text(stringResource(R.string.comments_settings_title)) },
                    onClick = {
                        navigateTo(SettingsRoute.General.Comments)
                    }
                )
            }
            item {
                ListItem(
                    selected = selected == SettingsRoute.General.Views,
                    leadingContent = { Icon(Icons.Default.ViewComfy, contentDescription = null) },
                    content = { Text(stringResource(R.string.views_settings_title)) },
                    onClick = {
                        navigateTo(SettingsRoute.General.Views)
                    }
                )
            }
            item {
                ListItem(
                    selected = selected == SettingsRoute.General.LateralMenu,
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.side_navigation),
                            contentDescription = null
                        )
                    },
                    content = { Text(stringResource(R.string.lateral_menu)) },
                    onClick = {
                        navigateTo(SettingsRoute.General.LateralMenu)
                    }
                )
            }
        }
    }
}


@SuppressLint("HardcodedComposeText")
@Composable
internal fun DebugOptionsView(viewModel: DebugOptionViewModel = koinViewModel()) {
    Scaffold { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                ListItem(
                    content = { Text("Number of request this session") },
                    supportingContent = { Text(CountInterceptor.count.toString()) }
                )
            }
            item {
                ListItem(
                    content = { Text("Clear history") },
                    onClick = {
                        viewModel.clearHistory()
                    })
            }
        }
    }
}

@KoinViewModel
internal class DebugOptionViewModel(
    private val visitedPostsDao: VisitedPostsDao,
) : ViewModel() {
    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            visitedPostsDao.clearAll()
        }
    }
}

@Composable
fun LicensePage(navigateBack: () -> Unit) {
    val libraries by produceLibraries(R.raw.aboutlibraries)
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.licenses)) }, navigationIcon = {
                BackButton { navigateBack() }
            })
        }
    ) { padding ->
        LibrariesContainer(
            libraries, modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        )
    }
}
