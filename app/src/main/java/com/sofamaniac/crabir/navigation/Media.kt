package com.sofamaniac.crabir.navigation

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import com.sofamaniac.crabir.navigation.routes.FullscreenGalleryRoute
import com.sofamaniac.crabir.navigation.routes.FullscreenImageRoute
import com.sofamaniac.crabir.navigation.routes.FullscreenVideoRoute
import com.sofamaniac.crabir.navigation.routes.Route
import com.sofamaniac.crabir.navigation.routes.SimpleImageRoute
import com.sofamaniac.crabir.navigation.routes.SimpleVideoRoute
import com.sofamaniac.crabir.ui.media.SimpleFullscreenImage
import com.sofamaniac.crabir.ui.media.videoPlayer.FullscreenVideo
import com.sofamaniac.crabir.ui.post.FullscreenGallery
import com.sofamaniac.crabir.ui.post.FullscreenImageView
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
val imagesNavigationModule = module {
    navigation<SimpleImageRoute> { route ->
        SimpleFullscreenImage(route.url)
    }
    single<List<DeepLinkMatcher<Route, *>>>(named<SimpleImageRoute>()) {
        listOf(SimpleImageRoute.matchers)
    }
    navigation<FullscreenImageRoute> { route ->
        val navigator = LocalNavController.current
        FullscreenImageView(
            route.post,
            dismiss = { navigator?.goBack() }
        )
    }
    navigation<FullscreenVideoRoute> { route ->
        val navigator = LocalNavController.current
        FullscreenVideo(route.post, dismiss = { navigator?.goBack() })
    }
    navigation<SimpleVideoRoute> { route ->
        val navigator = LocalNavController.current
        FullscreenVideo(route.url, dismiss = { navigator?.goBack() })
    }
    single<List<DeepLinkMatcher<Route, *>>>(named<SimpleVideoRoute>()) {
        listOf(SimpleVideoRoute.matchers)
    }
    navigation<FullscreenGalleryRoute> { route ->
        val navigator = LocalNavController.current
        FullscreenGallery(
            route.post,
            initialPage = route.page,
            dismiss = { navigator?.goBack() })
    }

}

