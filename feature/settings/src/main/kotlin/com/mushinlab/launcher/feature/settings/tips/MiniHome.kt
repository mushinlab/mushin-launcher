package com.mushinlab.launcher.feature.settings.tips

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextLayoutResult
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.MushinColors

internal object MiniHome {
    const val LIST_TOP = 100f
    const val HANDLE_ABOVE = 14f
    const val TOOL_LEFT = 14f
    const val TOOL_STEP = 21f
    const val TOOL_TEXT = 1
    const val TOOL_THEME = 2
    const val TOOL_MOTION = 3
    const val GRIP_Y = 8f
    const val TILE_MARGIN = 6f
    const val TILE_GAP = 2f
    const val ROW_INSET = 16f
    const val ROW_HANDLE_X = 16f
    const val ROW_REMOVE_X = Scene.WIDTH - 22f
    const val ROW_REVEAL = 32f
    val edit = Scene.pencil
    val settings = Offset(Scene.WIDTH - 36f, Scene.pencil.y)

    fun tool(index: Int) = Offset(TOOL_LEFT + TOOL_STEP * index, edit.y)

    fun handle(listTop: Float) = Offset(Scene.WIDTH / 2, listTop - HANDLE_ABOVE)

    fun grip(sheetTop: Float) = Offset(Scene.WIDTH / 2, sheetTop + GRIP_Y)

    fun rowHandle(centerY: Float) = Offset(ROW_HANDLE_X, centerY)

    fun rowRemove(centerY: Float) = Offset(ROW_REMOVE_X, centerY)

    fun addButton(rowTop: Float, half: Int) =
        Offset(Scene.WIDTH - if (half == 0) ADD_FOLDER_RIGHT else ADD_RIGHT, rowTop + Scene.ROW_HEIGHT / 2)
}

@Immutable
internal class MiniClock(val layout: TextLayoutResult) {
    val width = layout.size.width.toFloat()
    val height = layout.size.height + Scene.DATE_GAP + Scene.dateSize.height
}

internal fun sheetOffset(top: Float, open: Float, dragged: Float, closed: Float): Float {
    val hidden = Scene.HEIGHT - top
    return mix(hidden * (1f - open) + dragged, hidden, closed)
}

internal fun DrawScope.editBar(colors: MushinColors, icons: MiniIcons, edit: Float) {
    val tint = colors.textPrimary
    if (edit > 0f) {
        EditTools.forEachIndexed { index, glyph -> icon(icons, glyph, MiniHome.tool(index), tint, edit) }
        icon(icons, Glyph.CHECK, MiniHome.edit, colors.accent, edit)
    }
    if (edit < 1f) {
        icon(icons, Glyph.SETTINGS, MiniHome.settings, tint, 1f - edit)
        icon(icons, Glyph.EDIT, MiniHome.edit, tint, 1f - edit)
    }
}

internal fun DrawScope.homeTile(color: Color, top: Float, index: Int, count: Int, alpha: Float = 1f, trim: Float = 0f) {
    if (alpha <= 0f) return
    val upper = CornerRadius(if (index == 0) GROUP_RADIUS else JOIN_RADIUS)
    val lower = CornerRadius(if (index == count - 1) GROUP_RADIUS else JOIN_RADIUS)
    val right = MiniHome.TILE_MARGIN + trim
    val tile = RoundRect(
        left = MiniHome.TILE_MARGIN,
        top = top + MiniHome.TILE_GAP / 2,
        right = Scene.WIDTH - right,
        bottom = top + Scene.ROW_HEIGHT - MiniHome.TILE_GAP / 2,
        topLeftCornerRadius = upper,
        topRightCornerRadius = if (trim > 0f) CornerRadius(JOIN_RADIUS) else upper,
        bottomRightCornerRadius = if (trim > 0f) CornerRadius(JOIN_RADIUS) else lower,
        bottomLeftCornerRadius = lower,
    )
    drawPath(Path().apply { addRoundRect(tile) }, color, alpha = alpha)
}

internal fun DrawScope.listHandle(colors: MushinColors, center: Offset, visible: Float, active: Float) {
    if (visible <= 0f) return
    val outer = Size(HANDLE_WIDTH + HANDLE_PADDING * 2, HANDLE_THICKNESS + HANDLE_PADDING * 2)
    val outerLeft = Offset(center.x - outer.width / 2, center.y - outer.height / 2)
    drawRoundRect(colors.surface, outerLeft, outer, CornerRadius(outer.height / 2), alpha = visible)
    drawRoundRect(
        colors.textSecondary,
        outerLeft,
        outer,
        CornerRadius(outer.height / 2),
        alpha = visible * OUTLINE_ALPHA,
        style = Stroke(width = OUTLINE_WIDTH),
    )
    drawRoundRect(
        lerp(colors.textSecondary.copy(alpha = HANDLE_ALPHA), colors.accent, active),
        Offset(center.x - HANDLE_WIDTH / 2, center.y - HANDLE_THICKNESS / 2),
        Size(HANDLE_WIDTH, HANDLE_THICKNESS),
        CornerRadius(HANDLE_THICKNESS / 2),
        alpha = visible,
    )
}

