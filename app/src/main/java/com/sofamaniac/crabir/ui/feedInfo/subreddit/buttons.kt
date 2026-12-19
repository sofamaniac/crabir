package com.sofamaniac.crabir.ui.feedInfo.subreddit

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sofamaniac.crabir.LocalTheme
import com.sofamaniac.crabir.R
import com.sofamaniac.crabir.domain.model.SubredditData
import com.sofamaniac.crabir.navigation.LocalNavController
import com.sofamaniac.crabir.navigation.routes.MessageEditorRoute
import com.sofamaniac.crabir.navigation.routes.WikiPageRoute
import com.sofamaniac.crabir.ui.components.ListItem
import com.sofamaniac.crabir.ui.components.ThemedDialog
import com.sofamaniac.crabir.ui.postFeed.subreddit.SubredditActions

@Composable
fun SubscribeButton(isSubscriber: Boolean, onClick: () -> Unit = {}) {
    OutlinedButton(onClick = onClick) {
        val icon = if (isSubscriber) Icons.Default.CheckCircle else null
        val text = stringResource(
            if (isSubscriber) R.string.subreddit_joined else R.string.subreddit_subscribe
        )
        if (icon != null) {
            Icon(icon, contentDescription = null)
        }
        Text(text)
    }
}

@Composable
fun FavoriteButton(hasFavorited: Boolean, onClick: () -> Unit = {}) {
    val theme = LocalTheme.current
    OutlinedButton(onClick = onClick) {
        val icon = if (hasFavorited) Icons.Filled.Star else Icons.Outlined.Star
        val tint = if (hasFavorited) theme.saved else Color.Gray
        val text = stringResource(
            if (hasFavorited) R.string.unfavorite else R.string.favorite
        )
        Icon(icon, contentDescription = null, tint = tint)
        Text(text)
    }
}

@Composable
fun MoreOptionButton(info: SubredditData, actions: SubredditActions) {
    var showDialog by remember { mutableStateOf(false) }
    IconButton(onClick = { showDialog = true }) {
        Icon(
            Icons.Default.MoreVert,
            contentDescription = stringResource(R.string.subreddit_more_actions_button_desc)
        )
    }
    if (showDialog) {
        MoreOptionsDialog(info, actions, onDismiss = { showDialog = false })
    }
}

@Composable
fun MoreOptionsDialog(
    info: SubredditData,
    actions: SubredditActions,
    onDismiss: () -> Unit = {},
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val navController = LocalNavController.current
    var showModsDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    val contactMods = {
        navController?.navigate(MessageEditorRoute(dest = info.displayNamePrefixed))
    }
    val shareLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            onDismiss()
        }
    ThemedDialog(onDismissRequest = onDismiss) {
        ListItem(
            onClick = {
                actions.createPost()
                onDismiss()
            },
            leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) }) {
            Text(stringResource(R.string.create_post))
        }
        // TODO
        ListItem(
            enabled = false,
            onClick = {},
            leadingContent = {
                Icon(
                    Icons.AutoMirrored.Filled.Label,
                    contentDescription = null
                )
            }
        ) {
            Text(stringResource(R.string.change_flair))
        }
        ListItem(
            onClick = {
                actions.fetchModerators()
                showModsDialog = true
            },
            leadingContent = {
                Icon(
                    Icons.Default.Shield,
                    contentDescription = null
                )
            }
        ) {
            Text(stringResource(R.string.view_mods))
        }
        ListItem(
            onClick = {
                contactMods()
                onDismiss()
            },
            leadingContent = {
                Icon(
                    Icons.Default.Mail,
                    contentDescription = null
                )
            }
        ) {
            Text(stringResource(R.string.contact_mods))
        }
        ListItem(
            onClick = { navController?.navigate(WikiPageRoute(info.url, "index")) },
            leadingContent = {
                Icon(
                    Icons.Default.Public,
                    contentDescription = null
                )
            }
        ) {
            Text(stringResource(R.string.view_wiki))
        }
        // TODO
        ListItem(
            enabled = false,
            onClick = {},
            leadingContent = {
                Icon(
                    Icons.AutoMirrored.Filled.Rule,
                    contentDescription = null
                )
            }
        ) {
            Text(stringResource(R.string.view_rules))
        }
        ListItem(
            onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    putExtra(Intent.EXTRA_TEXT, "https://reddit.com${info.url}")
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(intent, null)
                shareLauncher.launch(shareIntent)
            },
            leadingContent = {
                Icon(
                    Icons.Default.Share,
                    contentDescription = null
                )
            }
        ) {
            Text(stringResource(R.string.share_community))
        }
        ListItem(
            onClick = {
                showAddDialog = true
            },
            leadingContent = {
                Icon(
                    Icons.AutoMirrored.Filled.PlaylistAdd,
                    contentDescription = null
                )
            }) {
            Text(stringResource(R.string.add_to_custom_feed))
        }
    }
    if (showAddDialog) {
        AddMultiDialog(actions, onDismiss = { showAddDialog = false })
    }
    if (showModsDialog) {
        ModeratorsDialog(
            actions,
            onDismiss = { showModsDialog = false },
            contactMods = { contactMods() }
        )
    }
    if (showShareDialog) {
        ShareDialog(onDismiss = { showShareDialog = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareDialog(onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {

    }
}

@Composable
fun ModeratorsDialog(actions: SubredditActions, onDismiss: () -> Unit, contactMods: () -> Unit) {
    val moderators by actions.moderators.collectAsState()
    ThemedDialog(
        title = {
            Text(
                stringResource(R.string.moderators_listing_title),
                style = MaterialTheme.typography.titleMedium
            )
        },
        cancel = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        confirm = {
            TextButton(onClick = {
                onDismiss()
                contactMods()
            }) {
                Text(stringResource(R.string.moderators_listing_contact))
            }
        },
        onDismissRequest = onDismiss
    ) {
        if (moderators == null) {
            CircularProgressIndicator()
        } else {
            val mods = moderators!!.data.children
            LazyColumn(modifier = Modifier.fillMaxHeight(0.6f)) {
                items(count = mods.size) { index ->
                    ListItem {
                        Text(mods[index].username)
                    }
                }
            }
        }
    }
}

@Composable
fun AddMultiDialog(actions: SubredditActions, onDismiss: () -> Unit) {
    val multis by actions.multis.collectAsState()
    ThemedDialog(onDismissRequest = onDismiss) {
        multis.forEach {
            ListItem(
                onClick = {
                    actions.addToMulti(it.data.permalink)
                    onDismiss()
                }
            ) {
                Text(it.data.displayName)
            }
        }
    }
}
