package com.sofamaniac.crabir.navigation.routes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey

@Serializable
sealed interface TopLevelRoute : Route
