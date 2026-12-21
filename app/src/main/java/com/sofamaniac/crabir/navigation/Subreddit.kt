package com.sofamaniac.crabir.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.sofamaniac.crabir.LocalFeedSettings
import com.sofamaniac.crabir.WikiPage
import com.sofamaniac.crabir.navigation.routes.DefaultFeedRoute
import com.sofamaniac.crabir.navigation.routes.HistoryRoute
import com.sofamaniac.crabir.navigation.routes.HomeRoute
import com.sofamaniac.crabir.navigation.routes.MultiInfoRoute
import com.sofamaniac.crabir.navigation.routes.MultiRoute
import com.sofamaniac.crabir.navigation.routes.ProfileRoute
import com.sofamaniac.crabir.navigation.routes.SubredditInfoRoute
import com.sofamaniac.crabir.navigation.routes.SubredditRoute
import com.sofamaniac.crabir.navigation.routes.WikiPageRoute
import com.sofamaniac.crabir.ui.feedInfo.multi.MultiInfo
import com.sofamaniac.crabir.ui.feedInfo.subreddit.SubredditInfoViewScaffold
import com.sofamaniac.crabir.ui.postFeed.DefaultFeedView
import com.sofamaniac.crabir.ui.postFeed.SplitScreenPlaceHolder
import com.sofamaniac.crabir.ui.postFeed.history.HistoryViewer
import com.sofamaniac.crabir.ui.postFeed.home.HomeViewer
import com.sofamaniac.crabir.ui.postFeed.multi.MultiView
import com.sofamaniac.crabir.ui.postFeed.subreddit.SubredditViewer
import com.sofamaniac.crabir.ui.user.ProfileTabs
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class, ExperimentalMaterial3AdaptiveApi::class)
val subredditNavigationModule = module {
    navigation<SubredditRoute>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SplitScreenPlaceHolder() }))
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
    navigation<MultiRoute>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SplitScreenPlaceHolder() })) { multi ->
        MultiView(
            multi.name
        )
    }
    navigation<SubredditInfoRoute>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
        SubredditInfoViewScaffold(route.subreddit)
    }

    navigation<MultiInfoRoute> { route ->
        MultiInfo(route.name)
    }
    navigation<DefaultFeedRoute>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SplitScreenPlaceHolder() })) {
        val defaultFeed = LocalFeedSettings.current.defaultFeed
        DefaultFeedView(defaultFeed)
    }
    navigation<WikiPageRoute> { route ->
        WikiPage(route.subreddit, route.page)
    }
    single<List<UriDeepLinkMatcher<WikiPageRoute>>>(named<WikiPageRoute>()) {
        WikiPageRoute.matchers
    }
    navigation<HomeRoute>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SplitScreenPlaceHolder() })) {
        HomeViewer()
    }
    navigation<HistoryRoute>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SplitScreenPlaceHolder() })) {
        HistoryViewer()
    }
}

