package com.mushinlab.launcher.feature.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mushinlab.launcher.core.model.WidgetCell
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.GlyphImage
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.core.ui.Motion

@Stable
internal class WidgetArrange {
    var preview by mutableStateOf<WidgetCell?>(null)
    var moving by mutableStateOf(false)
    var overTrash by mutableStateOf(false)
    var trashBottom = 0f

    fun track(drag: Offset?, restCenterY: Float): Boolean {
        val over = drag != null && restCenterY + drag.y < trashBottom
        val entered = over && !overTrash
        moving = drag != null
        overTrash = over
        return entered
    }
}

@Composable
internal fun WidgetTrash(over: Boolean, onBottom: (Float) -> Unit) {
    val danger = LocalMushinColors.current.danger
    val fill by animateColorAsState(
        danger.copy(alpha = if (over) OVER_ALPHA else IDLE_ALPHA),
        tween(Motion.TRANSITION_MS),
        label = "trash",
    )
    val description = stringResource(R.string.widget_remove)
    Box(
        Modifier
            .fillMaxSize()
            .padding(horizontal = TILE_MARGIN, vertical = TRASH_INSET)
            .onGloballyPositioned { onBottom(it.boundsInRoot().bottom) }
            .background(fill, RoundedCornerShape(percent = 50))
            .semantics {
                contentDescription = description
                selected = over
            }
            .testTag("widget_trash"),
        contentAlignment = Alignment.Center,
    ) {
        GlyphImage(Glyph.DELETE, Color.White, TRASH_GLYPH)
    }
}

private const val IDLE_ALPHA = 0.35f
private const val OVER_ALPHA = 0.9f
private val TRASH_INSET = 4.dp
private val TRASH_GLYPH = 22.dp
