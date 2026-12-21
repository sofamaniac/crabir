package com.sofamaniac.crabir.navigation.navigator

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import com.sofamaniac.crabir.navigation.routes.Route
import com.sofamaniac.crabir.navigation.routes.TopLevelRoute

/**
 * Handles navigation events (forward and back) by updating the navigation state.
 */
class Navigator(val state: NavigationState, val matchers: List<DeepLinkMatcher<Route, *>>) {

    val currentStack
        get() = state.backStacks[state.topLevelRoute::class]
            ?: error("Stack for ${state.topLevelRoute} not found")

    fun navigate(route: Route) {
        if (route is TopLevelRoute) {
            // This is a top level route, just switch to it.
            state.topLevelRoute = route
            currentStack.clear()
        }
        currentStack.add(route)
    }

    fun goBack() {
        val currentRoute = currentStack.last()

        // If we're at the base of the current route, go back to the start route stack.
        if (currentRoute == state.topLevelRoute) {
            state.topLevelRoute = state.startRoute
        } else {
            currentStack.removeLastOrNull()
        }
    }

    fun navigate(route: Uri, clearBackStack: Boolean = false): Boolean {
        val request = DeepLinkRequest(route)
        val result = matchers.firstNotNullOfOrNull { matcher ->
            Log.d("Navigator", "handleDeepLink: matching $request with $matcher")
            matcher.match(request)
        }
        if (result == null) {
            Log.d("Navigator", "handleDeepLink: no match found")
            return false
        }

        if (clearBackStack) {
            currentStack.clear()
        }
        currentStack.add(result.key)
        return true
    }

    /** returns true if the intent was successfully handled. */
    fun handleDeepLink(intent: Intent): Boolean {
        if (intent.data == null && intent.extras == null) {
            Log.d("Navigator", "handleDeepLink: intent has no data")
            return true
        }
        return navigate(intent.data!!)
    }

    fun clear() {
        state.clear()
    }
}
