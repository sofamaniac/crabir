package com.sofamaniac.crabir.navigation.routes

import kotlinx.serialization.Serializable

@Serializable
class SettingsPage(val route: SettingsRoute? = null) : Route

@Serializable
object ViewManagerRoute : Route

@Serializable
object SortManagerRoute : Route

@Serializable
object DefaultFeedSetterRoute : Route


sealed interface SettingsRoute : Route {
    sealed interface DetailsRoute : SettingsRoute
    sealed interface ExtraRoute : DetailsRoute

    @Serializable
    object Main : SettingsRoute

    @Serializable
    object Licenses : DetailsRoute

    sealed interface General : SettingsRoute {
        @Serializable
        object Main : General, DetailsRoute

        @Serializable
        object Feeds : General, ExtraRoute

        @Serializable
        object Posts : General, ExtraRoute

        @Serializable
        object Comments : General, ExtraRoute

        @Serializable
        object Views : General, ExtraRoute

        @Serializable
        object LateralMenu : General, ExtraRoute
    }

    sealed interface Theme : SettingsRoute {
        @Serializable
        object Main : Theme, DetailsRoute

        @Serializable
        object Editor : Theme, ExtraRoute
    }

    @Serializable
    object Filters : DetailsRoute

    @Serializable
    object DebugOptions : DetailsRoute

    @Serializable
    object Api : DetailsRoute

    @Serializable
    object Data : DetailsRoute

    @Serializable
    object History : DetailsRoute
}
