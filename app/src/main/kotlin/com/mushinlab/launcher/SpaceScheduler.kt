package com.mushinlab.launcher

import com.mushinlab.launcher.core.model.SpaceSchedule
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class SpaceScheduler(
    private val schedule: () -> SpaceSchedule?,
    private val currentId: () -> Long?,
    private val atHome: () -> Boolean,
    private val switchTo: (Long) -> Unit,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
    private var lastTouch = clock()

    fun touched() {
        lastTouch = clock()
    }

    fun check() {
        if (!atHome()) return
        val now = clock()
        val time = LocalDateTime.ofInstant(Instant.ofEpochMilli(now), zone())
        schedule()?.returnTo(time, now - lastTouch, currentId())?.let(switchTo)
    }
}
