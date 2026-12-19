package com.sofamaniac.crabir.navigation.routes

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import com.sofamaniac.crabir.domain.model.Fullname
import kotlinx.serialization.Serializable

val URLS = listOf(
    "preview.reddit.com",
    "preview.redd.it",
    "i.redd.it",
    "i.imgur.com"
)

@Serializable
data class SimpleImageRoute(val url: String) : Route {
    companion object {
        val matchers = ImageDeepLinkMatcher()
    }
}

class ImageDeepLinkMatcher :
    DeepLinkMatcher<SimpleImageRoute, DeepLinkMatcher.MatchResult<SimpleImageRoute>>() {
    override fun matchRequest(request: DeepLinkRequest): MatchResult<SimpleImageRoute>? {
        val uri = request.uri ?: return null
        if (uri.authority !in URLS) return null
        return MatchResult(SimpleImageRoute(uri.toString()))
    }
}

@Serializable
class FullscreenImageRoute(val post: Fullname) : Route

@Serializable
class FullscreenVideoRoute(val post: Fullname) : Route

@Serializable
class SimpleVideoRoute(val url: String) : Route {
    companion object {
        val matchers = VideoDeepLinkMatcher()
    }
}

class VideoDeepLinkMatcher :
    DeepLinkMatcher<SimpleVideoRoute, DeepLinkMatcher.MatchResult<SimpleVideoRoute>>() {
    override fun matchRequest(request: DeepLinkRequest): MatchResult<SimpleVideoRoute>? {
        val uri = request.uri ?: return null
        if (uri.authority != "v.redd.it") return null
        return MatchResult(SimpleVideoRoute(uri.toString()))
    }
}

@Serializable
class FullscreenGalleryRoute(val post: Fullname, val page: Int = 0) : Route
