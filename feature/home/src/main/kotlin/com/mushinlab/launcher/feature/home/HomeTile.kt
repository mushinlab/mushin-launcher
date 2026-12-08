package com.mushinlab.launcher.feature.home

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal fun Modifier.homeTile(color: Color, index: Int, count: Int, trim: Float = 0f): Modifier = drawWithContent {
    val inset = Offset(TILE_MARGIN.toPx(), TILE_GAP.toPx() / 2)
    val top = tileRadius(index == 0)
    val bottom = tileRadius(index == count - 1)
    val topRight = if (trim > 0f) JOIN_RADIUS else top
    val bottomRight = if (trim > 0f) JOIN_RADIUS else bottom
    val tile = Size(size.width - inset.x * 2 - trim, size.height - inset.y * 2)
    val outline = AbsoluteRoundedCornerShape(
        top,
        topRight,
        bottomRight,
        bottom,
    ).createOutline(tile, layoutDirection, this)
    val path = Path().apply {
        addOutline(outline)
        translate(inset)
    }
    drawPath(path, color)
    clipPath(path) { this@drawWithContent.drawContent() }
}

internal fun tileRadius(outer: Boolean): Dp = if (outer) GROUP_RADIUS else JOIN_RADIUS

internal val TILE_MARGIN = 12.dp
internal val TILE_LABEL_PADDING = 28.dp
internal val TILE_GAP = 4.dp
internal val JOIN_RADIUS = 6.dp
internal val GROUP_RADIUS = 20.dp
