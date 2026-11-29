package com.mushinlab.launcher.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.mushinlab.launcher.core.model.ShapeVertex

/** Draws a simplified gesture as a polyline of [widthPx] with round joins and caps. */
fun DrawScope.drawVectors(vertices: List<ShapeVertex>, color: Color, widthPx: Float) {
    if (vertices.size < 2) return
    val path = Path().apply {
        moveTo(vertices.first().x, vertices.first().y)
        vertices.drop(1).forEach { lineTo(it.x, it.y) }
    }
    drawPath(path, color, style = Stroke(widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
