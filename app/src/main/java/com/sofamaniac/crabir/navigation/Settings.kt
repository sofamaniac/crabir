package com.sofamaniac.crabir.navigation

import androidx.navigation3.scene.DialogSceneStrategy
import com.sofamaniac.crabir.navigation.routes.DefaultFeedSetterRoute
import com.sofamaniac.crabir.navigation.routes.SettingsPage
import com.sofamaniac.crabir.navigation.routes.SortManagerRoute
import com.sofamaniac.crabir.navigation.routes.ViewManagerRoute
import com.sofamaniac.crabir.settings.SettingsPageAdaptive
import com.sofamaniac.crabir.settings.feedSettings.DefaultFeedSetterPage
import com.sofamaniac.crabir.settings.feedSettings.SortManagerPage
import com.sofamaniac.crabir.settings.views.ViewManagerPage
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
val settingsNavigationModule = module {
    navigation<SettingsPage> { route ->
        SettingsPageAdaptive(route.route)
    }
    navigation<ViewManagerRoute>(metadata = DialogSceneStrategy.dialog()) {
        val navigator = LocalNavController.current
        ViewManagerPage { navigator?.goBack() }
    }
    navigation<SortManagerRoute>(metadata = DialogSceneStrategy.dialog()) {
        val navigator = LocalNavController.current
        SortManagerPage { navigator?.goBack() }
    }
    navigation<DefaultFeedSetterRoute>(metadata = DialogSceneStrategy.dialog()) {
        val navigator = LocalNavController.current
        DefaultFeedSetterPage { navigator?.goBack() }
    }
}
