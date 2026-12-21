/*
 * *
 *  * Created by sofamaniac
 *  * Copyright (c) 2026 . All rights reserved.
 *  * Last modified 1/12/26, 5:14 PM
 *
 */

package com.sofamaniac.crabir

import android.annotation.SuppressLint
import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.memoryCacheMaxSizePercentWhileInBackground
import coil3.util.DebugLogger
import com.sofamaniac.crabir.navigation.LocalNavController
import com.sofamaniac.crabir.navigation.Matchers
import com.sofamaniac.crabir.navigation.navigationModule
import com.sofamaniac.crabir.navigation.navigator.Navigator
import com.sofamaniac.crabir.navigation.navigator.rememberNavigationState
import com.sofamaniac.crabir.navigation.navigator.toEntries
import com.sofamaniac.crabir.navigation.routes.DefaultFeedRoute
import com.sofamaniac.crabir.navigation.routes.InboxRoute
import com.sofamaniac.crabir.navigation.routes.ProfileRoute
import com.sofamaniac.crabir.navigation.routes.Route
import com.sofamaniac.crabir.navigation.routes.SearchRoute
import com.sofamaniac.crabir.navigation.routes.SettingsRoute
import com.sofamaniac.crabir.navigation.routes.SubredditRoute
import com.sofamaniac.crabir.navigation.routes.SubscriptionsRoute
import com.sofamaniac.crabir.settings.ConfigureSettings
import com.sofamaniac.crabir.settings.theme.ConfigureCrabirTheme
import com.sofamaniac.crabir.ui.media.videoPlayer.VideoPlayerManager
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.annotation.KoinViewModelScopeApi
import org.koin.core.option.viewModelScopeFactory
import org.koin.plugin.module.dsl.startKoin


@KoinApplication
class CrabirApp : Application() {
    @OptIn(KoinViewModelScopeApi::class)
    override fun onCreate() {
        super.onCreate()
        startKoin<CrabirApp> {
            //androidLogger(Level.DEBUG)
            androidContext(this@CrabirApp)
            options(viewModelScopeFactory())
            modules(navigationModule)
        }
    }
}


class MainActivity : ComponentActivity() {
    var navigator: Navigator? = null
    var uriHandler: UriHandler? = null

    private var pendingIntent: Intent? = null

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (isReady()) {
            handleIntent(intent)
        } else {
            pendingIntent = intent
        }
    }

    private fun isReady(): Boolean {
        return navigator != null && uriHandler != null
    }

    private fun handleIntent(intent: Intent) {
        if (!isReady()) {
            pendingIntent = intent
            return
        }
        val navController = navigator!!
        Log.d("MainActivity", "handleIntent: $intent")
        if (!navController.handleDeepLink(intent)) {
            intent.data?.let { uri ->
                runCatching {
                    uriHandler!!.openUri(uri.toString())
                }.onFailure { e ->
                    Log.e("MainActivity", "handleIntent: failed to open uri: $uri", e)
                }
            }
        }
    }

    private fun processPendingIntent() {
        pendingIntent?.let { intent ->
            pendingIntent = null
            handleIntent(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var keepSplashOnScreen = true
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }
        VideoPlayerManager.initialize(this)
        enableEdgeToEdge()
        setContent {
            uriHandler = LocalUriHandler.current
            val navigationState = rememberNavigationState(
                startRoute = DefaultFeedRoute,
                topLevelRoutes = setOf(
                    DefaultFeedRoute,
                    SubredditRoute(""),
                    SubscriptionsRoute,
                    SearchRoute(),
                    InboxRoute,
                    ProfileRoute("me"),
                    SettingsRoute.Main,
                )
            )
            val matchers: Matchers by inject()
            val navController = remember { Navigator(navigationState, matchers.matchers) }
            SideEffect {
                navigator = navController
                processPendingIntent()
                keepSplashOnScreen = false
            }
            setImageLoader()
            MainScreen(navController = navController)
        }
    }
}

@Immutable
data class CrabirUriHandler(val navController: Navigator?, val fallback: UriHandler) :
    UriHandler {
    override fun openUri(uri: String) {
        Log.v("CrabirUriHandler", "opening: $uri")
        navController?.navigate(uri.toUri())?.let {
            if (!it) {
                Log.i("CrabirUriHandler", "could not open: $uri")
                fallback.openUri(uri)
            }
        }
    }

}

@SuppressLint("ComposableNaming")
@Composable
fun setImageLoader() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context).memoryCache {
            MemoryCache.Builder().maxSizePercent(context, 0.25)
                .build()
        }.diskCache {
            // 2go
            val size: Long = 2L * 1024L * 1024L * 1024L
            DiskCache.Builder()
                .maxSizeBytes(size)
                .directory(context.cacheDir.resolve("image_cache")).build()
        }
            .memoryCacheMaxSizePercentWhileInBackground(0.10)
            .let { builder -> if (BuildConfig.DEBUG) builder.logger(DebugLogger()) else builder }
            .build()
    }
}


@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun MainScreen(
    navController: Navigator,
) {
    val lifecycleOwner by rememberUpdatedState(LocalLifecycleOwner.current)
    DisposableEffect(lifecycleOwner) {
        val player = VideoPlayerManager.getInstance()
        val lifecycle = lifecycleOwner.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> player.pause()
                Lifecycle.Event.ON_RESUME -> player.play()
                Lifecycle.Event.ON_DESTROY -> VideoPlayerManager.releasePlayer()
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            Log.d("MainScreen", "onDispose")
            lifecycle.removeObserver(observer)
        }
    }
    ConfigureCrabirTheme {
        ConfigureSettings {
            ConfigureAccount(onAccountChange = {
                navController.clear()
                navController.navigate(DefaultFeedRoute)
            }) {
                CompositionLocalProvider(
                    LocalNavController provides navController,
                ) {
                    SetShortcuts()
                    val entryProvider = koinEntryProvider<Route>()
                    val sceneStrategies = rememberStrategies()
                    SharedTransitionLayout {
                        NavDisplay(
                            entries = navController.state.toEntries(entryProvider),
                            onBack = { navController.goBack() },
                            sceneStrategies = sceneStrategies,
                            sharedTransitionScope = this,
                        )
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberStrategies(): List<SceneStrategy<Route>> {
    val paneHandleState = rememberPaneExpansionState()
    paneHandleState.setFirstPaneProportion(0.5f)
    val listDetailStrategy = rememberListDetailSceneStrategy<Route>(
        backNavigationBehavior = BackNavigationBehavior.PopUntilScaffoldValueChange,
        paneExpansionDragHandle = { state ->
            val interactionSource = remember { MutableInteractionSource() }
            VerticalDragHandle(
                interactionSource = interactionSource,
                modifier = Modifier.paneExpansionDraggable(
                    state,
                    LocalMinimumInteractiveComponentSize.current,
                    interactionSource,
                ),
            )
        },
        paneExpansionState = paneHandleState
    )
    val singlePaneStrategy = remember { SinglePaneSceneStrategy<Route>() }
    val dialogStrategy = remember { DialogSceneStrategy<Route>() }
    val splitScreen = LocalViewSettings.current.splitScreenEnabled
    val strategies = remember(splitScreen, listDetailStrategy, singlePaneStrategy) {
        val baseStrategies = listOf(dialogStrategy)
        if (splitScreen) baseStrategies + listDetailStrategy
        else baseStrategies
    }
    return strategies
}
