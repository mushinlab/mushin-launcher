package com.mushinlab.launcher.core.model

import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Test

class SpaceScheduleTest {
    private val work = SpaceSchedule(enabled = true, spaceId = 2, startMinute = 9 * 60, endMinute = 18 * 60)
    private val mondayNoon = LocalDateTime.of(2026, 12, 7, 12, 0)
    private val tenMinutes = 10 * SpaceSchedule.MINUTE_MS

    @Test
    fun AC_84_1_returnsToTheScheduledSpaceAfterTheIdleTimeInsideItsHoursAndDays() {
        assertThat(work.returnTo(mondayNoon, tenMinutes, currentId = 1)).isEqualTo(2)
        assertThat(work.returnTo(mondayNoon, tenMinutes - 1, currentId = 1)).isNull()
        assertThat(work.returnTo(mondayNoon, tenMinutes, currentId = 2)).isNull()
        assertThat(work.returnTo(mondayNoon.withHour(18), tenMinutes, currentId = 1)).isNull()
        assertThat(work.returnTo(mondayNoon.withHour(8).withMinute(59), tenMinutes, currentId = 1)).isNull()
        assertThat(work.returnTo(mondayNoon.plusDays(5), tenMinutes, currentId = 1)).isNull()
        assertThat(work.copy(enabled = false).returnTo(mondayNoon, tenMinutes, currentId = 1)).isNull()
        assertThat(work.copy(spaceId = null).returnTo(mondayNoon, tenMinutes, currentId = 1)).isNull()
    }

    @Test
    fun AC_84_1_theIdleTimeIsAdjustable() {
        val quick = work.copy(idleMinutes = 2)
        assertThat(quick.returnTo(mondayNoon, 2 * SpaceSchedule.MINUTE_MS, currentId = 1)).isEqualTo(2)
        assertThat(SpaceSchedule().idleMinutes).isEqualTo(10)
    }

    @Test
    fun AC_84_2_hoursMayCrossMidnightAndEqualHoursMeanTheWholeDay() {
        val night = work.copy(startMinute = 22 * 60, endMinute = 6 * 60, days = SpaceSchedule.ALL_DAYS)
        assertThat(night.covers(mondayNoon.withHour(23))).isTrue()
        assertThat(night.covers(mondayNoon.withHour(5))).isTrue()
        assertThat(night.covers(mondayNoon)).isFalse()
        assertThat(work.copy(endMinute = work.startMinute).covers(mondayNoon.withHour(3))).isTrue()
    }

    @Test
    fun AC_84_2_aDateRangeLimitsTheScheduleInclusively() {
        val day = LocalDate.of(2026, 12, 7).toEpochDay()
        val ranged = work.copy(fromDay = day, toDay = day + 1)
        assertThat(ranged.covers(mondayNoon)).isTrue()
        assertThat(ranged.covers(mondayNoon.plusDays(1))).isTrue()
        assertThat(ranged.covers(mondayNoon.minusDays(7))).isFalse()
        assertThat(ranged.covers(mondayNoon.plusDays(7))).isFalse()
    }

    @Test
    fun encodedScheduleRoundTripsAndDamageGivesTheDefault() {
        val full = work.copy(days = setOf(6, 7), idleMinutes = 25, fromDay = 20_000, toDay = 20_010)
        assertThat(SpaceSchedule.decode(SpaceSchedule.encode(full))).isEqualTo(full)
        assertThat(SpaceSchedule.decode(SpaceSchedule.encode(SpaceSchedule()))).isEqualTo(SpaceSchedule())
        assertThat(SpaceSchedule.decode(null)).isEqualTo(SpaceSchedule())
        assertThat(SpaceSchedule.decode("garbage")).isEqualTo(SpaceSchedule())
        assertThat(SpaceSchedule.decode("true;2;9999;-1;;500;;").idleMinutes).isEqualTo(SpaceSchedule.IDLE_MAX)
        assertThat(SpaceSchedule.decode("true;2;9999;-1;;500;;").days).isEqualTo(SpaceSchedule.WORK_DAYS)
    }
}
