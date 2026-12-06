package com.mushinlab.launcher

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.core.model.CropRect
import com.mushinlab.launcher.core.model.HostedWidget
import com.mushinlab.launcher.core.ui.MushinColors
import com.mushinlab.launcher.feature.settings.SettingsRoute
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackgroundUiTest : LauncherUiTestBase() {
    @After
    fun removeBackground() = runBlocking {
        container.backgrounds.delete(normalId)
        container.looks.setBackgroundLook(normalId, brightness = 0f, blur = 0f)
    }

    private fun seedRedBackground() {
        val bitmap = Bitmap.createBitmap(SEED_WIDTH, SEED_HEIGHT, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.RED)
        }
        val region = CropRect(0f, 0f, SEED_WIDTH.toFloat(), SEED_HEIGHT.toFloat())
        assertThat(container.backgrounds.save(normalId, bitmap, region, SEED_WIDTH, SEED_HEIGHT)).isTrue()
    }

    private fun normalSpace() = container.spaces.spaces.value.first { it.id == normalId }

    private fun openEditor() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.BackgroundEditor(normalId)) }
        rule.waitUntil(5_000) {
            runCatching { rule.onNodeWithTag("background_preview_image").assertIsDisplayed() }.isSuccess
        }
    }

    private fun assertRowOverRed(tag: String, tile: ComposeColor, alpha: Float = DEFAULT_ROW_ALPHA) {
        val image = rule.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
        val pixel = image.getPixel(
            (TILE_INSIDE * rule.activity.resources.displayMetrics.density).roundToInt(),
            image.height / 2,
        )
        val expected = tile.toArgb()
        fun blend(row: Int, under: Int) = (row * alpha + under * (1 - alpha)).roundToInt()
        assertThat(abs(Color.red(pixel) - blend(Color.red(expected), 255))).isAtMost(TOLERANCE)
        assertThat(abs(Color.green(pixel) - blend(Color.green(expected), 0))).isAtMost(TOLERANCE)
        assertThat(abs(Color.blue(pixel) - blend(Color.blue(expected), 0))).isAtMost(TOLERANCE)
    }

    @Test
    fun everyHomeRowHasItsTileOverTheImage() {
        rule.onNodeWithTag("home_background").assertDoesNotExist()
        seedRedBackground()
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithTag("home_background").assertIsDisplayed() }.isSuccess }
        rule.waitForIdle()
        val colors = MushinColors.from(normalSpace().palette)
        assertRowOverRed("row_0", colors.keyBackground)
        assertRowOverRed("row_1", colors.keyBackground)
        assertRowOverRed("row_2", colors.keyBackground)
        rule.onNodeWithTag("home_add").assertDoesNotExist()
        rule.onNodeWithTag("home_edit").performClick()
        rule.onNodeWithTag("home_add").assertIsDisplayed()
        assertRowOverRed("home_add", colors.keyBackground)
    }

    @Test
    fun iconsOnHomeTilesHaveNoHaloOverTheImage() {
        seedRedBackground()
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithTag("home_background").assertIsDisplayed() }.isSuccess }
        rule.onNodeWithTag("home_edit").performClick()
        rule.onNodeWithTag("home_add_app").assertIsDisplayed()
        rule.waitForIdle()
        val image = rule.onNodeWithTag("home_add_app").captureToImage().asAndroidBitmap()
        val dp = rule.activity.resources.displayMetrics.density
        val tile = image.getPixel((2 * dp).roundToInt(), (2 * dp).roundToInt())
        val nearStroke = image.getPixel(
            (image.width / 2 - HALO_PROBE * dp).roundToInt(),
            (image.height / 2 - HALO_PROBE * dp).roundToInt(),
        )
        assertThat(abs(Color.red(nearStroke) - Color.red(tile))).isAtMost(TOLERANCE)
        assertThat(abs(Color.green(nearStroke) - Color.green(tile))).isAtMost(TOLERANCE)
        assertThat(abs(Color.blue(nearStroke) - Color.blue(tile))).isAtMost(TOLERANCE)
    }

    @Test
    fun AC_83_1_theDoneCheckInEditModeHasNoHaloOverTheImage() {
        seedRedBackground()
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithTag("home_background").assertIsDisplayed() }.isSuccess }
        rule.onNodeWithTag("home_edit").performClick()
        rule.waitForIdle()
        val image = rule.onNodeWithTag("home_edit").captureToImage().asAndroidBitmap()
        val dp = rule.activity.resources.displayMetrics.density
        val corner = image.getPixel((2 * dp).roundToInt(), (2 * dp).roundToInt())
        val nearStroke = image.getPixel(
            (image.width / 2 - HALO_PROBE * dp).roundToInt(),
            (image.height / 2 - HALO_PROBE * dp).roundToInt(),
        )
        assertThat(distance(nearStroke, corner)).isAtMost(TOLERANCE)
    }

    @Test
    fun AC_83_4_draggingAWidgetShowsBareGridDotsAndAlmostHidesTheList() {
        runBlocking { container.looks.setBackgroundLook(normalId, brightness = 0f, blur = 0f, rowAlpha = 1f) }
        seedRedBackground()
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithTag("home_background").assertIsDisplayed() }.isSuccess }
        rule.onNodeWithTag("home_edit").performClick()
        rule.waitForIdle()
        val dp = rule.activity.resources.displayMetrics.density
        val home = rule.onNodeWithTag("home").fetchSemanticsNode().boundsInRoot
        val row = rule.onNodeWithTag("row_2").fetchSemanticsNode().boundsInRoot
        fun pixel(image: Bitmap, x: Float, y: Float) =
            image.getPixel((x - home.left).roundToInt(), (y - home.top).roundToInt())
        fun rowContrast(image: Bitmap) =
            distance(pixel(image, row.left + 20 * dp, row.center.y), pixel(image, row.left + 4 * dp, row.center.y))
        val shown = rowContrast(rule.onNodeWithTag("home").captureToImage().asAndroidBitmap())
        val clock = rule.onNodeWithTag("widget_${HostedWidget.CLOCK_ID}")
        clock.performTouchInput {
            down(Offset(width * 0.2f, centerY))
            moveBy(Offset(0f, viewConfiguration.touchSlop + 2f))
        }
        rule.waitForIdle()
        val spare = rule.onNodeWithTag("widget_spare_rows").fetchSemanticsNode().boundsInRoot
        val image = rule.onNodeWithTag("home").captureToImage().asAndroidBitmap()
        assertThat(rowContrast(image)).isLessThan(shown / 10)
        val underGrid = pixel(image, spare.left + 2 * dp, spare.bottom - 2 * dp)
        val bare = pixel(image, home.left + 2 * dp, spare.bottom - 2 * dp)
        assertThat(distance(underGrid, bare)).isAtMost(BARE_TOLERANCE)
        clock.performTouchInput { cancel() }
    }

    private fun distance(a: Int, b: Int): Int =
        abs(Color.red(a) - Color.red(b)) + abs(Color.green(a) - Color.green(b)) + abs(Color.blue(a) - Color.blue(b))

    @Test
    fun homeRowsFollowTheRowOpacityOfTheSpace() {
        runBlocking { container.looks.setBackgroundLook(normalId, brightness = 0f, blur = 0f, rowAlpha = 0.5f) }
        seedRedBackground()
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithTag("home_background").assertIsDisplayed() }.isSuccess }
        rule.waitForIdle()
        val colors = MushinColors.from(normalSpace().palette)
        assertRowOverRed("row_0", colors.keyBackground, alpha = 0.5f)
        assertRowOverRed("row_1", colors.keyBackground, alpha = 0.5f)
        rule.onNodeWithTag("home_edit").performClick()
        rule.onNodeWithTag("home_add").assertIsDisplayed()
        assertRowOverRed("home_add", colors.keyBackground, alpha = 0.5f)
    }

    @Test
    fun spaceEditorNoLongerHasTheBackgroundSection() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.SpaceEditor(normalId)) }
        rule.onNodeWithTag("env_delete").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("space_background_change").assertDoesNotExist()
    }

    @Test
    fun editModeBackgroundButtonOpensTheEditorOfTheCurrentSpace() {
        seedRedBackground()
        rule.waitUntil(5_000) { normalId in container.backgrounds.versions.value }
        rule.onNodeWithTag("home_edit").performClick()
        rule.onNodeWithTag("home_edit_background").performClick()
        val navigator = rule.activity.launcher.navigator
        rule.waitUntil(5_000) { navigator.settings.top == SettingsRoute.BackgroundEditor(normalId) }
        rule.onNodeWithTag("background_remove").assertIsDisplayed()
        rule.onNodeWithTag("background_save").assertIsDisplayed()
        rule.onNodeWithTag("background_cancel").performClick()
        rule.waitUntil(5_000) { !navigator.settings.isOpen }
        assertThat(navigator.homeEditing).isTrue()
    }

    @Test
    fun withoutAnImageTheBackgroundButtonOpensThePresetsAndAPresetGoesToTheEditor() {
        val navigator = rule.activity.launcher.navigator
        rule.onNodeWithTag("home_edit").performClick()
        rule.onNodeWithTag("home_edit_background").performClick()
        rule.waitUntil(5_000) { navigator.settings.top == SettingsRoute.BackgroundPicker(normalId) }
        listOf("folder_PLAIN", "folder_JAPANESE", "folder_COSMOS", "folder_gallery").forEach {
            rule.onNodeWithTag(it).performScrollTo().assertIsDisplayed()
        }
        rule.onNodeWithTag("folder_JAPANESE").performClick()
        rule.onNodeWithTag("preset_JAPANESE_9").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("preset_JAPANESE_0").performScrollTo().performClick()
        rule.waitUntil(5_000) { navigator.settings.routes == listOf(SettingsRoute.BackgroundEditor(normalId)) }
        rule.waitUntil(5_000) {
            runCatching { rule.onNodeWithTag("background_preview_image").assertIsDisplayed() }.isSuccess
        }
        rule.onNodeWithTag("background_replace").assertIsDisplayed()
        rule.onNodeWithTag("background_save").performClick()
        rule.waitUntil(5_000) { normalId in container.backgrounds.versions.value && !navigator.settings.isOpen }
    }

    @Test
    fun replaceImageOpensThePresetsAndASolidColourReplacesTheImage() {
        seedRedBackground()
        rule.waitUntil(5_000) { normalId in container.backgrounds.versions.value }
        openEditor()
        rule.onNodeWithTag("background_replace").performClick()
        val navigator = rule.activity.launcher.navigator
        rule.waitUntil(5_000) { navigator.settings.top == SettingsRoute.BackgroundPicker(normalId) }
        rule.onNodeWithTag("folder_PLAIN").performClick()
        rule.onNodeWithTag("preset_PLAIN_7").performScrollTo().performClick()
        rule.waitUntil(5_000) { navigator.settings.routes == listOf(SettingsRoute.BackgroundEditor(normalId)) }
        rule.onNodeWithTag("background_save").performClick()
        rule.waitUntil(5_000) { !navigator.settings.isOpen }
    }

    @Test
    fun editorShowsTheMockHomeAndSavesTheLook() {
        seedRedBackground()
        rule.waitUntil(5_000) { normalId in container.backgrounds.versions.value }
        openEditor()
        rule.onNodeWithTag("background_mock_clock").assertIsDisplayed()
        repeat(5) { rule.onNodeWithTag("background_mock_row_$it").assertIsDisplayed() }
        rule.onNodeWithTag("background_brightness").assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(-0.5f) }
        rule.onNodeWithTag("background_blur").assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(0.25f) }
        rule.onNodeWithTag("background_row_alpha").assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
        rule.onNodeWithTag("background_save").performClick()
        rule.waitUntil(5_000) {
            normalSpace().let {
                abs(it.backgroundBrightness + 0.5f) < 0.01f &&
                    abs(it.backgroundBlur - 0.25f) < 0.01f &&
                    abs(it.backgroundRowAlpha - 0.5f) < 0.01f
            }
        }
        rule.onNodeWithTag("background_editor").assertDoesNotExist()
        assertThat(normalSpace().id in container.backgrounds.versions.value).isTrue()
    }

    @Test
    fun cancelLeavesTheLookUnchanged() {
        seedRedBackground()
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.BackgroundEditor(normalId)) }
        rule.waitUntil(5_000) {
            runCatching { rule.onNodeWithTag("background_preview_image").assertIsDisplayed() }.isSuccess
        }
        rule.onNodeWithTag("background_brightness").performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
        rule.onNodeWithTag("background_row_alpha").performSemanticsAction(SemanticsActions.SetProgress) { it(0.3f) }
        rule.onNodeWithTag("background_cancel").performClick()
        rule.onNodeWithTag("background_editor").assertDoesNotExist()
        rule.waitForIdle()
        assertThat(normalSpace().backgroundBrightness).isEqualTo(0f)
        assertThat(normalSpace().backgroundRowAlpha).isEqualTo(DEFAULT_ROW_ALPHA)
    }

    @Test
    fun removeDeletesTheImageAndResetsTheLook() {
        seedRedBackground()
        runBlocking { container.looks.setBackgroundLook(normalId, brightness = 0.3f, blur = 0.3f, rowAlpha = 0.4f) }
        rule.waitUntil(5_000) { normalId in container.backgrounds.versions.value }
        openEditor()
        rule.onNodeWithTag("background_remove").performClick()
        assertThat(normalId in container.backgrounds.versions.value).isTrue()
        rule.onNodeWithTag("dialog_button_1").performClick()
        rule.waitUntil(5_000) {
            normalId !in container.backgrounds.versions.value &&
                normalSpace().backgroundBrightness == 0f &&
                normalSpace().backgroundBlur == 0f &&
                normalSpace().backgroundRowAlpha == DEFAULT_ROW_ALPHA
        }
        rule.onNodeWithTag("background_editor").assertDoesNotExist()
        rule.onNodeWithTag("home_background").assertDoesNotExist()
    }

    @Test
    fun AC_78_1_aNewBackgroundFadesInGentlyOverEightHundredMilliseconds() {
        fun centre(): Int {
            val image = rule.onNodeWithTag("home").captureToImage().asAndroidBitmap()
            return image.getPixel(image.width / 2, image.height * 4 / 5)
        }
        rule.waitUntil(5_000) { rule.activity.launcher.background.value == null }
        rule.mainClock.autoAdvance = false
        try {
            seedRedBackground()
            var frames = 0
            while (rule.activity.launcher.background.value == null && frames < WAIT_FRAMES) {
                Thread.sleep(FRAME_MS)
                rule.mainClock.advanceTimeByFrame()
                frames++
            }
            repeat(2) { rule.mainClock.advanceTimeByFrame() }
            val early = centre()
            rule.mainClock.advanceTimeBy(QUARTER_FADE_MS)
            val quarter = centre()
            rule.mainClock.advanceTimeBy(FADE_DONE_MS)
            val settled = centre()
            assertThat(Color.red(early)).isLessThan(HALF)
            assertThat(Color.red(quarter)).isLessThan(GENTLE)
            assertThat(Color.red(settled)).isGreaterThan(255 - TOLERANCE)
            assertThat(Color.green(settled)).isLessThan(TOLERANCE)
        } finally {
            rule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun AC_62_1_clockInkChangesTogetherWithTheFadingBackground() {
        fun brightest(): Int {
            val image = rule.onNodeWithTag("clock_block").captureToImage().asAndroidBitmap()
            var best = 0
            for (x in 0 until image.width) {
                for (y in 0 until image.height) best = maxOf(best, Color.green(image.getPixel(x, y)))
            }
            return best
        }
        assertThat(brightest()).isGreaterThan(255 - TOLERANCE * 4)
        rule.mainClock.autoAdvance = false
        try {
            seedRedBackground()
            awaitBackground()
            repeat(2) { rule.mainClock.advanceTimeByFrame() }
            val early = brightest()
            rule.mainClock.advanceTimeBy(FADE_DONE_MS)
            val settled = brightest()
            assertThat(early).isGreaterThan(HALF)
            assertThat(settled).isLessThan(HALF)
        } finally {
            rule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun AC_62_2_settingsFromSearchFadeInOverTheSearchWithoutShowingHome() {
        seedRedBackground()
        rule.waitUntil(5_000) { rule.activity.launcher.background.value != null }
        rule.waitForIdle()
        openSearch()
        rule.waitForIdle()
        fun reddest(): Int {
            val image = rule.onRoot().captureToImage().asAndroidBitmap()
            var red = 0
            for (x in 0 until image.width step SAMPLE_STEP) {
                for (y in 0 until image.height step SAMPLE_STEP) {
                    val pixel = image.getPixel(x, y)
                    red = maxOf(red, Color.red(pixel) - Color.green(pixel))
                }
            }
            return red
        }
        assertThat(reddest()).isLessThan(TOLERANCE * 2)
        rule.mainClock.autoAdvance = false
        try {
            rule.onNodeWithTag("search_settings").performClick()
            repeat(MID_FRAMES) {
                rule.mainClock.advanceTimeByFrame()
                assertThat(reddest()).isLessThan(TOLERANCE * 2)
            }
        } finally {
            rule.mainClock.autoAdvance = true
        }
        rule.onNodeWithTag("settings").assertIsDisplayed()
    }

    private fun awaitBackground() {
        var frames = 0
        while (rule.activity.launcher.background.value == null && frames < WAIT_FRAMES) {
            Thread.sleep(FRAME_MS)
            rule.mainClock.advanceTimeByFrame()
            frames++
        }
    }

    private companion object {
        const val SEED_WIDTH = 108
        const val SEED_HEIGHT = 240
        const val DEFAULT_ROW_ALPHA = 0.9f
        const val TOLERANCE = 12
        const val TILE_INSIDE = 20f
        const val HALO_PROBE = 2.5f
        const val BARE_TOLERANCE = 48
        const val WAIT_FRAMES = 300
        const val FRAME_MS = 16L
        const val FADE_DONE_MS = 1_000L
        const val QUARTER_FADE_MS = 200L
        const val GENTLE = 90
        const val HALF = 128
        const val SAMPLE_STEP = 24
        const val MID_FRAMES = 12
    }
}
