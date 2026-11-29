package com.mushinlab.launcher.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import com.mushinlab.launcher.core.ui.SpaceBackdrop

internal const val BACKGROUND_FADE_MS = 2_000
internal val BackgroundEasing: Easing = EaseInOut

@Composable
internal fun BackgroundImage(background: ImageBitmap?, state: HomeUiState, modifier: Modifier) {
    val launch = remember { LaunchImage(background != null) }
    key(state.spaceId) {
        var shown by remember { mutableStateOf(background?.takeIf { launch.take() }) }
        LaunchedEffect(background) {
            launch.take()
            background?.prepareToDraw()
            shown = background
        }
        Crossfade(
            shown,
            modifier,
            animationSpec = tween(BACKGROUND_FADE_MS, easing = BackgroundEasing),
            label = "background",
        ) { image ->
            if (image != null) {
                SpaceBackdrop(
                    image,
                    state.backgroundBrightness,
                    state.backgroundBlur,
                    Modifier.fillMaxSize().testTag("home_background"),
                )
            }
        }
    }
}

private class LaunchImage(private var pending: Boolean) {
    fun take(): Boolean = pending.also { pending = false }
}
