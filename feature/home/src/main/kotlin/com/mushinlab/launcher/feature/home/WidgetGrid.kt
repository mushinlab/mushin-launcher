package com.mushinlab.launcher.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mushinlab.launcher.core.model.WidgetCell
import com.mushinlab.launcher.core.ui.LocalMushinColors

@Composable
internal fun SpareRows(full: PanelGrid, shown: Dp, taken: List<WidgetCell>) {
    val cover = LocalMushinColors.current.background.copy(alpha = SPARE_ALPHA)
    Box(
        Modifier.fillMaxWidth()
            .wrapContentHeight(Alignment.Top, unbounded = true)
            .height(full.height)
            .testTag("widget_spare_rows"),
    ) {
        Box(Modifier.fillMaxWidth().padding(top = shown).height(full.height - shown).background(cover))
        GridCells(full, taken, Modifier.matchParentSize())
    }
}

@Composable
internal fun GridCells(grid: PanelGrid, taken: List<WidgetCell>, modifier: Modifier) {
    val color = LocalMushinColors.current.textSecondary.copy(alpha = GRID_ALPHA)
    Canvas(modifier.testTag("widget_grid")) {
        val width = grid.cellWidth.toPx()
        val height = grid.cellHeight.toPx()
        val gap = WIDGET_GAP.toPx()
        val dot = GRID_DOT.toPx()
        grid.rows.forEachIndexed { index, row ->
            repeat(WidgetCell.COLUMNS) { column ->
                if (taken.none { it.overlaps(WidgetCell(column, row)) }) {
                    drawCircle(
                        color,
                        dot,
                        Offset(column * (width + gap) + width / 2, index * (height + gap) + height / 2),
                    )
                }
            }
        }
    }
}

private const val GRID_ALPHA = 0.35f
private const val SPARE_ALPHA = 0.9f
private val GRID_DOT = 1.5.dp
