package com.mushinlab.launcher.feature.home

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

internal fun Modifier.homeTile(color: Color, index: Int, count: Int): Modifier = drawWithContent {
    val inset = Offset(TILE_MARGIN.toPx(), TILE_GAP.toPx() / 2)
    val top = if (index == 0) GROUP_RADIUS else JOIN_RADIUS
    val bottom = if (index == count - 1) GROUP_RADIUS else JOIN_RADIUS
    val tile = Size(size.width - inset.x * 2, size.height - inset.y * 2)
    val outline = RoundedCornerShape(top, top, bottom, bottom).createOutline(tile, layoutDirection, this)
    val path = Path().apply {
        addOutline(outline)
        translate(inset)
    }
    drawPath(path, color)
    clipPath(path) { this@drawWithContent.drawContent() }
}

internal val TILE_MARGIN = 12.dp
internal val TILE_LABEL_PADDING = 28.dp
private val TILE_GAP = 4.dp
private val GROUP_RADIUS = 20.dp
private val JOIN_RADIUS = 6.dp
