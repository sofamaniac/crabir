package com.sofamaniac.crabir.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.sofamaniac.crabir.LocalFeedSettings
import com.sofamaniac.crabir.WikiPage
import com.sofamaniac.crabir.navigation.routes.DefaultFeedRoute
import com.sofamaniac.crabir.navigation.routes.MultiInfoRoute
import com.sofamaniac.crabir.navigation.routes.MultiRoute
import com.sofamaniac.crabir.navigation.routes.ProfileRoute
import com.sofamaniac.crabir.navigation.routes.SubredditInfoRoute
import com.sofamaniac.crabir.navigation.routes.SubredditRoute
import com.sofamaniac.crabir.navigation.routes.WikiPageRoute
import com.sofamaniac.crabir.ui.feedInfo.multi.MultiInfo
import com.sofamaniac.crabir.ui.feedInfo.subreddit.SubredditInfoViewScaffold
import com.sofamaniac.crabir.ui.postFeed.DefaultFeedView
import com.sofamaniac.crabir.ui.postFeed.multi.MultiView
import com.sofamaniac.crabir.ui.postFeed.subreddit.SubredditViewer
import com.sofamaniac.crabir.ui.user.ProfileTabs
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
val subredditNavigationModule = module {
    navigation<SubredditRoute>
    { route ->
        val subreddit = route.subreddit
        if (subreddit.contains("u/")) {
            val navigator = LocalNavController.current
            LaunchedEffect(subreddit) {
                navigator?.goBack()
                navigator?.navigate(ProfileRoute(subreddit.split("/").last(), ProfileTabs.Posts))
            }
        } else {
            SubredditViewer(
                subreddit
            )
        }
    }
    single<List<UriDeepLinkMatcher<SubredditRoute>>>(named<SubredditRoute>()) {
        SubredditRoute.matchers
    }
    navigation<MultiRoute> { multi ->
        MultiView(
            multi.name
        )
    }
    navigation<SubredditInfoRoute> { route ->
        SubredditInfoViewScaffold(route.subreddit)
    }

    navigation<MultiInfoRoute> { route ->
        MultiInfo(route.name)
    }
    navigation<DefaultFeedRoute> {
        val defaultFeed = LocalFeedSettings.current.defaultFeed
        DefaultFeedView(defaultFeed)
    }
    navigation<WikiPageRoute> { route ->
        WikiPage(route.subreddit, route.page)
    }
    single<List<UriDeepLinkMatcher<WikiPageRoute>>>(named<WikiPageRoute>()) {
        WikiPageRoute.matchers
    }
}

