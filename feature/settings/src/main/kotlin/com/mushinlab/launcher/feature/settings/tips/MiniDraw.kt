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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.MushinColors
import com.mushinlab.launcher.core.ui.MushinFont
import kotlin.math.min

internal object Scene {
    const val WIDTH = 180f
    const val HEIGHT = 360f
    const val MARGIN = 12f
    const val ROW_TEXT_X = 14f
    const val CORNER = 14f
    const val HEADER_Y = 22f
    const val TITLE_X = 36f
    const val CARD_TOP = 44f
    const val CARD_HEIGHT = 26f
    const val CARD_STEP = 30f
    const val CARD_INSET = 8f
    const val ROW_HEIGHT = 24f
    const val HOME_ROWS_TOP = 84f
    const val TITLE_SIZE = 13f
    const val LABEL_SIZE = 10f
    const val SMALL_SIZE = 8f
    const val ROW_SIZE = 11f
    const val CLOCK_SIZE = 30f
    const val DATE_GAP = 4f
    val back = Offset(16f, HEADER_Y)
    val save = Offset(WIDTH - 18f, HEADER_Y)
    val pencil = Offset(WIDTH - 14f, HEIGHT - 16f)
    val rest = Offset(WIDTH * 0.66f, HEIGHT * 0.84f)
    val clock = Offset(MARGIN, 20f)
    val date = Offset(MARGIN + 1f, 58f)
    val dateSize = Size(56f, 6f)

    fun cardCenter(index: Int) = Offset(WIDTH / 2, CARD_TOP + CARD_STEP * index + CARD_HEIGHT / 2)

    fun rowCenterY(top: Float, index: Int) = top + ROW_HEIGHT * index + ROW_HEIGHT / 2
}

@Immutable
internal class MiniText(private val measurer: TextMeasurer, private val font: MushinFont) {
    fun of(
        text: String,
        size: Float,
        family: FontFamily = font.family,
        weight: FontWeight = font.weight,
        maxWidth: Float = Scene.WIDTH - Scene.MARGIN * 2,
    ): TextLayoutResult = measurer.measure(
        text,
        TextStyle(fontFamily = family, fontWeight = weight, fontSize = size.sp),
        overflow = TextOverflow.Ellipsis,
        softWrap = false,
        maxLines = 1,
        constraints = Constraints(maxWidth = maxWidth.toInt()),
        density = UnitDensity,
    )
}

private val UnitDensity = Density(1f, 1f)

internal fun sceneFactor(size: Size): Float = min(size.width / Scene.WIDTH, size.height / Scene.HEIGHT)

internal fun DrawScope.scene(colors: MushinColors, fade: Float, content: DrawScope.() -> Unit) {
    val factor = sceneFactor(size)
    val left = (size.width - Scene.WIDTH * factor) / 2
    val top = (size.height - Scene.HEIGHT * factor) / 2
    translate(left, top) {
        scale(factor, factor, pivot = Offset.Zero) {
            val frame = Path().apply {
                addRoundRect(RoundRect(0f, 0f, Scene.WIDTH, Scene.HEIGHT, CornerRadius(Scene.CORNER)))
            }
            clipPath(frame) {
                drawRect(colors.background, size = Size(Scene.WIDTH, Scene.HEIGHT))
                content()
                if (fade < 1f) drawRect(colors.background, size = Size(Scene.WIDTH, Scene.HEIGHT), alpha = 1f - fade)
            }
            drawPath(frame, colors.divider, style = Stroke(width = FRAME_STROKE))
        }
    }
}

internal fun DrawScope.text(layout: TextLayoutResult, color: Color, at: Offset, alpha: Float = 1f) {
    drawText(layout, color, at, alpha = alpha)
}

internal fun DrawScope.textCenteredY(layout: TextLayoutResult, color: Color, x: Float, centerY: Float) {
    drawText(layout, color, Offset(x, centerY - layout.size.height / 2f))
}

