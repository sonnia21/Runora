package com.runora.app.domain

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class AppClockTest {
    @Test
    fun zoneChangeKeepsPlanLocal() {
        val instant = Instant.parse("2026-11-19T23:30:00Z")
        var zone = ZoneId.of("UTC")
        val clock = SystemAppClock(Clock.fixed(instant, ZoneOffset.UTC)) { zone }
        val planDate = LocalDate.of(2026, 11, 19)
        val planTime = LocalTime.of(9, 0)
        val planEpochDay = planDate.toEpochDay()
        val planMinute = planTime.toSecondOfDay() / 60

        assertEquals(planDate, clock.today())
        zone = ZoneId.of("Europe/Bratislava")
        assertEquals(planDate.plusDays(1), clock.today())
        assertEquals(instant.toEpochMilli(), clock.nowMillis())
        assertEquals(planDate, LocalDate.ofEpochDay(planEpochDay))
        assertEquals(planTime, LocalTime.ofSecondOfDay(planMinute * 60L))
    }
}
