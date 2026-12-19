package com.sofamaniac.crabir.navigation

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import com.sofamaniac.crabir.navigation.routes.HistoryRoute
import com.sofamaniac.crabir.navigation.routes.HomeRoute
import com.sofamaniac.crabir.navigation.routes.InboxRoute
import com.sofamaniac.crabir.navigation.routes.Route
import com.sofamaniac.crabir.navigation.routes.SearchRoute
import com.sofamaniac.crabir.navigation.routes.SubscriptionsRoute
import com.sofamaniac.crabir.ui.inbox.InboxView
import com.sofamaniac.crabir.ui.postFeed.history.HistoryViewer
import com.sofamaniac.crabir.ui.postFeed.home.HomeViewer
import com.sofamaniac.crabir.ui.search.SearchTab
import com.sofamaniac.crabir.ui.subredditList.SubredditListViewer
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation


data class Matchers(val matchers: List<DeepLinkMatcher<Route, *>>)

@OptIn(KoinExperimentalAPI::class)
val navigationModule = module {
    navigation<HomeRoute> {
        HomeViewer()
    }
    navigation<SubscriptionsRoute> {
        SubredditListViewer()
    }
    navigation<SearchRoute> { route ->
        SearchTab(route)
    }
    single<List<DeepLinkMatcher<SearchRoute, *>>>(named<SearchRoute>()) {
        SearchRoute.matcher
    }
    navigation<InboxRoute> {
        InboxView()
    }
    navigation<HistoryRoute> {
        HistoryViewer()
    }
    includes(
        profileNavigationModule,
        postNavigationModule,
        subredditNavigationModule,
        imagesNavigationModule,
        settingsNavigationModule,
        editorNavigationModule,
    )
    single<Matchers> {
        Matchers(getAll<List<DeepLinkMatcher<Route, *>>>().flatten())
    }
}
