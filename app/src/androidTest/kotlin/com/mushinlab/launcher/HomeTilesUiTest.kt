package com.mushinlab.launcher

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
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
}
