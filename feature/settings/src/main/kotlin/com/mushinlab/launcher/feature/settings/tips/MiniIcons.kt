package com.mushinlab.launcher.feature.settings.tips

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.vectorResource
import com.mushinlab.launcher.core.ui.Glyph

@Immutable
internal class MiniIcons(private val painters: Map<Glyph, Painter>) {
    fun painter(glyph: Glyph): Painter = painters.getValue(glyph)
}

@Composable
internal fun rememberMiniIcons(): MiniIcons {
    val painters = MiniGlyphSet.associateWith { rememberVectorPainter(ImageVector.vectorResource(it.res)) }
    return remember(painters) { MiniIcons(painters) }
}

internal fun DrawScope.icon(
    icons: MiniIcons,
    glyph: Glyph,
    center: Offset,
    color: Color,
    alpha: Float = 1f,
    size: Float = ICON_SIZE,
) {
    if (alpha <= 0f) return
    val factor = sceneFactor(this.size)
    translate(center.x - size / 2, center.y - size / 2) {
        scale(1f / factor, pivot = Offset.Zero) {
            with(icons.painter(glyph)) {
                draw(Size(size * factor, size * factor), alpha.coerceAtMost(1f), ColorFilter.tint(color))
            }
        }
    }
}

private val MiniGlyphSet = listOf(
    Glyph.ADD,
    Glyph.BACK,
    Glyph.CHECK,
    Glyph.DELETE,
    Glyph.DRAG,
    Glyph.EDIT,
    Glyph.FOLDER_ADD,
    Glyph.IMAGE,
    Glyph.MOTION,
    Glyph.PALETTE,
    Glyph.SETTINGS,
    Glyph.TEXT,
)

private const val ICON_SIZE = 12f
