package com.mushinlab.launcher.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mushinlab.launcher.core.model.GestureTuning
import com.mushinlab.launcher.core.model.LauncherSettings
import com.mushinlab.launcher.core.search.KeyboardLayouts
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.core.ui.MushinType
import com.mushinlab.launcher.core.ui.SingleLineText
import com.mushinlab.launcher.core.ui.pressable

@Composable
internal fun RootScreen(push: (SettingsRoute) -> Unit, back: () -> Unit) {
    SettingsPage(stringResource(R.string.settings_title), back) {
        RootRows(push)
    }
}

@Composable
private fun RootRows(push: (SettingsRoute) -> Unit) {
    NavRow(
        stringResource(R.string.settings_spaces),
        tag = "nav_spaces",
        next = true,
    ) { push(SettingsRoute.Spaces) }
    NavRow(
        stringResource(R.string.settings_keyboard),
        tag = "nav_keyboard",
        next = true,
    ) { push(SettingsRoute.Keyboard) }
    NavRow(
        stringResource(R.string.settings_gestures),
        tag = "nav_gestures",
        next = true,
    ) { push(SettingsRoute.Gestures) }
    NavRow(
        stringResource(R.string.settings_apps),
        tag = "nav_apps",
        next = true,
    ) { push(SettingsRoute.Apps) }
    NavRow(
        stringResource(R.string.settings_tips),
        tag = "nav_tips",
        next = true,
    ) { push(SettingsRoute.Tips) }
    NavRow(
        stringResource(R.string.settings_system),
        tag = "nav_system",
        next = true,
    ) { push(SettingsRoute.System) }
}

@Composable
internal fun KeyboardSettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    push: (SettingsRoute) -> Unit,
    back: () -> Unit,
) {
    val s = state.settings
    val preferences = actions.preferences
    SettingsPage(stringResource(R.string.settings_keyboard), back) {
        MultiDropdownRow(
            stringResource(R.string.keyboard_layouts),
            KeyboardLayouts.all.map { it.id to it.nativeName },
            s.keyboardLayouts,
            "layouts",
        ) { id ->
            preferences.updateSettings { if (id in it.keyboardLayouts) it.withoutLayout(id) else it.withLayout(id) }
        }
        SectionHeader(stringResource(R.string.keyboard_feel))
        ToggleRow(stringResource(R.string.keyboard_haptics), s.keyboardHaptics, tag = "kb_haptics") { v ->
            preferences.updateSettings { it.copy(keyboardHaptics = v) }
        }
        ToggleRow(stringResource(R.string.keyboard_keep_drawing), s.keepGlideDrawing, tag = "kb_keep_drawing") { v ->
            preferences.updateSettings { it.copy(keepGlideDrawing = v) }
        }
        NoteText(stringResource(R.string.keyboard_keep_drawing_note))
        NavRow(
            stringResource(R.string.settings_advanced),
            summary = stringResource(R.string.keyboard_gesture_tuning),
            tag = "nav_keyboard_advanced",
            next = true,
        ) { push(SettingsRoute.KeyboardAdvanced) }
    }
}

@Composable
internal fun KeyboardAdvancedScreen(state: SettingsUiState, actions: SettingsActions, back: () -> Unit) {
    val s = state.settings
    val preferences = actions.preferences
    SettingsPage(stringResource(R.string.settings_advanced), back) {
        SectionHeader(stringResource(R.string.keyboard_gesture_tuning), first = true)
        GestureTuningRows(s, preferences)
        SectionHeader(stringResource(R.string.keyboard_restore))
        ButtonRow(stringResource(R.string.keyboard_gesture_tuning_reset), tag = "kb_gesture_tuning_reset") {
            preferences.updateSettings {
                it.copy(
                    gestureShiftPenalty = GestureTuning.SHIFT_PENALTY,
                    gestureSuggestMargin = GestureTuning.SUGGEST_MARGIN,
                )
            }
        }
    }
}

@Composable
private fun GestureTuningRows(s: LauncherSettings, preferences: PreferenceActions) {
    SliderRow(
        stringResource(R.string.keyboard_gesture_shift),
        s.gestureShiftPenalty,
        GestureTuning.SHIFT_PENALTY_MIN..GestureTuning.SHIFT_PENALTY_MAX,
        GestureTuning.STEP,
        tag = "kb_gesture_shift",
    ) { v -> preferences.updateSettings { it.copy(gestureShiftPenalty = v) } }
    NoteText(stringResource(R.string.keyboard_gesture_shift_note))
    SliderRow(
        stringResource(R.string.keyboard_gesture_margin),
        s.gestureSuggestMargin,
        GestureTuning.SUGGEST_MARGIN_MIN..GestureTuning.SUGGEST_MARGIN_MAX,
        GestureTuning.STEP,
        tag = "kb_gesture_margin",
    ) { v -> preferences.updateSettings { it.copy(gestureSuggestMargin = v) } }
    NoteText(stringResource(R.string.keyboard_gesture_margin_note))
}

@Composable
private fun ButtonRow(title: String, tag: String, onClick: () -> Unit) {
    val colors = LocalMushinColors.current
    Box(
        Modifier
            .settingsCard()
            .heightIn(min = 48.dp)
            .pressable(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = CARD_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        SingleLineText(title, MushinType.style(16.sp, colors.accent, FontWeight.Medium))
    }
}

@Composable
internal fun SystemScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    push: (SettingsRoute) -> Unit,
    back: () -> Unit,
) {
    var confirming by remember { mutableStateOf(false) }
    SettingsPage(stringResource(R.string.settings_system), back) {
        NavRow(
            stringResource(R.string.system_default),
            value = stringResource(
                if (state.isDefaultLauncher) R.string.system_default_yes else R.string.system_default_no,
            ),
            enabled = !state.isDefaultLauncher,
            tag = "system_default",
        ) { actions.system.requestDefaultLauncher() }
        DropdownRow(
            stringResource(R.string.system_language),
            listOf<Pair<String?, String>>(null to stringResource(R.string.system_language_default)) +
                AppLanguages.all,
            state.appLanguage,
            "system_language",
        ) { actions.system.setAppLanguage(it) }
        NavRow(
            stringResource(R.string.schedule_title),
            value = scheduleSummary(state),
            tag = "nav_schedule",
            next = true,
        ) { push(SettingsRoute.SpaceSchedule) }
        NavRow(stringResource(R.string.system_privacy), tag = "nav_privacy", next = true) {
            push(SettingsRoute.Privacy)
        }
        NavRow(stringResource(R.string.privacy_data), tag = "nav_stored_data", next = true) {
            push(SettingsRoute.StoredData)
        }
        NavRow(stringResource(R.string.system_about), tag = "nav_about", next = true) {
            push(SettingsRoute.About)
        }
        DangerRow(stringResource(R.string.advanced_reset_app), "reset_app") { confirming = true }
    }
    if (confirming) {
        ConfirmDialog(
            message = stringResource(R.string.advanced_reset_text),
            confirm = stringResource(R.string.advanced_reset_confirm),
            onConfirm = {
                confirming = false
                actions.system.resetApp()
            },
            onDismiss = { confirming = false },
        )
    }
}
