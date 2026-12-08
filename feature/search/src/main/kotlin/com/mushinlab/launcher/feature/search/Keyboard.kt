package com.mushinlab.launcher.feature.search

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.mushinlab.launcher.core.search.GestureDecoder
import com.mushinlab.launcher.core.search.KeyAction
import com.mushinlab.launcher.core.search.KeySpec
import com.mushinlab.launcher.core.search.KeyboardLayout
import com.mushinlab.launcher.core.search.KeyboardLayouts
import com.mushinlab.launcher.core.ui.BrushTrailLayer
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.core.ui.MushinType
import com.mushinlab.launcher.core.ui.pressFeedback
import kotlin.math.roundToInt

@Composable
fun Keyboard(
    layout: KeyboardLayout,
    nextLayoutLabel: String,
    haptics: Boolean,
    actions: KeyboardActions,
    glide: Glide,
    clearTrail: Boolean,
    modifier: Modifier = Modifier,
    excludeSystemGestures: Boolean = true,
    drawn: Boolean = false,
) {
    val density = LocalDensity.current
    val view = LocalView.current
    val state = remember { KeyboardState() }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val currentActions by rememberUpdatedState(actions)
    val currentHaptics by rememberUpdatedState(haptics)
    val rowHeightPx = with(density) { KeyboardDimens.rowHeight.toPx() }
    val paddingPx = with(density) { KeyboardDimens.verticalPadding.toPx() }
    val gapPx = with(density) { KeyboardDimens.gap.toPx() }
    val rowGapPx = with(density) { KeyboardDimens.rowGap.toPx() }
    val keys = remember(layout, size) {
        KeyboardGeometry.compute(layout, size.width.toFloat(), rowHeightPx, paddingPx, gapPx, rowGapPx)
    }
    val decoder = remember(layout, size, glide.shiftPenalty, glide.suggestMargin) {
        GestureDecoder(
            glideCenters(size.width.toFloat(), rowHeightPx, paddingPx, gapPx, layout),
            glide.shiftPenalty,
            glide.suggestMargin,
        )
    }
    val currentGlide by rememberUpdatedState(glide)
    LaunchedEffect(clearTrail) {
        if (clearTrail) state.clearDrawing()
    }
    val callbacks = KeyboardCallbacks(
        actions = { currentActions },
        glide = { points, vertices ->
            val letters = rowHeightPx * KeyboardLayouts.LETTER_ROWS
            val shape = vertices.map {
                it.copy(x = it.x / size.width, y = (it.y - paddingPx) / letters)
            }
            currentGlide.onGlide(decoder, points, shape)
        },
        haptic = { type -> if (currentHaptics) view.performHapticFeedback(type) },
    )
    val totalHeight = KeyboardDimens.rowHeight * layout.rowScales.sum() + KeyboardDimens.verticalPadding * 2
    Box(
        modifier
            .fillMaxWidth()
            .height(totalHeight)
            .onSizeChanged { size = it }
            .then(if (excludeSystemGestures) Modifier.systemGestureExclusion() else Modifier)
            .testTag("keyboard")
            .pointerInput(keys, decoder) {
                handleKeys(keys, state, callbacks, rowHeightPx * VECTOR_TOLERANCE)
            },
    ) {
        keys.forEachIndexed { index, key ->
            KeyboardKey(index, key, state, nextLayoutLabel, KeyDelete(drawn, haptics, actions))
        }
        BrushTrailLayer(state.brush, Modifier.matchParentSize().clipToBounds().testTag("glide_trail"))
        state.bubbleKey?.let { index ->
            keys.getOrNull(index)?.let { DigitBubble(it) }
        }
    }
}

private class KeyDelete(val drawn: Boolean, val haptics: Boolean, val actions: KeyboardActions)

@Composable
private fun KeyboardKey(
    index: Int,
    key: KeyGeometry,
    state: KeyboardState,
    nextLayoutLabel: String,
    delete: KeyDelete,
) {
    if (key.spec.action != KeyAction.BACKSPACE) {
        KeyView(index, key, state, nextLayoutLabel, delete.actions)
        return
    }
    val density = LocalDensity.current
    DeleteButton(
        delete.drawn,
        delete.haptics,
        delete.actions,
        Modifier
            .offset { IntOffset(key.rect.left.roundToInt(), key.rect.top.roundToInt()) }
            .size(with(density) { key.rect.width.toDp() }, with(density) { key.rect.height.toDp() }),
    )
}

