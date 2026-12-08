package com.mushinlab.launcher

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.feature.search.KeyboardDimens
import com.mushinlab.launcher.feature.search.SearchDimens
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KeyboardUiTest : LauncherUiTestBase() {
    @Test
    fun AC_08_typingOnLauncherKeyboardUpdatesQuery() {
        openSearch()
        rule.onNodeWithTag("key_c").performClick()
        rule.onNodeWithTag("key_a").performClick()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("ca")
        rule.onNodeWithTag("key_BACKSPACE").performClick()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("c")
    }

    @Test
    fun bottomRowHasResizeAndSpaceOnly() {
        openSearch()
        val resize = rule.onNodeWithTag("key_RESIZE").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val space = rule.onNodeWithTag("key_SPACE").fetchSemanticsNode().boundsInRoot
        val keyboard = rule.onNodeWithTag("keyboard").fetchSemanticsNode().boundsInRoot
        assertThat(resize.right).isLessThan(space.left)
        assertThat(keyboard.right - space.right).isLessThan(20f)
        assertThat(resize.height).isWithin(1f).of(space.height)
        rule.onNodeWithTag("key_ENTER").assertDoesNotExist()
        rule.onNodeWithTag("enter").assertDoesNotExist()
        rule.onNodeWithTag("query_clear").assertDoesNotExist()
        rule.onNodeWithTag("result_count").assertDoesNotExist()
    }

    @Test
    fun swipeDownAboveTheKeyboardClosesSearchButDrawingDownFromAKeyDoesNot() {
        openSearch()
        rule.onNodeWithTag("key_y").performTouchInput {
            down(center)
            repeat(STEPS) { i -> moveTo(center + Offset(0f, 400f * (i + 1) / STEPS)) }
            up()
        }
        rule.runOnIdle { assertThat(rule.activity.launcher.navigator.overlay).isEqualTo(Overlay.Search) }
        rule.onNodeWithTag("query_row").performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 600f, durationMillis = 200)
        }
        rule.runOnIdle { assertThat(rule.activity.launcher.navigator.overlay).isEqualTo(Overlay.None) }
    }

    @Test
    fun AC_79_2_spaceRowIsAsTallAsALetterRowAndKeyboardSitsAtTheBottomWithInnerPadding() {
        openSearch()
        val q = rule.onNodeWithTag("key_q").fetchSemanticsNode().boundsInRoot
        val space = rule.onNodeWithTag("key_SPACE").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val keyboard = rule.onNodeWithTag("keyboard").fetchSemanticsNode().boundsInRoot
        val search = rule.onNodeWithTag("search").fetchSemanticsNode().boundsInRoot
        val navBar = ViewCompat.getRootWindowInsets(rule.activity.window.decorView)
            ?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom ?: 0
        with(rule.density) {
            assertThat(space.height).isWithin(2f).of(q.height)
            assertThat(search.bottom - navBar - keyboard.bottom)
                .isWithin(2f).of((SearchDimens.paneGap + SearchDimens.panePadding).toPx())
        }
        rule.onNodeWithTag("key_s").performClick()
        rule.onNodeWithTag("key_SPACE").performClick()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("s ")
    }

    @Test
    fun drawingAcrossTheKeyboardIsDecodedAndTappingStillTypes() {
        openSearch()
        rule.onNodeWithTag("input_toggle").assertDoesNotExist()
        rule.onNodeWithTag("key_c").performClick()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("c")
        clearQuery()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("")
        drawOnKeyboard("maps")
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("maps")
        val trail = rule.onNodeWithTag("glide_trail").fetchSemanticsNode().boundsInRoot
        val keyboard = rule.onNodeWithTag("keyboard").fetchSemanticsNode().boundsInRoot
        assertThat(trail).isEqualTo(keyboard)
        clearQuery()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("")
    }

    @Test
    fun gestureLikeSeveralAppsShowsThemAllAsSuggestions() {
        val twins = runBlocking { container.catalog.apps.first().sortedBy { it.label }.take(2).map { it.key } }
        runBlocking {
            container.overrides.rename(twins[0], "Zebra One")
            container.overrides.rename(twins[1], "Zebra Two")
        }
        try {
            openSearch()
            rule.waitUntil(5_000) {
                rule.activity.launcher.navigator.search.rows.count { it.label.startsWith("Zebra") } ==
                    2
            }
            drawOnKeyboard("zebra")
            rule.onNodeWithTag("suggestion_0").assertIsDisplayed()
            rule.onNodeWithTag("suggestion_1").assertIsDisplayed()
            rule.onNodeWithTag("query", useUnmergedTree = true).assertDoesNotExist()
            assertThat(
                rule.activity.launcher.navigator.search.rows.map {
                    it.label
                },
            ).containsExactly("Zebra One", "Zebra Two")
            clearQuery()
            rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("")
            assertThat(rule.activity.launcher.navigator.search.rows.size).isGreaterThan(2)
        } finally {
            runBlocking { twins.forEach { container.overrides.rename(it, null) } }
        }
    }

    @Test
    fun keyboardWidthAndShiftMoveTheWholeInputPanel() {
        runBlocking { container.settings.update { it.copy(keyboardWidth = 0.6f, keyboardShift = 1f) } }
        openSearch()
        rule.waitForIdle()
        val pane = rule.onNodeWithTag("input_pane").fetchSemanticsNode().boundsInRoot
        val keyboard = rule.onNodeWithTag("keyboard").fetchSemanticsNode().boundsInRoot
        val results = rule.onNodeWithTag("results").fetchSemanticsNode().boundsInRoot
        assertThat(pane.width).isWithin(3f).of(results.width * 0.6f)
        assertThat(pane.right).isWithin(3f).of(results.right)
        val padding = with(rule.density) { SearchDimens.panePadding.toPx() }
        assertThat(keyboard.width).isWithin(2f).of(pane.width - padding * 2)
    }

    @Test
    fun resizeKeyShowsAnchorsAndDraggingASideAnchorNarrowsTheKeyboard() {
        openSearch()
        rule.onNodeWithTag("key_RESIZE").performClick()
        rule.onNodeWithTag("resize_overlay").assertIsDisplayed().performTouchInput {
            val inset = 10.dp.toPx()
            down(Offset(left + inset, centerY))
            repeat(STEPS) { i -> moveTo(Offset(left + inset + 200f * (i + 1) / STEPS, centerY)) }
            up()
        }
        rule.waitUntil(5_000) { container.settings.settings.value.keyboardWidth < 0.9f }
        rule.runOnIdle { assertThat(container.settings.settings.value.keyboardShift).isEqualTo(1f) }
        rule.onNodeWithTag("resize_overlay").performTouchInput { click(Offset(centerX, top + 4f)) }
        rule.onNodeWithTag("resize_overlay").assertDoesNotExist()
    }

    @Test
    fun AC_56_1_draggingTheKeyboardUpLiftsItAndLeavesEmptySpaceBelow() {
        openSearch()
        val pane = rule.onNodeWithTag("input_pane").fetchSemanticsNode().boundsInRoot
        val results = rule.onNodeWithTag("results").fetchSemanticsNode().boundsInRoot
        rule.onNodeWithTag("key_RESIZE").performClick()
        rule.onNodeWithTag("resize_overlay").performTouchInput {
            down(center)
            repeat(STEPS) { i -> moveTo(center - Offset(0f, 200f * (i + 1) / STEPS)) }
            up()
        }
        val lift = with(rule.density) { 200f.toDp().value.roundToInt() }
        rule.waitUntil(5_000) { container.settings.settings.value.keyboardLift == lift }
        rule.waitForIdle()
        val lifted = rule.onNodeWithTag("input_pane").fetchSemanticsNode().boundsInRoot
        val shorter = rule.onNodeWithTag("results").fetchSemanticsNode().boundsInRoot
        assertThat(lifted.bottom).isWithin(3f).of(pane.bottom - 200f)
        assertThat(lifted.height).isWithin(1f).of(pane.height)
        assertThat(shorter.height).isWithin(3f).of(results.height - 200f)
        rule.onNodeWithTag("resize_overlay").assertIsDisplayed()
    }

    @Test
    fun deleteKeyIsACrossAfterADrawingAndBackspaceWhileTyping() {
        openSearch()
        drawOnKeyboard("maps")
        rule.onNodeWithText("×", useUnmergedTree = true).assertIsDisplayed()
        val button = rule.onNodeWithTag("key_BACKSPACE").fetchSemanticsNode().boundsInRoot
        val cross = rule.onNodeWithText("×", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertThat(button.contains(cross.center)).isTrue()
        rule.onNodeWithTag("key_BACKSPACE").performClick()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("")
        rule.onNodeWithTag("key_m").performClick()
        rule.onNodeWithText("⌫", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun AC_79_1_deleteKeyEndsTheThirdRowLikeOnAPhoneKeyboard() {
        openSearch()
        val button = rule.onNodeWithTag("key_BACKSPACE").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val m = rule.onNodeWithTag("key_m").fetchSemanticsNode().boundsInRoot
        val switch = rule.onNodeWithTag("key_SWITCH_LAYOUT").fetchSemanticsNode().boundsInRoot
        val keyboard = rule.onNodeWithTag("keyboard").fetchSemanticsNode().boundsInRoot
        val row = rule.onNodeWithTag("query_row").fetchSemanticsNode().boundsInRoot
        assertThat(button.top).isWithin(1f).of(m.top)
        assertThat(button.height).isWithin(1f).of(m.height)
        assertThat(button.width).isWithin(1f).of(switch.width)
        assertThat(button.left).isGreaterThan(m.right)
        assertThat(keyboard.right - button.right).isLessThan(20f)
        assertThat(button.top).isGreaterThan(row.bottom)
        rule.onNodeWithTag("key_c").performClick()
        rule.onNodeWithTag("key_BACKSPACE").performClick()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("")
    }

    @Test
    fun holdingTheDeleteButtonRepeatsAndSwipingItLeftClearsTheQuery() {
        openSearch()
        "abcdefgh".forEach { rule.onNodeWithTag("key_$it").performClick() }
        rule.onNodeWithTag("key_BACKSPACE").performTouchInput { down(center) }
        rule.waitUntil(5_000) { rule.activity.launcher.navigator.search.query.length <= 5 }
        rule.onNodeWithTag("query_row").performTouchInput { up() }
        val left = rule.runOnIdle { rule.activity.launcher.navigator.search.query.length }
        assertThat(left).isAtMost(5)
        rule.onNodeWithTag("key_a").performClick()
        rule.onNodeWithTag("key_b").performClick()
        clearQuery()
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("")
    }

    @Test
    fun digitBubbleIsNotCutByTheQueryRow() {
        openSearch()
        rule.onNodeWithTag("key_u").performTouchInput { down(center) }
        rule.waitUntil(2_000) { runCatching { rule.onNodeWithTag("digit_bubble").assertExists() }.isSuccess }
        val bubble = rule.onNodeWithTag("digit_bubble").fetchSemanticsNode().boundsInRoot
        val keyboard = rule.onNodeWithTag("keyboard").fetchSemanticsNode().boundsInRoot
        assertThat(bubble.top).isLessThan(keyboard.top)
        rule.onNodeWithTag("digit_bubble").assertIsDisplayed()
        rule.onNodeWithTag("key_u").performTouchInput { up() }
    }

    @Test
    fun suggestionIconsHaveEqualGapsAboveAndBelow() {
        openSearch()
        rule.runOnIdle { rule.activity.launcher.navigator.search.suggest(spaceItems().take(2)) }
        val icon = rule.onNodeWithTag("suggestion_0").fetchSemanticsNode().boundsInRoot
        val pane = rule.onNodeWithTag("input_pane").fetchSemanticsNode().boundsInRoot
        val q = rule.onNodeWithTag("key_q").fetchSemanticsNode().boundsInRoot
        assertThat(icon.top - pane.top).isWithin(2f).of(q.top - icon.bottom)
    }

    @Test
    fun AC_75_3_aDrawingIsGoneAfterSearchIsClosedAndOpenedAgain() {
        openSearch()
        rule.waitForIdle()
        val clean = keyboard()
        drawOnKeyboard("qpzm")
        Espresso.pressBack()
        rule.onNodeWithTag("search").assertDoesNotExist()
        openSearch()
        rule.waitForIdle()
        assertThat(differs(clean, keyboard())).isLessThan(TRAIL_PIXELS)
    }

    @Test
    fun AC_87_1_aDrawingLeavesTheKeyboardWhenTheFingerLifts() {
        openSearch()
        rule.waitForIdle()
        val clean = keyboard()
        drawOnKeyboard("qpzm")
        settle()
        assertThat(differs(clean, keyboard())).isLessThan(TRAIL_PIXELS)
    }

    @Test
    fun AC_87_8_aKeyTypesThroughItsAccessibilityAction() {
        openSearch()
        rule.onNodeWithTag("key_q").performSemanticsAction(SemanticsActions.OnClick)
        rule.onNodeWithTag("query", useUnmergedTree = true).assertTextEquals("q")
        rule.onNodeWithTag("key_SPACE").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
    }

    private fun keyboard(): Bitmap = rule.onNodeWithTag("keyboard").captureToImage().asAndroidBitmap()

    private fun differs(a: Bitmap, b: Bitmap): Int {
        var count = 0
        for (x in 0 until minOf(a.width, b.width) step 2) {
            for (y in 0 until minOf(a.height, b.height) / 2 step 2) if (a.getPixel(x, y) != b.getPixel(x, y)) count++
        }
        return count
    }

    private fun settle() {
        rule.waitForIdle()
        Thread.sleep(FADE_WAIT_MS)
        rule.waitForIdle()
    }

    @Test
    fun AC_75_4_theResizeMarkKeepsAirInsideItsKey() {
        openSearch()
        val key = rule.onNodeWithTag("key_RESIZE").fetchSemanticsNode().boundsInRoot
        val mark = rule.onNodeWithTag("resize_mark", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val air = with(rule.density) { MARK_AIR.toPx() }
        assertThat(mark.top - key.top).isAtLeast(air)
        assertThat(key.bottom - mark.bottom).isAtLeast(air)
    }
    private companion object {
        const val TRAIL_PIXELS = 20
        const val FADE_WAIT_MS = 600L
        val MARK_AIR = 4.dp
    }
}
