package com.sofamaniac.crabir.ui.feedInfo.subreddit

import android.icu.text.CompactDecimalFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sofamaniac.crabir.LocalTheme
import com.sofamaniac.crabir.R
import com.sofamaniac.crabir.data.remote.utils.fromHtml
import com.sofamaniac.crabir.domain.model.RichtextDocument
import com.sofamaniac.crabir.domain.model.SubredditData
import com.sofamaniac.crabir.navigation.LocalNavController
import com.sofamaniac.crabir.navigation.routes.PostCreatorRoute
import com.sofamaniac.crabir.navigation.routes.SearchRoute
import com.sofamaniac.crabir.ui.components.BackButton
import com.sofamaniac.crabir.ui.components.SubredditIcon
import com.sofamaniac.crabir.ui.postFeed.components.BottomSheet
import com.sofamaniac.crabir.ui.postFeed.subreddit.SubredditActions
import com.sofamaniac.crabir.ui.richtext.Richtext
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubredditInfoViewScaffold(
    subreddit: String,
    viewModel: SubredditInfoViewModel = koinViewModel { parametersOf(subreddit) },
) {
    val infoOpt by viewModel.info.collectAsState()
    val theme = LocalTheme.current
    val showBottomSheet by viewModel.showBottomSheet.collectAsState()
    val navController = LocalNavController.current
    val bottomSheetState = rememberBottomSheetState(SheetValue.Hidden)

    LaunchedEffect(showBottomSheet) {
        if (showBottomSheet) {
            bottomSheetState.show()
        } else {
            bottomSheetState.hide()
        }
    }

    Scaffold(
        containerColor = theme.cardBackground,
        topBar = { TopBar(infoOpt?.displayName) }
    ) { padding ->
        if (infoOpt == null) return@Scaffold

        val info = infoOpt!!
        SubredditInfoView(info, modifier = Modifier.padding(padding), subscribe = { subscribed ->
            if (subscribed) {
                viewModel.unsubscribe()
            } else {
                viewModel.unsubscribe()
            }
        }, favorite = { isFav ->
            viewModel.favorite(!isFav)
        }, viewModel)
        if (showBottomSheet) {
            val scope = rememberCoroutineScope()
            BottomSheet(
                sheetState = bottomSheetState,
                cancel = {
                    scope.launch {
                        bottomSheetState.hide()
                    }.invokeOnCompletion {
                        viewModel.hideSheet()
                    }
                },
                onDismiss = {
                    scope.launch {
                        bottomSheetState.hide()
                    }.invokeOnCompletion {
                        viewModel.hideSheet()
                    }
                },
                createPost = { kind ->
                    navController?.navigate(
                        PostCreatorRoute(
                            kind,
                            info.displayNamePrefixed
                        )
                    )
                })
        }
    }
}

@Composable
internal fun TopBar(subreddit: String?) {
    val navController = LocalNavController.current
    TopAppBar(
        navigationIcon = {
            BackButton {
                navController?.popBackStack()
            }
        },
        title = { Text(stringResource(R.string.subreddit_info_view_title)) },
        actions = {
            IconButton(onClick = {
                if (subreddit != null) {
                    navController?.navigate(SearchRoute(subreddit))
                }
            }) {
                Icon(Icons.Default.Search, contentDescription = null)
            }
        }
    )
}


@Composable
fun SubredditInfoView(
    info: SubredditData,
    modifier: Modifier = Modifier,
    subscribe: (isSub: Boolean) -> Unit,
    favorite: (isFavorite: Boolean) -> Unit,
    actions: SubredditActions,
) {
    LazyColumn(modifier = modifier.background(LocalTheme.current.cardBackground)) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SubredditIcon(info.displayName, info.icon, modifier = Modifier.size(48.dp))
                Column {
                    Text(info.displayNamePrefixed, style = MaterialTheme.typography.titleMedium)
                    val num = remember {
                        CompactDecimalFormat.getInstance(
                            Locale.getDefault(),
                            CompactDecimalFormat.CompactStyle.SHORT
                        ).format(info.subscribers)
                    }
                    val members = LocalResources.current.getQuantityString(
                        R.plurals.subreddit_subscribers_count,
                        info.subscribers,
                        num
                    )
                    Text(members, style = MaterialTheme.typography.labelSmall)
                    TextButton(onClick = {}) {
                        Text(stringResource(R.string.edit_flair_button_title))
                    }
                }
            }
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubscribeButton(info.userIsSubscriber) {
                    subscribe(info.userIsSubscriber)
                }
                FavoriteButton(info.userHasFavorited) {
                    favorite(info.userHasFavorited)
                }
                MoreOptionButton(info, actions)
            }
        }
        item {
            Richtext(
                document = RichtextDocument.fromHtml(info.descriptionHtml),
                mediaMetadata = emptyMap(),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
            )
        }
    }
}