@Composable
private fun KeyView(
    index: Int,
    key: KeyGeometry,
    state: KeyboardState,
    nextLayoutLabel: String,
    actions: KeyboardActions,
) {
    val colors = LocalMushinColors.current
    val density = LocalDensity.current
    val pressed by remember(index) { derivedStateOf { state.pressed[index] == true } }
    val label = keyLabel(key.spec, nextLayoutLabel)
    val description = keyDescription(key.spec, label)
    val size = keyTextSize(key.spec)
    val widthDp = with(density) { key.rect.width.toDp() }
    val heightDp = with(density) { key.rect.height.toDp() }
    Box(
        Modifier
            .offset { IntOffset(key.rect.left.roundToInt(), key.rect.top.roundToInt()) }
            .size(widthDp, heightDp)
            .clip(RoundedCornerShape(KeyboardDimens.radius))
            .background(colors.keyBackground)
            .pressFeedback(pressed)
            .testTag("key_${key.spec.char ?: key.spec.action?.name}")
            .semantics(mergeDescendants = true) {
                role = Role.Button
                description?.let { contentDescription = it }
                onClick {
                    key.spec.press(actions)
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = MushinType.style(size, colors.textPrimary))
        if (key.spec.action == KeyAction.RESIZE) ResizeMark(colors.textPrimary)
        val digit = key.spec.digit
        if (digit != null) {
            BasicText(
                digit.toString(),
                style = MushinType.style(MushinType.digitHintSize, colors.textSecondary),
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 4.dp),
            )
        }
    }
}

private fun keyLabel(spec: KeySpec, nextLayoutLabel: String): String = when (spec.action) {
    KeyAction.SWITCH_LAYOUT -> nextLayoutLabel
    KeyAction.SPACE, KeyAction.RESIZE, KeyAction.BACKSPACE -> ""
    null -> spec.char?.toString().orEmpty()
}

@Composable
private fun keyDescription(spec: KeySpec, label: String): String? = when (spec.action) {
    KeyAction.SPACE -> stringResource(R.string.search_key_space)
    KeyAction.RESIZE -> stringResource(R.string.search_key_resize)
    KeyAction.SWITCH_LAYOUT -> stringResource(R.string.search_key_switch, label)
    KeyAction.BACKSPACE -> stringResource(R.string.search_backspace)
    null -> null
}

private fun KeySpec.press(actions: KeyboardActions) {
    when (action) {
        KeyAction.SWITCH_LAYOUT -> actions.onSwitchLayout()
        KeyAction.SPACE -> actions.onChar(' ')
        KeyAction.RESIZE -> actions.onResize()
        KeyAction.BACKSPACE -> actions.onBackspace()
        null -> char?.let(actions::onChar)
    }
}

private fun keyTextSize(spec: KeySpec): TextUnit = when (spec.action) {
    null -> MushinType.keySize
    else -> MushinType.secondarySize
}

@Composable
private fun DigitBubble(key: KeyGeometry) {
    val colors = LocalMushinColors.current
    val density = LocalDensity.current
    val digit = key.spec.digit ?: return
    val bubbleW = with(density) { KeyboardDimens.bubbleWidth.toPx() }
    val bubbleH = with(density) { KeyboardDimens.bubbleHeight.toPx() }
    val x = (key.rect.center.x - bubbleW / 2).roundToInt()
    val y = (key.rect.top - bubbleH).roundToInt()
    Box(
        Modifier
            .offset { IntOffset(x, y) }
            .size(KeyboardDimens.bubbleWidth, KeyboardDimens.bubbleHeight)
            .clip(RoundedCornerShape(KeyboardDimens.radius))
            .background(colors.keyPressed)
            .testTag("digit_bubble"),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(digit.toString(), style = MushinType.style(MushinType.querySize, colors.textPrimary))
    }
}

@Composable
private fun ResizeMark(color: Color) {
    Canvas(Modifier.size(KeyboardDimens.resizeMark).testTag("resize_mark")) {
        val w = size.width
        val stroke = w * RESIZE_STROKE
        val inset = stroke / 2
        drawRoundRect(
            color,
            topLeft = Offset(inset, inset),
            size = Size(w - stroke, w - stroke),
            cornerRadius = CornerRadius(w * RESIZE_CORNER),
            style = Stroke(stroke),
        )
        val near = w * RESIZE_ARROW_START
        val far = w - near
        val head = w * RESIZE_ARROW_HEAD
        drawLine(color, Offset(near, far), Offset(far, near), stroke, StrokeCap.Round)
        drawLine(color, Offset(far, near), Offset(far - head, near), stroke, StrokeCap.Round)
        drawLine(color, Offset(far, near), Offset(far, near + head), stroke, StrokeCap.Round)
        drawLine(color, Offset(near, far), Offset(near + head, far), stroke, StrokeCap.Round)
        drawLine(color, Offset(near, far), Offset(near, far - head), stroke, StrokeCap.Round)
    }
}

private const val RESIZE_STROKE = 0.1f
private const val RESIZE_CORNER = 0.18f
private const val RESIZE_ARROW_START = 0.3f
private const val RESIZE_ARROW_HEAD = 0.2f
private const val VECTOR_TOLERANCE = 0.2f
