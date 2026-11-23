package com.runora.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.NEXT_DATE
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.domain.SystemAppClock
import com.runora.app.model.ActivityInput
import com.runora.app.model.TaskInput
import java.time.Clock
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DateRepositoryTest : RepositoryTest() {
    @Test
    fun zoneChangeDoesNotRewriteRows() = runBlocking {
        var zone = ZoneId.of("UTC")
        val instant = Instant.parse("2026-11-19T23:30:00Z")
        val clock = SystemAppClock(Clock.fixed(instant, ZoneOffset.UTC)) { zone }
        val repository = RoomPlannerRepository(database, clock)
        val id = repository.createActivity(ActivityInput("Škola", PLAN_DATE, LocalTime.of(9, 0), null)).value()
        val task = repository.createTask(TaskInput("Prezentácia", PLAN_DATE, null)).value()
        assertEquals(PLAN_DATE, clock.today())
        assertEquals(task, repository.loadTodayTasks(clock.today()).value().incompleteTasks.single().id)
        val original = database.activities().find(id)

        zone = ZoneId.of("Europe/Bratislava")
        assertEquals(NEXT_DATE, clock.today())
        assertEquals(0, repository.loadTodayTasks(clock.today()).value().taskCount)
        assertEquals(original, database.activities().find(id))
        val activity = repository.observeDay(PLAN_DATE).first().value().activities.single()
        assertEquals(id, activity.id)
        assertEquals(PLAN_DATE, activity.date)
        assertEquals(LocalTime.of(9, 0), activity.startTime)
        assertEquals(instant.toEpochMilli(), activity.createdAt)
    }
}
