package com.mushinlab.launcher.feature.settings.tips

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import com.mushinlab.launcher.core.ui.MushinColors

internal object MiniKeyboard {
    fun key(top: Float, row: Int, column: Int) = Offset(
        rowLeft(row) + KEY_STEP * column + KEY_STEP / 2,
        top + KEYS_TOP + KEY_ROW * row + (KEY_ROW - KEY_GAP) / 2,
    )

    internal fun rowLeft(row: Int): Float {
        val start = (Scene.WIDTH - KEY_STEP * FULL_ROW) / 2
        return when (row) {
            1 -> start + KEY_STEP / 2
            2 -> start + KEY_STEP * WIDE_KEY
            else -> start
        }
    }
}

internal fun DrawScope.miniKeyboard(colors: MushinColors, top: Float, query: TextLayoutResult? = null) {
    drawRect(colors.background, Offset(0f, top), Size(Scene.WIDTH, Scene.HEIGHT - top))
    val caret = Scene.MARGIN + (query?.size?.width ?: 0)
    if (query != null) text(query, colors.textPrimary, Offset(Scene.MARGIN, top + QUERY_TOP))
    drawLine(
        colors.accent,
        Offset(caret, top + CARET_TOP),
        Offset(caret, top + CARET_TOP + CARET_HEIGHT),
        strokeWidth = 1f,
    )
    val start = MiniKeyboard.rowLeft(0)
    drawLine(
        colors.divider,
        Offset(start, top + KEYS_TOP - DIVIDER_GAP),
        Offset(Scene.WIDTH - start, top + KEYS_TOP - DIVIDER_GAP),
        strokeWidth = DIVIDER_WIDTH,
    )
    LetterCounts.forEachIndexed { row, count ->
        repeat(count) { column -> key(colors, top, row, MiniKeyboard.rowLeft(row) + KEY_STEP * column, 1f) }
    }
    key(colors, top, 2, start, WIDE_KEY)
    key(colors, top, 2, Scene.WIDTH - start - KEY_STEP * WIDE_KEY, WIDE_KEY)
    key(colors, top, BOTTOM_ROW, start, WIDE_KEY)
    key(colors, top, BOTTOM_ROW, start + KEY_STEP * WIDE_KEY, FULL_ROW - WIDE_KEY)
}

private fun DrawScope.key(colors: MushinColors, top: Float, row: Int, left: Float, span: Float) {
    drawRoundRect(
        colors.keyBackground,
        Offset(left + KEY_GAP / 2, top + KEYS_TOP + KEY_ROW * row),
        Size(KEY_STEP * span - KEY_GAP, KEY_ROW - KEY_GAP),
        CornerRadius(KEY_CORNER),
    )
}

private val LetterCounts = listOf(10, 9, 7)
private const val FULL_ROW = 10f
private const val WIDE_KEY = 1.5f
private const val BOTTOM_ROW = 3
private const val QUERY_TOP = 7f
private const val CARET_TOP = 8f
private const val CARET_HEIGHT = 12f
private const val DIVIDER_GAP = 3f
private const val DIVIDER_WIDTH = 0.6f
private const val KEYS_TOP = 26f
private const val KEY_ROW = 22f
private const val KEY_STEP = 17f
private const val KEY_GAP = 2f
private const val KEY_CORNER = 3f
