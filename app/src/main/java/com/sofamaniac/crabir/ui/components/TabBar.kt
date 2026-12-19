package com.sofamaniac.crabir.ui.components

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sofamaniac.crabir.LocalRedditAccount
import com.sofamaniac.crabir.LocalTheme
import com.sofamaniac.crabir.R
import com.sofamaniac.crabir.navigation.LocalNavController
import com.sofamaniac.crabir.navigation.routes.DefaultFeedRoute
import com.sofamaniac.crabir.navigation.routes.InboxRoute
import com.sofamaniac.crabir.navigation.routes.ProfileRoute
import com.sofamaniac.crabir.navigation.routes.Route
import com.sofamaniac.crabir.navigation.routes.SearchRoute
import com.sofamaniac.crabir.navigation.routes.SubscriptionsRoute

@Composable
fun TabBar(
    selected: Int,
    modifier: Modifier = Modifier,
    onTabReselect: (() -> Unit)? = null,
) {
    val user = LocalRedditAccount.current
    val navController = LocalNavController.current
    val theme = LocalTheme.current
    var showAccountSelector by remember { mutableStateOf(false) }
    fun onClick(selected: Int, index: Int, destination: Route) {
        if (onTabReselect != null && selected == index) {
            onTabReselect()
        } else {
            navController?.navigate(destination)
            //            navController?.navigate(destination) {
            //                popUpTo(navController.graph.startDestinationId) {
            //                    saveState = index == 0
            //                }
            //                launchSingleTop = true
            //            }
        }
    }
    PrimaryTabRow(
        containerColor = theme.toolbarBackground,
        selectedTabIndex = selected,
        modifier = modifier.navigationBarsPadding(),
        indicator = {}
    ) {
        Tab(
            selected = selected == 0,
            unselectedContentColor = Color.Gray,
            onClick = { onClick(selected, 0, DefaultFeedRoute) },
            icon = {
                Icon(
                    Icons.Filled.Home,
                    contentDescription = stringResource(R.string.Home)
                )
            }
        )
        Tab(
            selected = selected == 1,
            unselectedContentColor = Color.Gray,
            onClick = { onClick(selected, 1, SearchRoute()) },
            icon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = stringResource(R.string.Search)
                )
            }
        )
        Tab(
            selected = selected == 2,
            unselectedContentColor = Color.Gray,
            onClick = { onClick(selected, 2, SubscriptionsRoute) },
            icon = {
                Icon(
                    Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.Subscriptions)
                )
            }
        )
        Tab(
            selected = selected == 3,
            unselectedContentColor = Color.Gray,
            onClick = { onClick(selected, 3, InboxRoute) },
            icon = {
                BadgedBox(badge = {
                    if ((user.info?.inboxCount ?: 0) > 0) {
                        Badge(containerColor = theme.highlight, contentColor = theme.contentColor) {
                            Text("${user.info?.inboxCount}")
                        }
                    }
                }) {
                    Icon(
                        Icons.Filled.Mail,
                        contentDescription = stringResource(R.string.Inbox)
                    )
                }
            }
        )
        Tab(
            selected = selected == 4,
            unselectedContentColor = Color.Gray,
            onClick = {
                if (!user.isAnonymous() && !user.isUninitialized()) {
                    onClick(selected, 4, ProfileRoute(user.info?.username ?: "Anonymous"))
                } else {
                    showAccountSelector = true
                }
            },
            icon = {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = stringResource(R.string.Profile)
                )
            }
        )
    }
    if (showAccountSelector) {
        AccountSelectorDialog(onDismiss = { showAccountSelector = false })
    }
}

