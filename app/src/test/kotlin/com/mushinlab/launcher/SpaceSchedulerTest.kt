package com.mushinlab.launcher

import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.core.model.SpaceSchedule
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.Test

class SpaceSchedulerTest {
    private var now = LocalDateTime.of(2026, 12, 7, 12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
    private var current: Long? = 1
    private var home = true
    private val switched = mutableListOf<Long>()
    private val schedule = SpaceSchedule(enabled = true, spaceId = 2, startMinute = 9 * 60, endMinute = 18 * 60)
    private val scheduler = SpaceScheduler(
        schedule = { schedule },
        currentId = { current },
        atHome = { home },
        switchTo = { switched += it },
        clock = { now },
        zone = { ZoneOffset.UTC },
    )

    @Test
    fun AC_84_3_returnsAfterTheIdleTimeSinceTheLastTouch() {
        now += 9 * SpaceSchedule.MINUTE_MS
        scheduler.touched()
        now += 9 * SpaceSchedule.MINUTE_MS
        scheduler.check()
        assertThat(switched).isEmpty()
        now += SpaceSchedule.MINUTE_MS
        scheduler.check()
        assertThat(switched).containsExactly(2L)
    }

    @Test
    fun AC_84_3_staysPutWhileSettingsEditingOrAnOverlayIsOpen() {
        now += 30 * SpaceSchedule.MINUTE_MS
        home = false
        scheduler.check()
        assertThat(switched).isEmpty()
        home = true
        current = 2
        scheduler.check()
        assertThat(switched).isEmpty()
    }
}
