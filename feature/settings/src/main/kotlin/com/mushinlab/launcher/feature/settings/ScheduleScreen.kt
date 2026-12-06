package com.mushinlab.launcher.feature.settings

import android.app.DatePickerDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mushinlab.launcher.core.model.SpaceSchedule
import com.mushinlab.launcher.core.model.SpaceType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle

@Composable
internal fun scheduleSummary(state: SettingsUiState): String {
    val schedule = state.settings.spaceSchedule
    val space = state.spaces.firstOrNull { it.id == schedule.spaceId }
    return if (schedule.enabled && space != null) space.name else stringResource(R.string.schedule_off)
}

@Composable
internal fun SpaceScheduleScreen(state: SettingsUiState, actions: SettingsActions, back: () -> Unit) {
    val schedule = state.settings.spaceSchedule
    val update: (SpaceSchedule.() -> SpaceSchedule) -> Unit = { change ->
        actions.preferences.updateSettings { it.copy(spaceSchedule = it.spaceSchedule.change()) }
    }
    val spaces = state.spaces.filter { it.type != SpaceType.PRIVATE }
    val locale = LocalConfiguration.current.locales[0]
    val time = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
    val times = (0 until SpaceSchedule.MINUTES_PER_DAY step TIME_STEP).map {
        it to LocalTime.ofSecondOfDay(it * SECONDS_PER_MINUTE).format(time)
    }
    val idleFormat = stringResource(R.string.schedule_idle_value)
    SettingsPage(stringResource(R.string.schedule_title), back) {
        NoteText(stringResource(R.string.schedule_note))
        ToggleRow(stringResource(R.string.schedule_enabled), schedule.enabled, tag = "schedule_enabled") { on ->
            update { copy(enabled = on, spaceId = spaceId ?: spaces.firstOrNull()?.id) }
        }
        DropdownRow(
            stringResource(R.string.schedule_space),
            spaces.map<SpaceSummary, Pair<Long?, String>> { it.id to it.name },
            schedule.spaceId,
            "schedule_space",
        ) { id -> update { copy(spaceId = id) } }
        DropdownRow(stringResource(R.string.schedule_from), times, schedule.startMinute, "schedule_start") { minute ->
            update { copy(startMinute = minute) }
        }
        DropdownRow(stringResource(R.string.schedule_to), times, schedule.endMinute, "schedule_end") { minute ->
            update { copy(endMinute = minute) }
        }
        MultiDropdownRow(
            stringResource(R.string.schedule_days),
            DayOfWeek.entries.map { it.value to it.getDisplayName(TextStyle.SHORT_STANDALONE, locale) },
            schedule.days.sorted(),
            "schedule_days",
        ) { day -> update { copy(days = if (day in days) days - day else days + day) } }
        SliderRow(
            stringResource(R.string.schedule_idle),
            schedule.idleMinutes.toFloat(),
            SpaceSchedule.IDLE_MIN.toFloat()..SpaceSchedule.IDLE_MAX.toFloat(),
            1f,
            tag = "schedule_idle",
            format = { idleFormat.format(it.toInt()) },
        ) { v -> update { copy(idleMinutes = v.toInt()) } }
        DateRangeRows(schedule, update)
    }
}

@Composable
private fun DateRangeRows(schedule: SpaceSchedule, update: (SpaceSchedule.() -> SpaceSchedule) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val date = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    var picking by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val from = schedule.fromDay
    val to = schedule.toDay
    SectionHeader(stringResource(R.string.schedule_dates))
    ToggleRow(stringResource(R.string.schedule_dates_limit), from != null, tag = "schedule_dates") { on ->
        val today = LocalDate.now().toEpochDay()
        update {
            if (on) copy(fromDay = today, toDay = today + DEFAULT_RANGE_DAYS) else copy(fromDay = null, toDay = null)
        }
    }
    if (from != null && to != null) {
        NavRow(
            stringResource(R.string.schedule_from),
            value = LocalDate.ofEpochDay(from).format(date),
            tag = "schedule_from_day",
        ) { picking = true }
        NavRow(
            stringResource(R.string.schedule_to),
            value = LocalDate.ofEpochDay(to).format(date),
            tag = "schedule_to_day",
        ) { picking = false }
    }
    val start = picking
    if (start != null && from != null && to != null) {
        DatePicker(if (start) from else to, onDismiss = { picking = null }) { day ->
            update {
                if (start) {
                    copy(
                        fromDay = day,
                        toDay = maxOf(day, to),
                    )
                } else {
                    copy(fromDay = minOf(day, from), toDay = day)
                }
            }
        }
    }
}

@Composable
private fun DatePicker(day: Long, onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val context = LocalContext.current
    val pick by rememberUpdatedState(onPick)
    val dismiss by rememberUpdatedState(onDismiss)
    DisposableEffect(day) {
        val shown = LocalDate.ofEpochDay(day)
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth -> pick(LocalDate.of(year, month + 1, dayOfMonth).toEpochDay()) },
            shown.year,
            shown.monthValue - 1,
            shown.dayOfMonth,
        )
        dialog.setOnDismissListener { dismiss() }
        dialog.show()
        onDispose {
            dialog.setOnDismissListener(null)
            dialog.dismiss()
        }
    }
}

private const val TIME_STEP = 30
private const val SECONDS_PER_MINUTE = 60L
private const val DEFAULT_RANGE_DAYS = 30L
