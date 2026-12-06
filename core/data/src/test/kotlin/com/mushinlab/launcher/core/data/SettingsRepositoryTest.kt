package com.mushinlab.launcher.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.core.data.settings.SettingsRepository
import com.mushinlab.launcher.core.model.AppFont
import com.mushinlab.launcher.core.model.AppFontWeight
import com.mushinlab.launcher.core.model.ClockFormat
import com.mushinlab.launcher.core.model.ClockInk
import com.mushinlab.launcher.core.model.ClockPosition
import com.mushinlab.launcher.core.model.ClockSize
import com.mushinlab.launcher.core.model.HomeTextAlign
import com.mushinlab.launcher.core.model.HomeTextSize
import com.mushinlab.launcher.core.model.IconMode
import com.mushinlab.launcher.core.model.KeyboardLanguages
import com.mushinlab.launcher.core.model.LauncherSettings
import com.mushinlab.launcher.core.model.PressFeedback
import com.mushinlab.launcher.core.model.SpaceSchedule
import com.mushinlab.launcher.core.model.SpaceTransition
import java.io.File
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun corruptedFileFallsBackToDefaultsInsteadOfCrashing() = runTest {
        val file = File(tmp.root, "settings.preferences_pb").apply { writeBytes(byteArrayOf(-1, -2, -3, 7, 0, 42)) }
        val repo = SettingsRepository(SettingsRepository.dataStore(backgroundScope) { file }, backgroundScope)
        assertThat(repo.settings.first()).isEqualTo(LauncherSettings())
    }

    @Test
    fun defaultsMatchSpecTable() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val repo =
            SettingsRepository(PreferenceDataStoreFactory.create(scope = backgroundScope) { file }, backgroundScope)
        val settings = repo.settings.first()
        assertThat(settings).isEqualTo(LauncherSettings())
        assertThat(settings.currentSpaceId).isNull()
        assertThat(settings.iconMode).isEqualTo(IconMode.NONE)
        assertThat(settings.clockFormat).isEqualTo(ClockFormat.SYSTEM)
        assertThat(settings.showDate).isTrue()
        assertThat(settings.showClock).isTrue()
        assertThat(settings.clockSize).isEqualTo(ClockSize.M)
        assertThat(settings.clockPosition).isEqualTo(ClockPosition.START)
        assertThat(settings.font).isEqualTo(AppFont.INTER)
        assertThat(settings.fontWeight).isEqualTo(AppFontWeight.LIGHT)
        assertThat(settings.homeTextSize).isEqualTo(HomeTextSize.M)
        assertThat(settings.homeTextAlign).isEqualTo(HomeTextAlign.START)
        assertThat(settings.notificationCounts).isFalse()
        assertThat(settings.pressFeedback).isEqualTo(PressFeedback.FLASH)
        assertThat(settings.keyboardLayouts).containsExactly("en", "ru").inOrder()
        assertThat(settings.activeKeyboardLayout).isEqualTo("en")
        assertThat(settings.keyboardHaptics).isTrue()
        assertThat(settings.keepGlideDrawing).isFalse()
        assertThat(settings.keyboardWidth).isEqualTo(1f)
        assertThat(settings.keyboardShift).isEqualTo(0f)
        assertThat(settings.keyboardLift).isEqualTo(0)
        assertThat(settings.homeListOffset).isNull()
        assertThat(settings.gestureShiftPenalty).isEqualTo(0.5f)
        assertThat(settings.gestureSuggestMargin).isEqualTo(0.3f)
        assertThat(settings.onboardingDone).isFalse()
        assertThat(settings.gestureInput).isFalse()
        assertThat(settings.learnHints).isTrue()
        assertThat(settings.sharedTheme).isFalse()
        assertThat(settings.spaceTransition).isEqualTo(SpaceTransition.SLIDE)
    }

    @Test
    fun AC_86_3_keepingTheDrawingIsSaved() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val repo =
            SettingsRepository(PreferenceDataStoreFactory.create(scope = backgroundScope) { file }, backgroundScope)
        repo.update { it.copy(keepGlideDrawing = true) }
        assertThat(repo.settings.first { it.keepGlideDrawing }.keepGlideDrawing).isTrue()
    }

    @Test
    fun updateRoundTrips() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val repo =
            SettingsRepository(PreferenceDataStoreFactory.create(scope = backgroundScope) { file }, backgroundScope)
        repo.update {
            it.copy(
                currentSpaceId = 7,
                iconMode = IconMode.NONE,
                homeTextAlign = HomeTextAlign.CENTER,
                keyboardLayouts = listOf("ru", "en"),
                keyboardWidth = 0.1f,
                keyboardShift = -0.5f,
                keyboardLift = 10_000,
                homeListOffset = 10_000,
                notificationCounts = true,
                pressFeedback = PressFeedback.DIM,
                gestureShiftPenalty = 0.8f,
                gestureSuggestMargin = 5f,
                clockPosition = ClockPosition.END,
                clockInk = ClockInk.DARK,
                font = AppFont.MONTSERRAT,
                fontWeight = AppFontWeight.LIGHT,
                gestureInput = true,
                learnHints = false,
                showClock = false,
                clockSize = ClockSize.L,
                sharedTheme = true,
                spaceTransition = SpaceTransition.FADE,
                spaceSchedule = SpaceSchedule(enabled = true, spaceId = 3, idleMinutes = 15, fromDay = 20_000),
            )
        }
        val settings = repo.settings.first { it.currentSpaceId == 7L }
        assertThat(settings.iconMode).isEqualTo(IconMode.NONE)
        assertThat(settings.homeTextAlign).isEqualTo(HomeTextAlign.CENTER)
        assertThat(settings.keyboardWidth).isEqualTo(0.6f)
        assertThat(settings.keyboardShift).isEqualTo(-0.5f)
        assertThat(settings.keyboardLift).isEqualTo(480)
        assertThat(settings.homeListOffset).isEqualTo(480)
        assertThat(settings.notificationCounts).isTrue()
        assertThat(settings.pressFeedback).isEqualTo(PressFeedback.DIM)
        assertThat(settings.clockInk).isEqualTo(ClockInk.DARK)
        assertThat(settings.gestureShiftPenalty).isEqualTo(0.8f)
        assertThat(settings.gestureSuggestMargin).isEqualTo(1f)
        assertThat(settings.keyboardLayouts).containsExactly("ru", "en").inOrder()
        assertThat(settings.clockPosition).isEqualTo(ClockPosition.END)
        assertThat(settings.font).isEqualTo(AppFont.MONTSERRAT)
        assertThat(settings.fontWeight).isEqualTo(AppFontWeight.LIGHT)
        assertThat(settings.gestureInput).isTrue()
        assertThat(settings.learnHints).isFalse()
        assertThat(settings.showClock).isFalse()
        assertThat(settings.clockSize).isEqualTo(ClockSize.L)
        assertThat(settings.sharedTheme).isTrue()
        assertThat(settings.spaceTransition).isEqualTo(SpaceTransition.FADE)
        assertThat(settings.spaceSchedule)
            .isEqualTo(SpaceSchedule(enabled = true, spaceId = 3, idleMinutes = 15, fromDay = 20_000))
        repo.update { it.copy(currentSpaceId = null) }
        assertThat(repo.settings.first { it.currentSpaceId == null }.iconMode).isEqualTo(IconMode.NONE)
    }

    @Test
    fun homeListOffsetStaysAutoUntilSavedAndNullRemovesTheKey() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
        val repo = SettingsRepository(store, backgroundScope)
        val key = intPreferencesKey("home_list_offset")
        repo.update { it.copy(iconMode = IconMode.NONE) }
        assertThat(repo.settings.first { it.iconMode == IconMode.NONE }.homeListOffset).isNull()
        assertThat(store.data.first().contains(key)).isFalse()
        repo.update { it.copy(homeListOffset = 0) }
        assertThat(repo.settings.first { it.homeListOffset != null }.homeListOffset).isEqualTo(0)
        assertThat(store.data.first()[key]).isEqualTo(0)
        repo.update { it.copy(homeListOffset = null) }
        assertThat(repo.settings.first { it.homeListOffset == null }.iconMode).isEqualTo(IconMode.NONE)
        assertThat(store.data.first().contains(key)).isFalse()
    }

    @Test
    fun iconsSavedOnTheLeftAreShownOnTheRight() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
        store.edit { it[stringPreferencesKey("icon_mode")] = "LEFT" }
        val repo = SettingsRepository(store, backgroundScope)
        assertThat(repo.loaded.filterNotNull().first().iconMode).isEqualTo(IconMode.RIGHT)
    }

    @Test
    fun nonFiniteStoredNumbersFallBackToDefaults() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
        store.edit {
            it[floatPreferencesKey("kb_width")] = Float.NaN
            it[floatPreferencesKey("kb_shift")] = Float.POSITIVE_INFINITY
            it[floatPreferencesKey("gesture_shift_penalty")] = Float.NaN
            it[floatPreferencesKey("gesture_suggest_margin")] = Float.NEGATIVE_INFINITY
        }
        val repo = SettingsRepository(store, backgroundScope)
        val loaded = repo.loaded.filterNotNull().first()
        val defaults = LauncherSettings()
        assertThat(loaded.keyboardWidth).isEqualTo(defaults.keyboardWidth)
        assertThat(loaded.keyboardShift).isEqualTo(defaults.keyboardShift)
        assertThat(loaded.gestureShiftPenalty).isEqualTo(defaults.gestureShiftPenalty)
        assertThat(loaded.gestureSuggestMargin).isEqualTo(defaults.gestureSuggestMargin)
    }

    @Test
    fun previouslySavedHomeListOffsetIsKept() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
        store.edit { it[intPreferencesKey("home_list_offset")] = 120 }
        val repo = SettingsRepository(store, backgroundScope)
        assertThat(repo.settings.first { it.homeListOffset != null }.homeListOffset).isEqualTo(120)
    }

    @Test
    fun absentLayoutsGetTheDeviceDefaultAndItsFirstLayoutIsActive() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
        val repo = SettingsRepository(store, backgroundScope, KeyboardLanguages.defaultsFor("de"))
        val settings = repo.loaded.filterNotNull().first()
        assertThat(settings.keyboardLayouts).containsExactly("de", "en").inOrder()
        assertThat(settings.activeKeyboardLayout).isEqualTo("de")
        repo.update { it.copy(iconMode = IconMode.RIGHT) }
        assertThat(store.data.first()[stringPreferencesKey("kb_layouts")]).isEqualTo("de,en")
    }

    @Test
    fun storedLayoutsAreKeptWhateverTheDeviceLanguage() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
        store.edit {
            it[stringPreferencesKey("kb_layouts")] = "en,ru"
            it[stringPreferencesKey("kb_active_layout")] = "ru"
        }
        val repo = SettingsRepository(store, backgroundScope, KeyboardLanguages.defaultsFor("fr"))
        val settings = repo.loaded.filterNotNull().first()
        assertThat(settings.keyboardLayouts).containsExactly("en", "ru").inOrder()
        assertThat(settings.activeKeyboardLayout).isEqualTo("ru")
    }

    @Test
    fun legacyBackgroundVisibilityIsNoLongerWrittenAndCanBeReadOnceAndDropped() = runTest {
        val file = File(tmp.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
        val key = floatPreferencesKey("background_opacity")
        val repo = SettingsRepository(store, backgroundScope)
        repo.update { it.copy(iconMode = IconMode.NONE) }
        assertThat(store.data.first().contains(key)).isFalse()
        assertThat(repo.legacyBackgroundOpacity()).isNull()
        store.edit { it[key] = 0.3f }
        repo.update { it.copy(iconMode = IconMode.RIGHT) }
        assertThat(repo.legacyBackgroundOpacity()).isEqualTo(0.3f)
        repo.dropLegacyBackgroundOpacity()
        assertThat(repo.legacyBackgroundOpacity()).isNull()
        assertThat(repo.settings.first { it.iconMode == IconMode.RIGHT }.iconMode).isEqualTo(IconMode.RIGHT)
    }
}