internal fun DrawScope.page(
    colors: MushinColors,
    icons: MiniIcons,
    offsetX: Float,
    title: TextLayoutResult,
    content: DrawScope.() -> Unit,
) {
    translate(left = offsetX) {
        drawRect(colors.background, size = Size(Scene.WIDTH, Scene.HEIGHT))
        icon(icons, Glyph.BACK, Scene.back, colors.textPrimary)
        textCenteredY(title, colors.textPrimary, Scene.TITLE_X, Scene.HEADER_Y)
        content()
    }
}

internal fun DrawScope.card(
    index: Int,
    color: Color,
    label: TextLayoutResult,
    textColor: Color,
    group: IntRange = index..index,
    next: Boolean = false,
) {
    val top = Scene.CARD_TOP + Scene.CARD_STEP * index
    val upper = CornerRadius(if (index == group.first) CARD_OUTER else CARD_JOIN)
    val lower = CornerRadius(if (index == group.last) CARD_OUTER else CARD_JOIN)
    val tile = RoundRect(
        left = Scene.CARD_INSET,
        top = top,
        right = Scene.WIDTH - Scene.CARD_INSET,
        bottom = top + Scene.CARD_HEIGHT,
        topLeftCornerRadius = upper,
        topRightCornerRadius = upper,
        bottomRightCornerRadius = lower,
        bottomLeftCornerRadius = lower,
    )
    drawPath(Path().apply { addRoundRect(tile) }, color)
    textCenteredY(label, textColor, Scene.CARD_INSET * 2, top + Scene.CARD_HEIGHT / 2)
    if (next) {
        val center = Offset(Scene.WIDTH - Scene.CARD_INSET * 2 - CHEVRON, top + Scene.CARD_HEIGHT / 2)
        val chevron = Path().apply {
            moveTo(center.x - CHEVRON / 2, center.y - CHEVRON)
            lineTo(center.x + CHEVRON / 2, center.y)
            lineTo(center.x - CHEVRON / 2, center.y + CHEVRON)
        }
        drawPath(chevron, textColor.copy(alpha = CHEVRON_ALPHA), style = Stroke(width = 1f))
    }
}

internal fun DrawScope.homeRows(
    colors: MushinColors,
    top: Float,
    labels: List<TextLayoutResult>,
    inset: Float = 0f,
    alphas: (Int) -> Float = { 1f },
) {
    labels.forEachIndexed { index, label ->
        val alpha = alphas(index)
        if (alpha > 0f) {
            val y = top + Scene.ROW_HEIGHT * index
            homeTile(colors.keyBackground, y, index, labels.size, alpha)
            drawText(
                label,
                colors.textPrimary,
                Offset(Scene.ROW_TEXT_X + inset, y + (Scene.ROW_HEIGHT - label.size.height) / 2),
                alpha = alpha,
            )
        }
    }
}

internal fun DrawScope.listRows(colors: MushinColors, top: Float, labels: List<TextLayoutResult>) {
    labels.forEachIndexed { index, label ->
        val y = top + Scene.ROW_HEIGHT * index
        drawText(label, colors.textPrimary, Offset(Scene.MARGIN, y + (Scene.ROW_HEIGHT - label.size.height) / 2))
    }
}

internal fun DrawScope.clockFace(colors: MushinColors, clock: TextLayoutResult, at: Offset) {
    drawText(clock, colors.textPrimary, at)
    drawRoundRect(
        colors.textSecondary,
        topLeft = Offset(at.x + 1f, at.y + clock.size.height + Scene.DATE_GAP),
        size = Scene.dateSize,
        cornerRadius = CornerRadius(Scene.dateSize.height / 2),
        alpha = DATE_ALPHA,
    )
}

private const val FRAME_STROKE = 1.5f
private const val CARD_OUTER = 8f
private const val CARD_JOIN = 3f
private const val CHEVRON = 3f
private const val CHEVRON_ALPHA = 0.6f
private const val DATE_ALPHA = 0.5f
