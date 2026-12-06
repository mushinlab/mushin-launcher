package com.mushinlab.launcher.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.GlyphButton
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.feature.home.gesture.RowRegistry

@Composable
internal fun EditRow(
    modifier: Modifier,
    reorder: Modifier,
    index: Int,
    count: Int,
    row: HomeRow,
    style: EditRowStyle,
    registry: RowRegistry,
    swipe: RowSwipe,
    actions: State<HomeActions>,
) {
    val rowStyle = style.row
    Box(
        modifier
            .fillMaxWidth()
            .height(rowStyle.height)
            .onGloballyPositioned { registry.update(index, it.boundsInRoot()) }
            .semantics { contentDescription = row.label }
            .testTag("row_$index"),
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .homeTile(rowStyle.color(index), index, count, swipe.offsetOf(row.key))
                .swipeToReveal(row.key, swipe)
                .then(reorder)
                .padding(horizontal = TILE_MARGIN),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.fillMaxHeight().width(REORDER_HANDLE).testTag("row_drag_$index"),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(Glyph.DRAG.res),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(LocalMushinColors.current.textSecondary),
                    modifier = Modifier.size(HANDLE_SIZE),
                )
            }
            RowLabel(
                row,
                index,
                style.layout,
                rowStyle.text,
                Modifier.weight(1f).padding(horizontal = LABEL_GAP).clearAndSetSemantics { },
            )
            row.folderId?.let { folder ->
                GlyphButton(
                    Glyph.EDIT,
                    stringResource(R.string.home_row_edit, row.label),
                    LocalMushinColors.current.textPrimary,
                    tag = "row_edit_$index",
                ) { actions.value.onEditFolder(folder) }
            }
        }
        RemoveTile(index, count, row, swipe) { actions.value.onRemoveRow(row) }
    }
}

internal class EditRowStyle(val layout: RowLayout, val row: RowStyle)

@Composable
private fun BoxScope.RemoveTile(index: Int, count: Int, row: HomeRow, swipe: RowSwipe, onRemove: () -> Unit) {
    val offset = swipe.offsetOf(row.key)
    if (offset <= 0f) return
    val density = LocalDensity.current
    val reveal = with(density) { SwipeDimens.reveal.toPx() }
    val shape =
        AbsoluteRoundedCornerShape(JOIN_RADIUS, tileRadius(index == 0), tileRadius(index == count - 1), JOIN_RADIUS)
    Box(
        Modifier
            .align(Alignment.CenterEnd)
            .fillMaxHeight()
            .width(with(density) { offset.toDp() } + TILE_MARGIN)
            .padding(start = TILE_GAP, end = TILE_MARGIN, top = TILE_GAP / 2, bottom = TILE_GAP / 2)
            .clip(shape)
            .background(LocalMushinColors.current.danger)
            .testTag("row_remove_tile_$index"),
        contentAlignment = Alignment.Center,
    ) {
        GlyphButton(
            Glyph.DELETE,
            stringResource(R.string.home_row_remove, row.label),
            Color.White,
            tag = "row_remove_$index",
            modifier = Modifier.requiredSize(CONTROL_SIZE).alpha((offset / reveal).coerceAtMost(1f)),
        ) { if (swipe.isOpen(row.key)) onRemove() }
    }
}

private val CONTROL_SIZE = 48.dp
private val HANDLE_SIZE = 20.dp
private val LABEL_GAP = 8.dp
