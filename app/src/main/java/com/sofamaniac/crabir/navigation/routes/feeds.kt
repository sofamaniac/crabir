package com.sofamaniac.crabir.navigation.routes

import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.sofamaniac.crabir.navigation.matchers
import com.sofamaniac.crabir.prefix
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute : TopLevelRoute

@Serializable
object DefaultFeedRoute : TopLevelRoute

@Serializable
object SubscriptionsRoute : TopLevelRoute

@Serializable
class SearchRoute(val subreddit: String = "", val flair: String = "", val initialTab: Int? = null) :
    TopLevelRoute {
    companion object {
        const val URL = "crabir://search"
        val matcher = listOf(UriDeepLinkMatcher(DeepLinkUri("crabir://search"), serializer()))
    }
}

@Serializable
object InboxRoute : TopLevelRoute

@Serializable
object HistoryRoute : TopLevelRoute

@Serializable
/**
 * @param subreddit the prefixed display name of the subreddit
 */
class SubredditRoute private constructor(val subreddit: String) : TopLevelRoute {

    companion object {

        operator fun invoke(sub: String) = SubredditRoute(subreddit = sub.prefix("r/"))

        val matchers: List<UriDeepLinkMatcher<SubredditRoute>> =
            matchers("r/{subreddit}")
    }
}

@Serializable
class WikiPageRoute(val subreddit: String, val page: String) : Route {
    companion object {
        val matchers: List<UriDeepLinkMatcher<WikiPageRoute>> =
            matchers("r/{subreddit}/wiki/{page}")
    }
}


@Serializable
/**
 * @param subreddit the prefixed display name of the subreddit
 */
class SubredditInfoRoute(val subreddit: String) : Route {

    init {
        assert(subreddit.startsWith("r/"))
    }
}

@Serializable
class MultiRoute(val name: String) : Route {
    init {
        assert(name.startsWith("m/"))
    }
}

@Serializable
class MultiInfoRoute(val name: String) : Route {
    init {
        assert(name.startsWith("m/"))
    }
}
