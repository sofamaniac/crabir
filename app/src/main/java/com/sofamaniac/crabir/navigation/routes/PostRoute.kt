package com.sofamaniac.crabir.navigation.routes

import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import kotlinx.serialization.Serializable

private const val ROUTE = "/r/{subreddit}/comments/{id}/{title}"
private const val SHORT_ROUTE = "/r/{subreddit}/s/{id}"
private const val LONG_ROUTE = "/r/{subreddit}/comments/{id}/{title}/{commentId}?context={context}"
private const val LONG_ROUTE_TRAILING =
    "/r/{subreddit}/comments/{id}/{title}/{commentId}/?context={context}"
private const val LONGER_ROUTE =
    "/r/{subreddit}/comments/{id}/{title}/comment/{commentId}?context={context}"
private const val LONGER_ROUTE_TRAILING =
    "/r/{subreddit}/comments/{id}/{title}/comment/{commentId}/?context={context}"

private val urls = listOf(
    ROUTE, SHORT_ROUTE, LONG_ROUTE, LONG_ROUTE_TRAILING, LONGER_ROUTE, LONGER_ROUTE_TRAILING
)

@Serializable
class PostRoute(val postPermalink: String, val comment: String? = null, val context: Int? = null) :
    Route {
    companion object {
        val matchers = urls.map { UriDeepLinkMatcher(DeepLinkUri(it), serializer()) }
    }
}
