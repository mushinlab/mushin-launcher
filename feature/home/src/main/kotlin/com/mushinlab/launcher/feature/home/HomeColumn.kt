package com.mushinlab.launcher.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mushinlab.launcher.core.model.HomeListOffset
import com.mushinlab.launcher.core.model.SwipeDirection
import com.mushinlab.launcher.core.ui.AppIcon
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.GlyphButton
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.core.ui.Motion
import com.mushinlab.launcher.core.ui.MushinType
import com.mushinlab.launcher.core.ui.SingleLineText
import com.mushinlab.launcher.core.ui.SpaceBackdrop
import com.mushinlab.launcher.core.ui.SwipeMarks
import com.mushinlab.launcher.core.ui.pressFeedback
import com.mushinlab.launcher.core.ui.pressable
import com.mushinlab.launcher.feature.home.gesture.HomeGestureDetector
import com.mushinlab.launcher.feature.home.gesture.RowRegistry
import com.mushinlab.launcher.feature.home.gesture.StartZone

@Composable
internal fun HomeColumn(
    state: HomeUiState,
    minute: State<Long>,
    registry: RowRegistry,
    gestures: HomeGestureHandler,
    actions: State<HomeActions>,
    editing: Boolean,
    hasBackground: Boolean,
    widgets: WidgetContent,
) {
    val colors = LocalMushinColors.current
    val textStyle = MushinType.style(state.textSize.sp.sp, colors.textPrimary)
    val rowHeight = rememberRowHeight(textStyle)
    val rowAlpha = state.backgroundRowAlpha
    val rowColor: (Int) -> Color = remember(colors, hasBackground, rowAlpha) {
        { colors.row(overImage = hasBackground, alpha = rowAlpha) }
    }
    val placement = rememberListPlacement(state, rowHeight)
    val arrange = remember(editing) { WidgetArrange() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val panelWidth = maxWidth
        val listSpace = maxHeight - HomeDimens.barHeight - HomeDimens.barGap
        val listCapacity = (listSpace / rowHeight).toInt().coerceAtLeast(state.rows.size)
        Layout(
            content = {
                HomeHeader(state, registry, actions, editing, arrange) {
                    HomeWidgetPanel(
                        state.widgetPanels.top,
                        panelWidth,
                        editing,
                        registry,
                        remember(actions) {
                            PanelEdits(
                                onAdd = { actions.value.onAddWidget(it) },
                                onPlace = { id, cell -> actions.value.onPlaceWidget(id, cell) },
                                onRemove = { actions.value.onRemoveWidget(it) },
                                onEditClock = { actions.value.onEditClock() },
                            )
                        },
                        PanelSlots(widgets) { tileEditing ->
                            HomeClock(state, minute, registry, gestures, tileEditing)
                        },
                        arrange,
                    )
                }
                HomeFavorites(
                    state,
                    RowStyle(textStyle, rowHeight, rowColor),
                    registry,
                    gestures,
                    actions,
                    ListEditing(editing, gestures.handle.active),
                    listCapacity,
                    hidden = arrange.preview != null,
                )
                Column(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(HomeDimens.barGap))
                    Column(Modifier.fillMaxWidth().background(colors.background.copy(alpha = BAR_PANEL_ALPHA))) {
                        HomeBar(state, editing, registry, actions.value)
                        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
            measurePolicy = remember(placement, gestures.handle) { homeColumnPolicy(placement, gestures.handle) },
        )
    }
}

@Composable
private fun HomeFavorites(
    state: HomeUiState,
    style: RowStyle,
    registry: RowRegistry,
    gestures: HomeGestureHandler,
    actions: State<HomeActions>,
    editing: ListEditing,
    capacity: Int,
    hidden: Boolean,
) {
    val alpha by animateFloatAsState(if (hidden) HIDDEN_LIST_ALPHA else 1f, tween(Motion.TRANSITION_MS), label = "list")
    Column(Modifier.fillMaxWidth().alpha(alpha).testTag("home_favorites")) {
        ListHandle(active = gestures.handle.active, visible = editing.editing, onBounds = registry.handle::set)
        FavoritesList(
            state,
            registry,
            style,
            { gestures.pressedRow },
            editing,
            actions,
            Modifier.weight(1f).fillMaxWidth(),
            capacity,
        ) { actions.value.onCapacityChanged(it) }
    }
}

@Composable
private fun HomeHeader(
    state: HomeUiState,
    registry: RowRegistry,
    actions: State<HomeActions>,
    editing: Boolean,
    arrange: WidgetArrange,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth().zIndex(if (editing) 1f else 0f)) {
        Spacer(Modifier.height(WindowInsets.statusBars.asPaddingValues().calculateTopPadding()))
        WidgetSlot(state, registry, actions, editing, arrange)
        if (state.roleMissing) {
            RoleCard(registry, onClick = { actions.value.onRequestRole() })
        }
        content()
        Spacer(Modifier.height(HomeDimens.listGap - HANDLE_HEIGHT))
    }
}

@Composable
private fun WidgetSlot(
    state: HomeUiState,
    registry: RowRegistry,
    actions: State<HomeActions>,
    editing: Boolean,
    arrange: WidgetArrange,
) {
    Box(Modifier.fillMaxWidth().height(HomeDimens.topGap), contentAlignment = Alignment.Center) {
        if (editing && !arrange.moving) {
            AddWidgetButton(state.widgetPanels.top, registry) { actions.value.onAddWidget(it) }
        }
        AnimatedVisibility(
            visible = editing && arrange.moving,
            enter = fadeIn(tween(Motion.TRANSITION_MS)),
            exit = fadeOut(tween(Motion.TRANSITION_MS)),
        ) {
            WidgetTrash(arrange.overTrash) { arrange.trashBottom = it }
        }
    }
}

@Composable
private fun HomeClock(
    state: HomeUiState,
    minute: State<Long>,
    registry: RowRegistry,
    gestures: HomeGestureHandler,
    editing: Boolean,
) {
    DisposableEffect(editing) { onDispose { registry.clock.set(null) } }
    ClockTile(
        minute = minute,
        format = state.clockFormat,
        size = state.clockSize,
        showDate = state.showDate,
        ink = state.clockInk,
        pressed = gestures.pressedClock,
        onBounds = { if (!editing) registry.clock.set(it) },
    )
}

@Composable
private fun rememberListPlacement(state: HomeUiState, rowHeight: Dp): ListPlacement = with(LocalDensity.current) {
    ListPlacement(
        savedOffsetPx = state.homeListOffset?.dp?.toPx(),
        clockGapPx = HomeDimens.listGap.toPx(),
        rowHeightPx = rowHeight.toPx(),
        maxOffsetPx = HomeListOffset.MAX_DP.dp.toPx(),
        handleHeightPx = (HANDLE_HEIGHT + HANDLE_LIST_GAP).roundToPx(),
    )
}

private const val BAR_PANEL_ALPHA = 0.5f
private const val HIDDEN_LIST_ALPHA = 0.04f
