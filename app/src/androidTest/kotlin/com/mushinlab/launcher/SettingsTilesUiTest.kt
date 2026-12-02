package com.mushinlab.launcher

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.feature.settings.SettingsRoute
import kotlin.math.roundToInt
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsTilesUiTest : LauncherUiTestBase() {
    @Test
    fun AC_80_1_settingsRowsAreTilesWithSmallCornersWhereTheyJoin() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open() }
        rule.waitForIdle()
        val page = rule.onNodeWithTag("settings").fetchSemanticsNode().boundsInRoot
        val first = rule.onNodeWithTag("nav_spaces").fetchSemanticsNode().boundsInRoot
        val second = rule.onNodeWithTag("nav_keyboard").fetchSemanticsNode().boundsInRoot
        val image = rule.onNodeWithTag("settings").captureToImage().asAndroidBitmap()
        val inset = 2.5f * rule.activity.resources.displayMetrics.density
        fun pixel(x: Float, y: Float) = image.getPixel((x - page.left).roundToInt(), (y - page.top).roundToInt())

        val tile = pixel(first.left + inset * 4, first.center.y)
        val gap = pixel(first.center.x, (first.bottom + second.top) / 2)
        assertThat(tile).isNotEqualTo(gap)
        assertThat(pixel(second.left + inset * 4, second.center.y)).isEqualTo(tile)
        assertThat(pixel(first.left + inset, first.top + inset)).isEqualTo(gap)
        assertThat(pixel(first.left + inset, first.bottom - inset)).isEqualTo(tile)
        assertThat(pixel(second.left + inset, second.top + inset)).isEqualTo(tile)
    }

    @Test
    fun AC_80_2_dialogButtonsArePillsOnTheirOwnFill() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.System) }
        rule.onNodeWithTag("reset_app").performScrollTo().performClick()
        val fills = listOf("dialog_button_0", "dialog_button_1").map { tag ->
            val image = rule.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
            val fill = image.getPixel(image.width / 2, image.height / 10)
            assertThat(fill).isNotEqualTo(image.getPixel(0, 0))
            fill
        }
        assertThat(fills[0]).isNotEqualTo(fills[1])
        rule.onNodeWithTag("dialog_button_0").performClick()
    }
}
