package com.sofamaniac.crabir.navigation

import androidx.core.net.toUri
import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.sofamaniac.crabir.LocalRedditAccount
import com.sofamaniac.crabir.navigation.routes.ProfileRoute
import com.sofamaniac.crabir.navigation.routes.Route
import com.sofamaniac.crabir.navigation.routes.SavedRoute
import com.sofamaniac.crabir.navigation.routes.SavedRoute.serializer
import com.sofamaniac.crabir.ui.user.ProfileTabs
import com.sofamaniac.crabir.ui.user.ProfileView
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
val profileNavigationModule = module {
    navigation<SavedRoute> {
        val currentAccount = LocalRedditAccount.current
        if (currentAccount.isAnonymous()) {
            return@navigation
        }
        ProfileView(
            currentAccount.info?.username,
            initialTab = ProfileTabs.Saved,
        )
    }
    navigation<ProfileRoute> { params ->
        ProfileView(
            params.username,
            initialTab = params.tab
        )
    }
    single<List<DeepLinkMatcher<Route, *>>>(named<ProfileRoute>()) {
        ProfileRoute.matchers
    }
    single<List<DeepLinkMatcher<Route, *>>>(named<SavedRoute>()) {
        listOf(UriDeepLinkMatcher(SavedRoute.URL.toUri(), serializer()))
    }
}
