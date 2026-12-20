package com.sofamaniac.crabir.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.sofamaniac.crabir.navigation.navigator.Navigator
import com.sofamaniac.crabir.navigation.routes.PostRoute
import com.sofamaniac.crabir.navigation.routes.Route
import com.sofamaniac.crabir.ui.thread.ThreadView
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation


fun EntryProviderScope<Route>.postGraph(navigator: Navigator) {
    entry<PostRoute>(
        //        enterTransition = {
        //            slideIntoContainer(
        //                animationSpec = tween(300, easing = EaseIn),
        //                towards = AnimatedContentTransitionScope.SlideDirection.Start
        //            )
        //        },
        //        exitTransition = {
        //            slideOutOfContainer(
        //                animationSpec = tween(300, easing = EaseOut),
        //                towards = AnimatedContentTransitionScope.SlideDirection.End
        //            )
        //        }
    ) { route ->
        ThreadView(
            permalink = route.postPermalink,
            comment = route.comment,
            context = route.context,
            dismiss = { navigator.goBack() }
        )
    }
}

@OptIn(KoinExperimentalAPI::class, ExperimentalMaterial3AdaptiveApi::class)
val postNavigationModule = module {
    navigation<PostRoute>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
        val navigator = LocalNavController.current
        ThreadView(
            permalink = route.postPermalink,
            comment = route.comment,
            context = route.context,
            dismiss = { navigator?.goBack() }
        )
    }
    single<List<UriDeepLinkMatcher<PostRoute>>>(named<PostRoute>()) {
        PostRoute.matchers
    }
}
