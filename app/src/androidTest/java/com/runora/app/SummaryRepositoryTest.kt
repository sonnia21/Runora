package com.runora.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.NEXT_DATE
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.TestFixtures.seedPlannedDay
import com.runora.app.domain.DateRules
import com.runora.app.model.DaySnapshot
import com.runora.app.model.DaySummary
import com.runora.app.model.ErrorCode
import com.runora.app.model.FieldError
import com.runora.app.model.MoveDirection
import com.runora.app.model.TaskInput
import com.runora.app.model.WorkoutSummary
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SummaryRepositoryTest : RepositoryTest() {
    @Test
    fun countsDoNotMultiply() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val workout = WorkoutSummary(fixture.workout, "Horná časť tela", false)
        val planned = DaySummary(PLAN_DATE, 2, 3, 1, workout, 4)
        val empty = DaySummary(NEXT_DATE, 0, 0, 0, null, 0)
        val snapshots = Channel<List<DaySummary>>(Channel.UNLIMITED)
        val collector = launch {
            repository.observeSummaries(PLAN_DATE, NEXT_DATE.plusDays(1)).collect {
                snapshots.send(it.value())
            }
        }
        try {
            assertEquals(listOf(planned, empty), withTimeout(5_000) { snapshots.receive() })

            repository.setTaskCompleted(fixture.tasks[0], true).value()
            snapshots.awaitSnapshot(listOf(planned.copy(completedTaskCount = 2), empty))

            repository.updateTaskDetails(fixture.tasks[2], TaskInput("Čítať", NEXT_DATE, null)).value()
            snapshots.awaitSnapshot(
                listOf(planned.copy(taskCount = 2, completedTaskCount = 2), empty.copy(taskCount = 1)),
            )
        } finally {
            collector.cancel()
        }
        Unit
    }

    @Test
    fun daySnapshotObservesExerciseOrderAndCascade() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val snapshots = Channel<DaySnapshot>(Channel.UNLIMITED)
        val collector = launch {
            repository.observeDay(PLAN_DATE).collect { snapshots.send(it.value()) }
        }
        try {
            val initial = withTimeout(5_000) { snapshots.receive() }
            val workout = requireNotNull(initial.workout)
            val (a, b, c) = workout.exercises
            assertEquals(fixture.exercises, listOf(a.id, b.id, c.id))

            repository.moveExercise(b.id, MoveDirection.UP).value()
            val reordered = workout.copy(exercises = listOf(b.copy(position = 0), a.copy(position = 1), c))
            snapshots.awaitSnapshot(initial.copy(workout = reordered))

            repository.deleteWorkout(fixture.workout).value()
            snapshots.awaitSnapshot(initial.copy(workout = null))
        } finally {
            collector.cancel()
        }
        Unit
    }

    @Test
    fun includesZeroDaysAndClipsSupportedRange() = runBlocking {
        val first = DateRules.firstDate
        val days = repository.observeSummaries(LocalDate.of(2025, 12, 29), LocalDate.of(2026, 1, 5)).first().value()
        assertEquals(List(4) { DaySummary(first.plusDays(it.toLong()), 0, 0, 0, null, 0) }, days)

        val last = DateRules.lastDate
        val finalDays = repository.observeSummaries(last, last.plusDays(4)).first().value()
        assertEquals(listOf(DaySummary(last, 0, 0, 0, null, 0)), finalDays)

        repository.observeSummaries(first, first.plusDays(43)).first()
            .assertFailure(ErrorCode.VALIDATION_FAILED, mapOf("endExclusive" to FieldError.OUT_OF_RANGE))
    }

    private suspend fun <T> Channel<T>.awaitSnapshot(expected: T) {
        withTimeout(5_000) {
            while (receive() != expected) {
                // Ignore an extra invalidation from an earlier commit.
            }
        }
    }
}
