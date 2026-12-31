package com.hippo.ehviewer.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import com.ehviewer.core.ui.util.ProvideVectorPainterCache
import com.hippo.ehviewer.ui.theme.EhTheme
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.LocalGlobalDialogState
import com.ramcosta.composedestinations.animations.NavHostAnimatedDestinationStyle
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.preferenceTheme
import soup.compose.material.motion.animation.materialSharedAxisXIn
import soup.compose.material.motion.animation.materialSharedAxisXOut
import soup.compose.material.motion.animation.rememberSlideDistance

inline fun ComponentActivity.setMD3Content(crossinline content: @Composable DialogState.() -> Unit) = setContent {
    EhTheme(useDarkTheme = isSystemInDarkTheme()) {
        val theme = preferenceTheme(
            iconColor = MaterialTheme.colorScheme.primary,
            titleTextStyle = MaterialTheme.typography.titleMedium,
        )
        ProvidePreferenceTheme(theme) {
            ProvideVectorPainterCache {
                val dialogState = remember { DialogState() }
                CompositionLocalProvider(LocalGlobalDialogState provides dialogState) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        content(dialogState)
                        dialogState.Place()
                    }
                }
            }
        }
    }
}

private typealias Ty = AnimatedContentTransitionScope<NavBackStackEntry>

private fun Ty.homeSlideDirection(): Int? {
    val from = homeTabIndex(initialState.destination.route)
    val to = homeTabIndex(targetState.destination.route)
    return if (from >= 0 && to >= 0 && from != to) {
        if (to > from) 1 else -1
    } else {
        null
    }
}

private fun Ty.homeEnterTransition(): EnterTransition? = homeSlideDirection()?.let { direction ->
    slideInHorizontally(
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        initialOffsetX = { it * direction },
    )
}

private fun Ty.homeExitTransition(): ExitTransition? = homeSlideDirection()?.let { direction ->
    slideOutHorizontally(
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        targetOffsetX = { -it * direction },
    )
}

@Composable
fun rememberEhNavAnim(): NavHostAnimatedDestinationStyle {
    val slideDistance = rememberSlideDistance()
    return remember(slideDistance) {
        object : NavHostAnimatedDestinationStyle() {
            override val enterTransition: Ty.() -> EnterTransition = {
                homeEnterTransition() ?: materialSharedAxisXIn(true, slideDistance)
            }
            override val exitTransition: Ty.() -> ExitTransition = {
                homeExitTransition() ?: materialSharedAxisXOut(true, slideDistance)
            }
            override val popEnterTransition: Ty.() -> EnterTransition = {
                homeEnterTransition() ?: materialSharedAxisXIn(false, slideDistance)
            }
            override val popExitTransition: Ty.() -> ExitTransition = {
                homeExitTransition() ?: materialSharedAxisXOut(false, slideDistance)
            }
        }
    }
}
