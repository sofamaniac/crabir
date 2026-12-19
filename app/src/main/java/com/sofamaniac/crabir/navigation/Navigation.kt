package com.sofamaniac.crabir.navigation

import android.util.Log
import androidx.compose.runtime.compositionLocalOf
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.sofamaniac.crabir.navigation.navigator.Navigator
import com.sofamaniac.crabir.navigation.routes.Route
import kotlinx.serialization.serializer


val LocalNavController = compositionLocalOf<Navigator?> { null }
val BASE_URLS = listOf(
    "www.reddit.com",
    "old.reddit.com",
    "new.reddit.com",
    "i.reddit.com",
    "v.reddit.com",
    "preview.reddit.com",
    "reddit.com",
)

/** Convert a reddit URL to a local URL.
 * Examples:
 * - `reddit.com/r/test` -> `/r/test`
 * - `https://www.reddit.com/u/sofamaniac` -> `/u/sofamaniac`
 */
fun String.toLocalUrl(): String {
    val removeProtocol = Regex("^(https?://)?")
    val url = removeProtocol.replace(this, "")
    return BASE_URLS.fold(url) { acc, s ->
        if (acc.startsWith(s))
            acc.replaceFirst(s, "")
        else acc
    }
}

inline fun <reified T : Route> matchers(url: String): List<UriDeepLinkMatcher<T>> {
    val url = url.removePrefix("/").removeSuffix("/")
    val links: List<UriDeepLinkMatcher<T>> = BASE_URLS.map {
        UriDeepLinkMatcher(DeepLinkUri("$it/$url"), serializer())
    }
    val linksTrailing: List<UriDeepLinkMatcher<T>> =
        BASE_URLS.map { UriDeepLinkMatcher(DeepLinkUri("$it/$url/"), serializer()) }
    Log.d("makeDeepLinks", "Generating links for $url")
    for (link in links) {
        Log.d("makeDeepLinks", link.toString())
    }
    return links + linksTrailing
}
