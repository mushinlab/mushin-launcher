package com.mushinlab.launcher.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mushinlab.launcher.core.model.AppKey
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.GlyphImage
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.core.ui.MushinType
import com.mushinlab.launcher.core.ui.pressable

@Composable
internal fun StoredDataScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    push: (SettingsRoute) -> Unit,
    back: () -> Unit,
) {
    var deleting by rememberSaveable { mutableStateOf(false) }
    SettingsPage(stringResource(R.string.privacy_data), back) {
        NavRow(
            stringResource(R.string.privacy_gesture_memory),
            value = state.learned.size.toString(),
            tag = "nav_gesture_memory",
            next = true,
        ) { push(SettingsRoute.GestureMemory) }
        NavRow(
            stringResource(R.string.privacy_launch_memory),
            value = state.usage.size.toString(),
            tag = "nav_launch_memory",
            next = true,
        ) { push(SettingsRoute.LaunchMemory) }
        DangerRow(stringResource(R.string.privacy_delete_memory), "privacy_delete_memory") { deleting = true }
    }
    if (deleting) DeleteMemoryDialog(actions.memory) { deleting = false }
}

@Composable
internal fun AboutScreen(state: SettingsUiState, push: (SettingsRoute) -> Unit, back: () -> Unit) {
    SettingsPage(stringResource(R.string.system_about), back) {
        ValueRow(stringResource(R.string.system_version), state.versionName, "about_version")
        NavRow(stringResource(R.string.system_licenses), tag = "nav_licenses", next = true) {
            push(SettingsRoute.Licenses)
        }
    }
}

@Composable
internal fun TextPage(title: String, text: String, tag: String, back: () -> Unit) {
    val colors = LocalMushinColors.current
    SettingsPage(title, back) {
        BasicText(
            text,
            style = MushinType.style(17.sp, colors.textPrimary).copy(lineHeight = 26.sp),
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp).testTag(tag),
        )
    }
}

@Composable
internal fun GestureMemoryScreen(state: SettingsUiState, push: (SettingsRoute) -> Unit, back: () -> Unit) {
    SettingsPage(stringResource(R.string.privacy_gesture_memory), back) {
        if (state.learned.isEmpty()) NoteText(stringResource(R.string.memory_gestures_none))
        state.learned.forEach { app ->
            NavRow(
                app.label,
                value = pluralStringResource(R.plurals.memory_drawings, app.drawings.size, app.drawings.size),
                tag = "gesture_memory_${app.label}",
                next = true,
            ) { push(SettingsRoute.MemoryApp(app.key)) }
        }
    }
}

@Composable
internal fun LaunchMemoryScreen(state: SettingsUiState, push: (SettingsRoute) -> Unit, back: () -> Unit) {
    SettingsPage(stringResource(R.string.privacy_launch_memory), back) {
        NoteText(stringResource(R.string.memory_usage_note))
        if (state.usage.isEmpty()) NoteText(stringResource(R.string.memory_usage_none))
        state.usage.forEach { row ->
            NavRow(
                row.label,
                value = row.launches.toString(),
                tag = "launch_memory_${row.label}",
                next = true,
            ) { push(SettingsRoute.LaunchApp(row.key)) }
        }
    }
}

@Composable
internal fun LaunchAppScreen(key: AppKey, state: SettingsUiState, back: () -> Unit) {
    val row = state.usage.firstOrNull { it.key == key }
    SettingsPage(row?.label ?: stringResource(R.string.privacy_launch_memory), back) {
        ValueRow(stringResource(R.string.launch_total), (row?.launches ?: 0).toString(), "launch_total")
        val hour = row?.busiestHour
        ValueRow(
            stringResource(R.string.launch_busiest),
            if (hour == null) stringResource(R.string.launch_busiest_none) else hourRange(hour),
            "launch_busiest",
        )
        SectionHeader(stringResource(R.string.launch_by_space))
        if (row == null || row.spaces.isEmpty()) NoteText(stringResource(R.string.memory_usage_none))
        row?.spaces?.forEach { space -> ValueRow(space.name, space.launches.toString(), "launch_space_${space.name}") }
    }
}

private fun hourRange(hour: Int): String = "%02d:00–%02d:00".format(hour, (hour + 1) % HOURS)

@Composable
internal fun DeleteMemoryDialog(memory: MemoryActions, onDismiss: () -> Unit) {
    var gestures by rememberSaveable { mutableStateOf(true) }
    var launches by rememberSaveable { mutableStateOf(true) }
    ChoiceDialog(
        title = stringResource(R.string.privacy_delete_memory),
        confirm = stringResource(R.string.memory_erase),
        confirmEnabled = gestures || launches,
        onConfirm = {
            if (gestures) memory.forgetAllGestures()
            if (launches) memory.clearUsage()
            onDismiss()
        },
        onDismiss = onDismiss,
    ) {
        CheckRow(stringResource(R.string.privacy_delete_gestures), gestures, "delete_gestures") { gestures = it }
        CheckRow(stringResource(R.string.privacy_delete_launches), launches, "delete_launches") { launches = it }
    }
}

@Composable
private fun CheckRow(title: String, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    val colors = LocalMushinColors.current
    Row(
        Modifier
            .heightIn(min = 48.dp)
            .pressable(role = Role.Checkbox) { onChange(!checked) }
            .semantics { toggleableState = ToggleableState(checked) }
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(CHECK_SIZE)
                .border(2.dp, if (checked) colors.accent else colors.textSecondary, RoundedCornerShape(4.dp))
                .clip(RoundedCornerShape(4.dp))
                .background(if (checked) colors.accent else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) GlyphImage(Glyph.CHECK, colors.background, 16.dp)
        }
        Spacer(Modifier.width(12.dp))
        BasicText(title, style = MushinType.style(16.sp, colors.textPrimary))
    }
}

@Composable
internal fun DangerRow(title: String, tag: String, onClick: () -> Unit) {
    Row(
        Modifier
            .settingsCard()
            .heightIn(min = 56.dp)
            .pressable(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = CARD_PADDING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(title, style = MushinType.style(17.sp, DANGER, FontWeight.Medium))
    }
}

private const val HOURS = 24
private val CHECK_SIZE = 22.dp
private val DANGER = Color(0xFFE5534B)
