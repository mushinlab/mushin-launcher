package com.mushinlab.launcher.feature.settings

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs

internal class TileGroup {
    private val tiles = mutableSetOf<TileNode>()

    fun add(tile: TileNode) {
        tiles += tile
        refresh()
    }

    fun remove(tile: TileNode) {
        tiles -= tile
        refresh()
    }

    fun refresh() {
        tiles.filter { it.isAttached }.forEach { it.invalidateDraw() }
    }

    fun neighbours(tile: TileNode, reach: Float): Pair<Boolean, Boolean> {
        val own = tile.coordinates?.takeIf { it.isAttached } ?: return ALONE
        val root = own.findRootCoordinates()
        var above = false
        var below = false
        tiles.forEach { other ->
            val coordinates = other.coordinates
            if (other === tile || coordinates == null || !coordinates.isAttached) return@forEach
            if (coordinates.findRootCoordinates() !== root) return@forEach
            val offset = own.localPositionOf(coordinates, Offset.Zero)
            if (abs(offset.x) > 1f || abs(coordinates.size.width - own.size.width) > 1) return@forEach
            if (-(offset.y + coordinates.size.height) in -1f..reach) above = true
            if (offset.y - own.size.height in -1f..reach) below = true
        }
        return above to below
    }

    private companion object {
        val ALONE = false to false
    }
}

internal val LocalTileGroup = staticCompositionLocalOf<TileGroup?> { null }

internal fun Modifier.tile(group: TileGroup?, color: Color): Modifier = this then TileElement(group, color)

private data class TileElement(val group: TileGroup?, val color: Color) : ModifierNodeElement<TileNode>() {
    override fun create() = TileNode(group, color)

    override fun update(node: TileNode) = node.update(group, color)
}

internal class TileNode(private var group: TileGroup?, private var color: Color) :
    Modifier.Node(),
    DrawModifierNode,
    LayoutAwareModifierNode {
    var coordinates: LayoutCoordinates? = null
        private set

    fun update(group: TileGroup?, color: Color) {
        if (group !== this.group) {
            this.group?.remove(this)
            this.group = group
            if (isAttached) group?.add(this)
        }
        this.color = color
        invalidateDraw()
    }

    override fun onAttach() {
        group?.add(this)
    }

    override fun onDetach() {
        group?.remove(this)
        coordinates = null
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        this.coordinates = coordinates
        group?.refresh()
    }

    override fun onRemeasured(size: IntSize) {
        group?.refresh()
    }

    override fun ContentDrawScope.draw() {
        val (above, below) = group?.neighbours(this@TileNode, CARD_GAP.toPx() + 1f) ?: (false to false)
        val top = if (above) CARD_RADIUS else GROUP_RADIUS
        val bottom = if (below) CARD_RADIUS else GROUP_RADIUS
        val outline = RoundedCornerShape(top, top, bottom, bottom).createOutline(size, layoutDirection, this)
        drawOutline(outline, color)
        clipPath(Path().apply { addOutline(outline) }) { this@draw.drawContent() }
    }
}

internal val GROUP_RADIUS = 20.dp