internal fun DrawScope.clockCell(colors: MushinColors, clock: MiniClock, edit: Float) {
    if (edit > 0f) {
        val boxLeft = Offset(Scene.clock.x - SLOT_PAD, Scene.clock.y - SLOT_PAD)
        val box = Size(clock.width + SLOT_PAD * 2, clock.height + SLOT_PAD * 2)
        drawRoundRect(colors.accent, boxLeft, box, CornerRadius(SLOT_CORNER), alpha = edit * SLOT_FILL)
        drawRoundRect(
            colors.accent,
            boxLeft,
            box,
            CornerRadius(SLOT_CORNER),
            alpha = edit * SLOT_BORDER,
            style = Stroke(width = OUTLINE_WIDTH),
        )
    }
    clockFace(colors, clock.layout, Scene.clock)
}

internal fun DrawScope.rowControls(colors: MushinColors, icons: MiniIcons, top: Float, edit: Float) {
    if (edit <= 0f) return
    val centerY = top + Scene.ROW_HEIGHT / 2
    icon(icons, Glyph.DRAG, MiniHome.rowHandle(centerY), colors.textSecondary, edit, DRAG_SIZE)
}

internal fun DrawScope.removeStrip(colors: MushinColors, icons: MiniIcons, top: Float, swiped: Float, last: Boolean) {
    if (swiped <= 0f) return
    val width = MiniHome.ROW_REVEAL * swiped
    val tile = RoundRect(
        left = Scene.WIDTH - MiniHome.TILE_MARGIN - width + MiniHome.TILE_GAP,
        top = top + MiniHome.TILE_GAP / 2,
        right = Scene.WIDTH - MiniHome.TILE_MARGIN,
        bottom = top + Scene.ROW_HEIGHT - MiniHome.TILE_GAP / 2,
        topLeftCornerRadius = CornerRadius(JOIN_RADIUS),
        topRightCornerRadius = CornerRadius(JOIN_RADIUS),
        bottomRightCornerRadius = CornerRadius(if (last) GROUP_RADIUS else JOIN_RADIUS),
        bottomLeftCornerRadius = CornerRadius(JOIN_RADIUS),
    )
    drawPath(Path().apply { addRoundRect(tile) }, colors.danger)
    icon(icons, Glyph.DELETE, MiniHome.rowRemove(top + Scene.ROW_HEIGHT / 2), Color.White, swiped)
}

internal fun DrawScope.addRow(colors: MushinColors, icons: MiniIcons, top: Float, alpha: Float) {
    if (alpha <= 0f) return
    homeTile(colors.keyBackground, top, 0, 1, alpha)
    icon(icons, Glyph.FOLDER_ADD, MiniHome.addButton(top, 0), colors.textPrimary, alpha)
    icon(icons, Glyph.ADD, MiniHome.addButton(top, 1), colors.textPrimary, alpha)
}

internal fun DrawScope.homeSheet(
    colors: MushinColors,
    top: Float,
    offset: Float,
    title: TextLayoutResult,
    content: DrawScope.() -> Unit,
) {
    val hidden = Scene.HEIGHT - top
    if (offset >= hidden) return
    drawRect(Color.Black, size = Size(Scene.WIDTH, Scene.HEIGHT), alpha = SHEET_SCRIM * (1f - offset / hidden))
    translate(top = offset) {
        val corner = CornerRadius(SHEET_CORNER)
        val size = Size(Scene.WIDTH, hidden + SHEET_CORNER)
        drawRoundRect(colors.background, Offset(0f, top), size, corner)
        drawRoundRect(
            colors.textSecondary,
            Offset(0f, top),
            size,
            corner,
            alpha = OUTLINE_ALPHA,
            style = Stroke(width = OUTLINE_WIDTH),
        )
        val grip = MiniHome.grip(top)
        drawRoundRect(
            colors.textSecondary,
            Offset(grip.x - GRIP_WIDTH / 2, grip.y - GRIP_HEIGHT / 2),
            Size(GRIP_WIDTH, GRIP_HEIGHT),
            CornerRadius(GRIP_HEIGHT / 2),
            alpha = GRIP_ALPHA,
        )
        text(title, colors.textPrimary, Offset(Scene.MARGIN, top + SHEET_TITLE_Y))
        content()
    }
}

private val EditTools = listOf(Glyph.IMAGE, Glyph.TEXT, Glyph.PALETTE, Glyph.MOTION)
private const val GROUP_RADIUS = 10f
private const val JOIN_RADIUS = 3f
private const val DRAG_SIZE = 10f
private const val ADD_FOLDER_RIGHT = 37f
private const val ADD_RIGHT = 16f
private const val OUTLINE_ALPHA = 0.5f
private const val OUTLINE_WIDTH = 0.8f
private const val HANDLE_WIDTH = 18f
private const val HANDLE_THICKNESS = 2f
private const val HANDLE_PADDING = 3f
private const val HANDLE_ALPHA = 0.35f
private const val SLOT_PAD = 3f
private const val SLOT_CORNER = 6f
private const val SLOT_FILL = 0.08f
private const val SLOT_BORDER = 0.5f
private const val SHEET_SCRIM = 0.15f
private const val SHEET_CORNER = 8f
private const val SHEET_TITLE_Y = 16f
private const val GRIP_WIDTH = 18f
private const val GRIP_HEIGHT = 2f
private const val GRIP_ALPHA = 0.5f
