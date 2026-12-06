package com.mushinlab.launcher

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.core.model.LearnedGesture
import com.mushinlab.launcher.core.model.SpaceSchedule
import com.mushinlab.launcher.feature.settings.SettingsRoute
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StoredDataUiTest : LauncherUiTestBase() {
    @After
    fun forget() {
        runBlocking {
            container.gestureLearning.update { emptyList() }
            container.history.clearUsage()
            container.settings.update { it.copy(spaceSchedule = SpaceSchedule()) }
        }
    }

    @Test
    fun AC_84_5_gestureMemoryListsAppsWithLearnedGesturesAndOpensThem() {
        val app = runBlocking { container.catalog.apps.first().sortedBy { it.label }.first() }
        runBlocking { container.gestureLearning.update { listOf(LearnedGesture("qwerty", app.key, 2.0)) } }
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.StoredData) }
        rule.onNodeWithTag("nav_gesture_memory").performScrollTo().performClick()
        rule.onNodeWithTag("gesture_memory_${app.label}").performClick()
        rule.onNodeWithTag("memory_drawing_0").assertIsDisplayed()
    }

    @Test
    fun AC_84_6_launchMemoryShowsLaunchesPerSpaceAndTheBusiestTime() {
        val app = runBlocking { container.catalog.apps.first().sortedBy { it.label }.first() }
        runBlocking {
            repeat(3) { container.history.recordLaunch(app.key, normalId, fromSearch = false) }
        }
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.StoredData) }
        rule.onNodeWithTag("nav_launch_memory").performScrollTo().performClick()
        rule.onNodeWithTag("launch_memory_${app.label}").performClick()
        rule.onNode(hasTestTag("launch_total") and hasAnyChild(hasText("3"))).assertIsDisplayed()
        rule.onNode(hasTestTag("launch_busiest") and hasAnyChild(hasText(":00", substring = true))).assertIsDisplayed()
        val space = runBlocking { container.spaces.spaces.first().first { it.id == normalId }.name }
        rule.onNode(hasTestTag("launch_space_$space") and hasAnyChild(hasText("3"))).assertIsDisplayed()
    }

    @Test
    fun AC_84_7_deleteMemoryErasesOnlyTheCheckedParts() {
        val app = runBlocking { container.catalog.apps.first().sortedBy { it.label }.first() }
        runBlocking {
            container.gestureLearning.update { listOf(LearnedGesture("qwerty", app.key, 2.0)) }
            container.history.recordLaunch(app.key, normalId, fromSearch = false)
        }
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.StoredData) }
        rule.onNodeWithTag("privacy_delete_memory").performScrollTo().performClick()
        rule.onNodeWithTag("delete_gestures").assertIsOn().performClick().assertIsOff()
        rule.onNodeWithTag("delete_launches").assertIsOn().performClick()
        rule.onNodeWithTag("dialog_button_1").assertIsNotEnabled()
        rule.onNodeWithTag("delete_launches").performClick()
        rule.onNodeWithTag("dialog_button_1").performClick()
        rule.waitUntil(5_000) { container.history.usage.value.isEmpty() }
        assertThat(container.gestureLearning.samples.value).isNotEmpty()
    }

    @Test
    fun AC_84_1_scheduleScreenSavesTheSpaceDaysAndIdleTime() {
        rule.runOnIdle { rule.activity.launcher.navigator.settings.open(SettingsRoute.System) }
        rule.onNodeWithTag("nav_schedule").performScrollTo().performClick()
        rule.onNodeWithTag("schedule_enabled").performClick()
        rule.waitUntil(5_000) { container.settings.settings.value.spaceSchedule.enabled }
        assertThat(container.settings.settings.value.spaceSchedule.spaceId).isNotNull()
        assertThat(container.settings.settings.value.spaceSchedule.idleMinutes).isEqualTo(10)
        rule.onNodeWithTag("schedule_idle").performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(25f) }
        rule.waitUntil(5_000) { container.settings.settings.value.spaceSchedule.idleMinutes == 25 }
        rule.onNodeWithTag("schedule_days_dropdown").performScrollTo().performClick()
        rule.onNodeWithTag("schedule_days_6").performClick()
        rule.waitUntil(5_000) { 6 in container.settings.settings.value.spaceSchedule.days }
    }
}
