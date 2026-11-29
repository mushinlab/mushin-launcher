package com.mushinlab.launcher.feature.settings

import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.GlyphImage
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.core.ui.MushinType
import com.mushinlab.launcher.core.ui.PopupStyle
import com.mushinlab.launcher.core.ui.SingleLineText
import com.mushinlab.launcher.core.ui.popupSurface
import com.mushinlab.launcher.core.ui.pressable

@Composable
fun <T> DropdownRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    tagPrefix: String,
    style: ((T) -> TextStyle)? = null,
    leading: (@Composable (T) -> Unit)? = null,
    onSelect: (T) -> Unit,
) {
    val colors = LocalMushinColors.current
    var expanded by remember { mutableStateOf(false) }
    var rowWidth by remember { mutableIntStateOf(0) }
    val current = options.firstOrNull { it.first == selected }
    Box(Modifier.settingsCard().onSizeChanged { rowWidth = it.width }) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .pressable(role = Role.DropdownList) { expanded = true }
                .testTag("${tagPrefix}_dropdown")
                .padding(horizontal = CARD_PADDING, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                BasicText(title, style = MushinType.style(17.sp, colors.textPrimary))
                if (current != null) {
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        leading?.invoke(current.first)
                        if (leading != null) Spacer(Modifier.width(8.dp))
                        SingleLineText(current.second, MushinType.style(14.sp, colors.textSecondary))
                    }
                }
            }
            BasicText("▾", style = MushinType.style(17.sp, colors.textSecondary))
        }
        if (expanded) {
            Popup(
                popupPositionProvider = remember { BelowOrAbove() },
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true),
            ) {
                DimBehindWindow(colors.isDark)
                DropdownMenu(options, MenuChoice({ it == selected }), tagPrefix, rowWidth, style, leading) {
                    expanded = false
                    onSelect(it)
                }
            }
        }
    }
}

@Composable
fun <T> MultiDropdownRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: List<T>,
    tagPrefix: String,
    onToggle: (T) -> Unit,
) {
    val colors = LocalMushinColors.current
    var expanded by remember { mutableStateOf(false) }
    var rowWidth by remember { mutableIntStateOf(0) }
    val names = options.toMap()
    val summary = selected.mapNotNull { names[it] }.joinToString()
    Box(Modifier.settingsCard().onSizeChanged { rowWidth = it.width }) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .pressable(role = Role.DropdownList) { expanded = true }
                .testTag("${tagPrefix}_dropdown")
                .padding(horizontal = CARD_PADDING, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                BasicText(title, style = MushinType.style(17.sp, colors.textPrimary))
                Spacer(Modifier.height(2.dp))
                SingleLineText(summary, MushinType.style(14.sp, colors.textSecondary))
            }
            BasicText("▾", style = MushinType.style(17.sp, colors.textSecondary))
        }
        if (expanded) {
            Popup(
                popupPositionProvider = remember { BelowOrAbove() },
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true),
            ) {
                DimBehindWindow(colors.isDark)
                val choice =
                    MenuChoice<T>({ it in selected }, { it !in selected || selected.size > 1 }, multiple = true)
                DropdownMenu(options, choice, tagPrefix, rowWidth, null, null, onToggle)
            }
        }
    }
}

private class MenuChoice<T>(
    val isSelected: (T) -> Boolean,
    val isEnabled: (T) -> Boolean = { true },
    val multiple: Boolean = false,
)

@Composable
private fun <T> DropdownMenu(
    options: List<Pair<T, String>>,
    choice: MenuChoice<T>,
    tagPrefix: String,
    widthPx: Int,
    style: ((T) -> TextStyle)?,
    leading: (@Composable (T) -> Unit)?,
    onPick: (T) -> Unit,
) {
    val colors = LocalMushinColors.current
    val width = with(LocalDensity.current) { widthPx.toDp() }
    Column(
        Modifier
            .width(width)
            .heightIn(max = MENU_MAX_HEIGHT)
            .popupSurface(colors, RoundedCornerShape(CARD_RADIUS))
            .verticalScroll(rememberScrollState())
            .testTag("${tagPrefix}_menu"),
    ) {
        options.forEach { (value, label) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .let {
                        if (choice.multiple) {
                            it.semantics { selected = choice.isSelected(value) }
                        } else {
                            it.selectedBackground(choice.isSelected(value))
                        }
                    }
                    .pressable(
                        enabled = choice.isEnabled(value),
                        role = if (choice.multiple) Role.Checkbox else Role.RadioButton,
                    ) { onPick(value) }
                    .testTag("${tagPrefix}_$value")
                    .alpha(if (choice.isEnabled(value)) 1f else DISABLED_ALPHA)
                    .padding(horizontal = CARD_PADDING),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leading?.invoke(value)
                if (leading != null) Spacer(Modifier.width(12.dp))
                SingleLineText(
                    label,
                    style?.invoke(value) ?: MushinType.style(16.sp, colors.textPrimary),
                    Modifier.weight(1f),
                )
                if (choice.multiple && choice.isSelected(value)) {
                    GlyphImage(Glyph.CHECK, colors.accent, CHECK_SIZE)
                }
            }
        }
    }
}

@Composable
private fun DimBehindWindow(isDark: Boolean) {
    val view = LocalView.current
    val blurPx = with(LocalDensity.current) { PopupStyle.blurRadius.roundToPx() }
    DisposableEffect(view, isDark, blurPx) {
        val window = view.rootView
        (window.layoutParams as? WindowManager.LayoutParams)?.let { params ->
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_DIM_BEHIND or
                WindowManager.LayoutParams.FLAG_BLUR_BEHIND
            params.dimAmount = PopupStyle.scrimAlpha(isDark)
            params.blurBehindRadius = blurPx
            view.context.getSystemService(WindowManager::class.java).updateViewLayout(window, params)
        }
        onDispose {
            (window.layoutParams as? WindowManager.LayoutParams)?.takeIf { window.isAttachedToWindow }?.let { params ->
                params.flags = params.flags and
                    (WindowManager.LayoutParams.FLAG_DIM_BEHIND or WindowManager.LayoutParams.FLAG_BLUR_BEHIND).inv()
                view.context.getSystemService(WindowManager::class.java).updateViewLayout(window, params)
            }
        }
    }
}

private class BelowOrAbove : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val below = anchorBounds.bottom
        val y = if (below + popupContentSize.height <= windowSize.height) {
            below
        } else {
            (anchorBounds.top - popupContentSize.height).coerceAtLeast(0)
        }
        return IntOffset(anchorBounds.left, y)
    }
}

private val MENU_MAX_HEIGHT = 360.dp
private val CHECK_SIZE = 20.dp
