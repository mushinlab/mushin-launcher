package com.mushinlab.launcher

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import kotlin.math.roundToInt
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeTilesUiTest : LauncherUiTestBase() {
    @Test
    fun AC_81_1_homeRowsAreTilesGroupedWithSmallCornersWhereTheyJoin() {
        rule.waitForIdle()
        val home = rule.onNodeWithTag("home").fetchSemanticsNode().boundsInRoot
        val first = rule.onNodeWithTag("row_0").fetchSemanticsNode().boundsInRoot
        val second = rule.onNodeWithTag("row_1").fetchSemanticsNode().boundsInRoot
        val image = rule.onNodeWithTag("home").captureToImage().asAndroidBitmap()
        val dp = rule.activity.resources.displayMetrics.density
        fun pixel(x: Float, y: Float) = image.getPixel((x - home.left).roundToInt(), (y - home.top).roundToInt())

        val tile = pixel(first.left + 20 * dp, first.center.y)
        val margin = pixel(first.left + 4 * dp, first.center.y)
        assertThat(tile).isNotEqualTo(margin)
        assertThat(pixel(second.left + 20 * dp, second.center.y)).isEqualTo(tile)
        assertThat(pixel(first.left + 14.5f * dp, first.top + 4.5f * dp)).isEqualTo(margin)
        assertThat(pixel(first.left + 14.5f * dp, first.bottom - 4.5f * dp)).isEqualTo(tile)
        assertThat(pixel(second.left + 14.5f * dp, second.top + 4.5f * dp)).isEqualTo(tile)
    }

    @Test
    fun AC_82_1_swipingARowShrinksItsTileInPlaceBesideASolidRemoveTile() {
        rule.onNodeWithTag("home_edit").performClick()
        rule.waitForIdle()
        val handle = rule.onNodeWithTag("row_drag_0").fetchSemanticsNode().boundsInRoot.left
        rule.onNodeWithTag("row_0").performTouchInput {
            down(Offset(width * 0.7f, centerY))
            moveBy(Offset(-viewConfiguration.touchSlop - 4f, 0f), 50)
            moveBy(Offset(-width * 0.25f, 0f), 100)
            moveBy(Offset(-width * 0.25f, 0f), 100)
            up()
        }
        rule.waitForIdle()
        assertThat(rule.onNodeWithTag("row_drag_0").fetchSemanticsNode().boundsInRoot.left).isWithin(1f).of(handle)
        val image = rule.onNodeWithTag("row_0").captureToImage().asAndroidBitmap()
        val dp = rule.activity.resources.displayMetrics.density
        val y = image.height / 2
        val danger = image.getPixel((image.width - 16 * dp).roundToInt(), y)
        assertThat(danger).isEqualTo(DANGER)
        val margin = image.getPixel((4 * dp).roundToInt(), y)
        assertThat(image.getPixel((image.width - (12 + 70) * dp).roundToInt(), y)).isEqualTo(margin)
        assertThat(image.getPixel((image.width - (12 + 80) * dp).roundToInt(), y)).isNotEqualTo(margin)
        rule.onNodeWithTag("row_remove_0").assertIsDisplayed()
    }

    private companion object {
        const val DANGER = 0xFFE5534B.toInt()
    }
}
