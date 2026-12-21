package com.sofamaniac.crabir.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.navigation3.scene.DialogSceneStrategy
import com.sofamaniac.crabir.navigation.routes.DefaultFeedSetterRoute
import com.sofamaniac.crabir.navigation.routes.SettingsRoute
import com.sofamaniac.crabir.navigation.routes.SortManagerRoute
import com.sofamaniac.crabir.navigation.routes.ViewManagerRoute
import com.sofamaniac.crabir.settings.DebugOptionsView
import com.sofamaniac.crabir.settings.GeneralSettingsPage
import com.sofamaniac.crabir.settings.LicensePage
import com.sofamaniac.crabir.settings.SettingsPageAdaptive
import com.sofamaniac.crabir.settings.api.ApiSettingsPage
import com.sofamaniac.crabir.settings.comments.CommentsSettingsPage
import com.sofamaniac.crabir.settings.data.DataSettingsPage
import com.sofamaniac.crabir.settings.feedSettings.DefaultFeedSetterPage
import com.sofamaniac.crabir.settings.feedSettings.FeedSettingsPage
import com.sofamaniac.crabir.settings.feedSettings.SortManagerPage
import com.sofamaniac.crabir.settings.filters.FiltersSettingsPage
import com.sofamaniac.crabir.settings.history.HistorySettingsPage
import com.sofamaniac.crabir.settings.lateralMenu.LateralMenuSettingsPage
import com.sofamaniac.crabir.settings.post.PostSettingsPage
import com.sofamaniac.crabir.settings.theme.ThemeEditor
import com.sofamaniac.crabir.settings.theme.ThemeSettingsPage
import com.sofamaniac.crabir.settings.views.ViewManagerPage
import com.sofamaniac.crabir.settings.views.ViewsSettingsPage
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class, ExperimentalMaterial3AdaptiveApi::class)
val settingsNavigationModule = module {
    navigation<SettingsRoute.Main>(metadata = ListDetailSceneStrategy.listPane()) { route ->
        SettingsPageAdaptive()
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

    navigation<SettingsRoute.Api>(metadata = ListDetailSceneStrategy.detailPane()) {
        val navigator = LocalNavController.current
        ApiSettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.Data>(metadata = ListDetailSceneStrategy.detailPane()) {
        val navigator = LocalNavController.current
        DataSettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.History>(metadata = ListDetailSceneStrategy.detailPane()) {
        val navigator = LocalNavController.current
        HistorySettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.DebugOptions>(metadata = ListDetailSceneStrategy.detailPane()) {
        DebugOptionsView()
    }

    navigation<SettingsRoute.Filters>(metadata = ListDetailSceneStrategy.detailPane()) {
        val navigator = LocalNavController.current
        FiltersSettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.Licenses>(metadata = ListDetailSceneStrategy.detailPane()) {
        val navigator = LocalNavController.current
        LicensePage { navigator?.goBack() }
    }
    navigation<SettingsRoute.General.Main>(metadata = ListDetailSceneStrategy.detailPane()) {
        val navigator = LocalNavController.current
        GeneralSettingsPage(
            SettingsRoute.General.Main,
            { navigator?.navigate(it) },
            { navigator?.goBack() }
        )
    }
    navigation<SettingsRoute.Theme.Main>(metadata = ListDetailSceneStrategy.detailPane()) {
        val navigator = LocalNavController.current
        ThemeSettingsPage(
            { navigator?.navigate(it) },
            { navigator?.goBack() }
        )
    }
    navigation<SettingsRoute.Theme.Editor>(metadata = ListDetailSceneStrategy.extraPane()) {
        val navigator = LocalNavController.current
        ThemeEditor { navigator?.goBack() }
    }

    navigation<SettingsRoute.General.Feeds>(metadata = ListDetailSceneStrategy.extraPane()) {
        val navigator = LocalNavController.current
        FeedSettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.General.Posts>(metadata = ListDetailSceneStrategy.extraPane()) {
        val navigator = LocalNavController.current
        PostSettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.General.Views>(metadata = ListDetailSceneStrategy.extraPane()) {
        val navigator = LocalNavController.current
        ViewsSettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.General.LateralMenu>(metadata = ListDetailSceneStrategy.extraPane()) {
        val navigator = LocalNavController.current
        LateralMenuSettingsPage { navigator?.goBack() }
    }
    navigation<SettingsRoute.General.Comments>(metadata = ListDetailSceneStrategy.extraPane()) {
        val navigator = LocalNavController.current
        CommentsSettingsPage { navigator?.goBack() }
    }
}
