package com.mushinlab.launcher.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LaunchHoursTest {
    @Test
    fun AC_84_6_launchesAreCountedPerHourAndTheBusiestHourIsTheEarliestMaximum() {
        val raw = listOf(9, 18, 18, 9, 7).fold("") { acc, hour -> LaunchHours.add(acc, hour) }
        val counts = LaunchHours.decode(raw)
        assertThat(counts).hasSize(LaunchHours.HOURS)
        assertThat(counts[9]).isEqualTo(2)
        assertThat(counts[18]).isEqualTo(2)
        assertThat(LaunchHours.busiest(counts)).isEqualTo(9)
    }

    @Test
    fun emptyOrDamagedValuesHaveNoBusiestHour() {
        assertThat(LaunchHours.busiest(LaunchHours.decode(""))).isNull()
        assertThat(LaunchHours.decode("1,2,x")).isEqualTo(List(LaunchHours.HOURS) { 0 })
        assertThat(LaunchHours.busiest(emptyList())).isNull()
    }
}
