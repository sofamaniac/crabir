package com.sofamaniac.crabir.navigation.routes

import android.util.Log
import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import com.sofamaniac.crabir.navigation.BASE_URLS
import com.sofamaniac.crabir.ui.user.ProfileTabs
import kotlinx.serialization.Serializable

val baseUrls = listOf("user/{author}", "u/{author}")

@Serializable
class ProfileRoute(val username: String, val tab: ProfileTabs = ProfileTabs.Overview) : Route {
    companion object {
        val matchers: List<DeepLinkMatcher<ProfileRoute, *>> = listOf(ProfileDeepLinkMatcher())
    }
}

class ProfileDeepLinkMatcher :
    DeepLinkMatcher<ProfileRoute, DeepLinkMatcher.MatchResult<ProfileRoute>>() {
    override fun matchRequest(request: DeepLinkRequest): MatchResult<ProfileRoute>? {
        val uri = request.uri ?: return null
        if (uri.host !in BASE_URLS) return null
        val pathSegments = uri.pathSegments
        Log.v("ProfileDeepLinkMatcher", "pathSegments: $pathSegments")
        if (pathSegments.size !in 2..3) return null
        if (pathSegments[0] !in listOf("u", "user")) return null
        val username = pathSegments[1]
        val tab = if (pathSegments.size == 3) {
            ProfileTabs.fromString(pathSegments[2])
        } else {
            ProfileTabs.Overview
        }
        return MatchResult(ProfileRoute(username, tab))
    }
}

@Serializable
object SavedRoute : Route {
    const val URL = "crabir://saved"
}
