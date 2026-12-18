package com.sofamaniac.crabir.ui.feedInfo.subreddit

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sofamaniac.crabir.LocalTheme
import com.sofamaniac.crabir.R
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
fun MoreOptionButton(actions: SubredditActions) {
    var showDialog by remember { mutableStateOf(false) }
    OutlinedIconButton(onClick = { showDialog = true }) {
        Icon(
            Icons.Default.MoreVert,
            contentDescription = stringResource(R.string.subreddit_more_actions_button_desc)
        )
    }
    if (showDialog) {
        MoreOptionsDialog(actions, onDismiss = { showDialog = false })
    }
}

@Composable
fun MoreOptionsDialog(
    actions: SubredditActions,
    createPost: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    var showAddDialog by remember { mutableStateOf(false) }
    ThemedDialog(onDismissRequest = onDismiss) {
        ListItem(
            onClick = {
                createPost()
                onDismiss()
            },
            leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) }) {
            Text(stringResource(R.string.create_post))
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
