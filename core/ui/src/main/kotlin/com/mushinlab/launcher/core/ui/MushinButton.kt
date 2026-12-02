package com.mushinlab.launcher.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A pill-shaped text button on an opaque fill, so a button never reads as plain text (ADR-0080): a [primary] one in
 * the accent colour, the rest in the pressed-key colour. [tag] is its test tag; a disabled button keeps its place and
 * fades.
 */
@Composable
fun MushinButton(
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = LocalMushinColors.current
    val fill = if (primary) colors.accent else colors.keyPressed
    val content = if (primary) colors.background else colors.textPrimary
    val alpha = if (enabled) 1f else DISABLED_BUTTON_ALPHA
    Box(
        modifier
            .heightIn(min = BUTTON_HEIGHT)
            .clip(BUTTON_SHAPE)
            .background(fill.copy(alpha = fill.alpha * alpha))
            .pressable(
                enabled = enabled,
                pressedColor = content.copy(alpha = BUTTON_PRESS_ALPHA),
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(tag)
            .padding(horizontal = BUTTON_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        SingleLineText(label, MushinType.style(16.sp, content.copy(alpha = alpha), FontWeight.Medium))
    }
}

private val BUTTON_HEIGHT = 44.dp
private val BUTTON_PADDING = 20.dp
private val BUTTON_SHAPE = RoundedCornerShape(50)
private const val BUTTON_PRESS_ALPHA = 0.16f
private const val DISABLED_BUTTON_ALPHA = 0.4f
