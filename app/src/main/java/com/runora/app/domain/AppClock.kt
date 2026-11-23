package com.runora.app.domain

import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

interface AppClock {
    fun today(): LocalDate
    fun nowMillis(): Long
}

class SystemAppClock(
    private val clock: Clock = Clock.systemUTC(),
    private val zone: () -> ZoneId = { ZoneId.systemDefault() },
) : AppClock {
    override fun today(): LocalDate = clock.instant().atZone(zone()).toLocalDate()

    override fun nowMillis(): Long = clock.millis()
}
