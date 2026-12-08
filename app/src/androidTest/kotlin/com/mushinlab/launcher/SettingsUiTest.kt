package com.mushinlab.launcher

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.core.model.AppFont
import com.mushinlab.launcher.core.model.AppFontWeight
import com.mushinlab.launcher.core.model.ClockFormat
import com.mushinlab.launcher.core.model.GestureTuning
import com.mushinlab.launcher.core.model.HomeTextAlign
import com.mushinlab.launcher.core.model.PalettePreset
import com.mushinlab.launcher.core.model.SpaceType
import com.mushinlab.launcher.core.model.StrokeColor
import com.mushinlab.launcher.feature.settings.R as SettingsR
import com.mushinlab.launcher.feature.settings.SettingsRoute
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsUiTest : LauncherUiTestBase() {
    @Test
    fun AC_37_3_themeHasNoLegacyPressAnimationSelector() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.ThemeSheet) }
        rule.onNodeWithTag("press_dropdown").assertDoesNotExist()
        rule.onNodeWithTag("theme_icons").assertExists()
    }

    @Test
    fun rootStartsWithSpacesAndEndsWithTipsThenSystem() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open() }
        rule.onNodeWithTag("nav_style").assertDoesNotExist()
        val order = listOf(
            "nav_spaces",
            "nav_keyboard",
            "nav_gestures",
            "nav_apps",
            "nav_tips",
            "nav_system",
        )
        val tops = order.map { rule.onNodeWithTag(it).fetchSemanticsNode().boundsInRoot.top }
        assertThat(tops).isInStrictOrder()
        val navRow = SemanticsMatcher("nav row") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("nav_") == true
        }
        val navTags = rule.onAllNodes(navRow).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        assertThat(navTags).containsExactlyElementsIn(order)
        rule.onNodeWithTag("nav_envs").assertDoesNotExist()
    }

    @Test
    fun gesturesSectionHoldsOnlySwipes() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open() }
        rule.onNodeWithTag("nav_gestures").performClick()
        rule.onNodeWithTag("gesture_UP_dropdown").assertIsDisplayed()
        rule.onNodeWithTag("kb_gesture_letters").assertDoesNotExist()
        rule.onNodeWithTag("anywhere_assistant").assertDoesNotExist()
        rule.onNodeWithTag("anywhere_tile").assertDoesNotExist()
        rule.onNodeWithTag("kb_gesture_shift").assertDoesNotExist()
        rule.onNodeWithTag("kb_gesture_margin").assertDoesNotExist()
    }

    @Test
    fun AC_63_2_keyboardAdvancedHoldsSwipeTypingSettingsAndRestore() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open() }
        rule.onNodeWithTag("nav_keyboard").performClick()
        rule.onNodeWithTag("kb_gesture_shift").assertDoesNotExist()
        rule.onNodeWithTag("nav_keyboard_advanced").performClick()
        rule.onNodeWithTag("kb_gesture_shift").performScrollTo().performTouchInput { click(centerLeft) }
        rule.waitUntil(5_000) {
            container.settings.settings.value.gestureShiftPenalty == GestureTuning.SHIFT_PENALTY_MIN
        }
        rule.onNodeWithTag("kb_gesture_margin").performScrollTo().performTouchInput { click(centerRight) }
        rule.waitUntil(5_000) {
            container.settings.settings.value.gestureSuggestMargin == GestureTuning.SUGGEST_MARGIN_MAX
        }
        rule.onNodeWithTag("kb_gesture_tuning_reset").performScrollTo().performClick()
        rule.waitUntil(5_000) {
            container.settings.settings.value.gestureShiftPenalty == GestureTuning.SHIFT_PENALTY &&
                container.settings.settings.value.gestureSuggestMargin == GestureTuning.SUGGEST_MARGIN
        }
    }

    @Test
    fun AC_37_6_gestureInputKeepsDisabledSettingsVisibleWhileOff() {
        runBlocking { container.settings.update { it.copy(gestureInput = false) } }
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.Gestures) }
        rule.onNodeWithTag("gesture_input").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("learn_hints").performScrollTo().assertIsNotEnabled()
        rule.onNodeWithTag("memory_add_gesture").performScrollTo().assertIsNotEnabled()
        rule.onNodeWithTag("gesture_input").performScrollTo().performClick()
        rule.waitUntil(5_000) { container.settings.settings.value.gestureInput }
        rule.onNodeWithTag("learn_hints").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("memory_add_gesture").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun AC_70_2_systemHoldsResetAppDirectly() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.System) }
        rule.onNodeWithTag("nav_advanced").assertDoesNotExist()
        rule.onNodeWithTag("reset_app").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun AC_86_1_systemHoldsOnlyButtonsThatOpenTheirOwnPages() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.System) }
        listOf("privacy_text", "nav_gesture_memory", "about_version", "licenses_text").forEach {
            rule.onNodeWithTag(it).assertDoesNotExist()
        }
        val order = listOf("nav_schedule", "nav_privacy", "nav_stored_data", "nav_about", "reset_app")
        val tops = order.map { rule.onNodeWithTag(it).fetchSemanticsNode().boundsInRoot.top }
        assertThat(tops).isInStrictOrder()
        rule.onNodeWithTag("nav_privacy").performScrollTo().performClick()
        rule.onNodeWithTag("privacy_text").assertIsDisplayed()
        Espresso.pressBack()
        rule.onNodeWithTag("nav_stored_data").performScrollTo().performClick()
        listOf("nav_gesture_memory", "nav_launch_memory", "privacy_delete_memory").forEach {
            rule.onNodeWithTag(it).assertIsDisplayed()
        }
    }

    @Test
    fun AC_87_1_keyboardSettingsHaveNoKeepTheDrawingSwitch() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.Keyboard) }
        rule.onNodeWithTag("kb_haptics").assertIsDisplayed()
        rule.onNodeWithTag("kb_keep_drawing").assertDoesNotExist()
    }

    @Test
    fun AC_87_8_iconButtonsAndSwitchesSpeakWithOneNode() {
        rule.onNodeWithTag("home_edit")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.Keyboard) }
        rule.onNodeWithTag("kb_haptics").assertIsOn()
    }

    @Test
    fun AC_86_2_aboutShowsTheVersionAndOpensLicensesOnTheirOwnPage() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.System) }
        rule.onNodeWithTag("nav_about").performScrollTo().performClick()
        rule.onNodeWithTag("about_version").assertIsDisplayed()
        rule.onNodeWithTag("licenses_text").assertDoesNotExist()
        rule.onNodeWithTag("nav_licenses").performClick()
        rule.onNodeWithTag("licenses_text").assertIsDisplayed()
    }

    @Test
    fun gesturesHoldTheStrokeSettings() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open() }
        rule.onNodeWithTag("nav_gestures").performClick()
        rule.onNodeWithTag("stroke_width").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("stroke_dots").assertDoesNotExist()
    }

    @Test
    fun clockSheetChangesTheFormatAndHidesTheDate() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.ClockSheet) }
        rule.onNodeWithTag("clock_H24").performScrollTo().performClick()
        rule.onNodeWithTag("show_date").performScrollTo().performClick()
        try {
            rule.waitUntil(5_000) {
                container.settings.settings.value.let { it.clockFormat == ClockFormat.H24 && !it.showDate }
            }
            rule.runOnIdle { rule.activity.launcher.navigator.settings.close() }
            rule.onNodeWithTag("date").assertDoesNotExist()
        } finally {
            runBlocking {
                container.settings.update { it.copy(clockFormat = ClockFormat.SYSTEM, showDate = true) }
            }
        }
    }

    @Test
    fun themeSheetHoldsTheNotificationCount() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.ThemeSheet) }
        rule.onNodeWithTag("notification_counts").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun textSheetChangesTheFontOfTheWholeAppAndTheAlignment() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.TextSheet) }
        rule.onNodeWithTag("font_dropdown").performScrollTo().performClick()
        rule.onNodeWithTag("font_MONTSERRAT").performClick()
        rule.onNodeWithTag("font_weight_LIGHT").performScrollTo().performClick()
        rule.onNodeWithTag("text_align_END").performScrollTo().performClick()
        rule.waitUntil(5_000) {
            container.settings.settings.value.let {
                it.font == AppFont.MONTSERRAT &&
                    it.fontWeight == AppFontWeight.LIGHT &&
                    it.homeTextAlign == HomeTextAlign.END
            }
        }
    }

    @Test
    fun AC_54_1_oneThemeForAllSpacesAppliesThePaletteEverywhere() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.ThemeSheet) }
        rule.onNodeWithTag("theme_shared").performScrollTo().performClick()
        rule.waitUntil(5_000) { container.settings.settings.value.sharedTheme }
        rule.onNodeWithTag("palette_PLUM").performScrollTo().performClick()
        rule.waitUntil(5_000) {
            container.spaces.spaces.value.filter {
                it.type != SpaceType.PRIVATE
            }.all { it.preset == PalettePreset.PLUM }
        }
        assertThat(container.spaces.spaces.value.filter { it.type == SpaceType.PRIVATE }.map { it.preset })
            .doesNotContain(PalettePreset.PLUM)
    }

    @Test
    fun themeSheetOffersElevenThemesIncludingTheNewOnes() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.ThemeSheet) }
        listOf("LAGOON", "PLUM", "EMBER", "MIST", "ROSE").forEach {
            rule.onNodeWithTag("palette_$it").performScrollTo().assertIsDisplayed()
        }
        val original = container.spaces.spaces.value.first { it.id == normalId }.preset
        rule.onNodeWithTag("palette_ROSE").performScrollTo().performClick()
        try {
            rule.waitUntil(5_000) {
                container.spaces.spaces.value.first { it.id == normalId }.preset == PalettePreset.ROSE
            }
        } finally {
            runBlocking { container.spaces.setPalette(normalId, original) }
        }
    }

    @Test
    fun gesturesChangeStrokeColour() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.Gestures) }
        rule.onNodeWithTag("stroke_color_dropdown").performScrollTo().performClick()
        rule.onNodeWithTag("stroke_color_PINK").performScrollTo().performClick()
        rule.waitUntil(5_000) { container.settings.settings.value.strokeColor == StrokeColor.PINK }
    }

    @Test
    fun AC_77_5_hiddenAndRenamedAppsAreEditableLists() {
        val app = runBlocking { container.catalog.apps.first() }.first()
        try {
            rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.Apps) }
            rule.onNodeWithTag("apps_hide_add").performClick()
            rule.onNodeWithTag("picker_filter").performTextInput(app.label)
            rule.onNodeWithTag("pick_${app.label}").performClick()
            rule.waitUntil(5_000) { container.overrides.overrides.value[app.key]?.hidden == true }
            rule.onNodeWithTag("unhide_${app.label}").performScrollTo().performClick()
            rule.waitUntil(5_000) { container.overrides.overrides.value[app.key]?.hidden != true }

            rule.onNodeWithTag("apps_rename_add").performScrollTo().performClick()
            rule.onNodeWithTag("picker_filter").performTextInput(app.label)
            rule.onNodeWithTag("pick_${app.label}").performClick()
            rule.onNodeWithTag("text_input").performTextReplacement("Renamed one")
            rule.onNodeWithTag("dialog_button_1").performClick()
            rule.waitUntil(5_000) { container.overrides.overrides.value[app.key]?.customLabel == "Renamed one" }
            rule.onNodeWithTag("renamed_Renamed one").performScrollTo().performClick()
            rule.onNodeWithTag("text_input").performTextReplacement("Renamed two")
            rule.onNodeWithTag("dialog_button_1").performClick()
            rule.waitUntil(5_000) { container.overrides.overrides.value[app.key]?.customLabel == "Renamed two" }
            rule.onNodeWithTag("unrename_Renamed two", useUnmergedTree = true).performClick()
            rule.waitUntil(5_000) { container.overrides.overrides.value[app.key]?.customLabel == null }
        } finally {
            runBlocking {
                container.overrides.setHidden(app.key, false)
                container.overrides.rename(app.key, null)
            }
        }
    }
}
