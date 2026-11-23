package com.runora.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.NEXT_DATE
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.TestFixtures.seedPlannedDay
import com.runora.app.domain.AppClock
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.model.ErrorCode
import com.runora.app.model.TaskInput
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetActionTest : RepositoryTest() {
    @Test
    fun completionIsIdempotentWithoutActivity() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val original = repository.loadTodayTasks(PLAN_DATE).value()
        val otherReader = RoomPlannerRepository(database, clock)
        assertEquals(3, original.taskCount)
        assertEquals(1, original.completedTaskCount)
        assertEquals(listOf(fixture.tasks[0], fixture.tasks[2]), original.incompleteTasks.map { it.id })

        repeat(2) { repository.completeTodayTask(fixture.tasks[0], PLAN_DATE).value() }

        val expected = original.copy(completedTaskCount = 2, incompleteTasks = original.incompleteTasks.drop(1))
        assertEquals(expected, repository.loadTodayTasks(PLAN_DATE).value())
        assertEquals(expected, otherReader.loadTodayTasks(PLAN_DATE).value())
    }

    @Test
    fun rejectsPreviousDayAndMovedTask() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val id = fixture.tasks.first()
        clock.date = NEXT_DATE
        assertEquals(0, repository.loadTodayTasks(clock.today()).value().taskCount)
        repository.completeTodayTask(id, PLAN_DATE).assertFailure(ErrorCode.STALE_WIDGET_ACTION)
        assertFalse(requireNotNull(repository.loadTask(id).value()).isCompleted)
    }

    @Test
    fun rejectsMovedTaskOnRenderedDay() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val id = fixture.tasks.first()
        repository.updateTaskDetails(id, TaskInput("Prezentácia", NEXT_DATE, null)).value()
        repository.completeTodayTask(id, PLAN_DATE).assertFailure(ErrorCode.STALE_WIDGET_ACTION)
        assertFalse(requireNotNull(repository.loadTask(id).value()).isCompleted)
        assertEquals(listOf(id), repository.loadTodayTasks(NEXT_DATE).value().incompleteTasks.map { it.id })
    }

    @Test
    fun rejectsDeletedTarget() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val id = fixture.tasks.first()
        repository.deleteTask(id).value()
        repository.completeTodayTask(id, PLAN_DATE).assertFailure(ErrorCode.NOT_FOUND)
        assertNull(repository.loadTask(id).value())
        assertEquals(2, repository.loadTodayTasks(PLAN_DATE).value().taskCount)
    }

    @Test
    fun rechecksLocalDateImmediatelyBeforeWrite() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val id = fixture.tasks.first()
        val dates = listOf(PLAN_DATE, NEXT_DATE).iterator()
        val rollover = object : AppClock {
            override fun today() = dates.next()
            override fun nowMillis() = clock.nowMillis()
        }
        RoomPlannerRepository(database, rollover).completeTodayTask(id, PLAN_DATE)
            .assertFailure(ErrorCode.STALE_WIDGET_ACTION)
        assertFalse(requireNotNull(repository.loadTask(id).value()).isCompleted)
    }
}
