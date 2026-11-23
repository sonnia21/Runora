package com.runora.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.TestFixtures.seedPlannedDay
import com.runora.app.model.ErrorCode
import com.runora.app.model.RepoResult
import com.runora.app.model.WorkoutCreateInput
import com.runora.app.model.WorkoutDetailsInput
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutRepositoryTest : RepositoryTest() {
    @Test
    fun concurrentCreateAllowsOne() = runBlocking {
        val start = CompletableDeferred<Unit>()
        val pending = listOf("Tréning A", "Tréning B").map { title ->
            async(Dispatchers.Default) {
                start.await()
                repository.createWorkout(WorkoutCreateInput(title, PLAN_DATE, null))
            }
        }
        start.complete(Unit)
        val results = pending.awaitAll()
        val winner = results.filterIsInstance<RepoResult.Success<String>>().single().value
        results.filterIsInstance<RepoResult.Failure>().single().assertFailure(ErrorCode.WORKOUT_EXISTS, entityId = winner)
        val day = PLAN_DATE.toEpochDay()
        assertEquals(listOf(winner), database.workouts().inRange(day, day + 1).map { it.id })
        val workout = requireNotNull(repository.loadWorkout(winner).value())
        assertFalse(workout.workout.isCompleted)
        assertEquals(0, workout.exercises.size)
    }

    @Test
    fun completeReopenAndCascade() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val id = fixture.workout
        val before = requireNotNull(repository.loadWorkout(id).value())
        val details = WorkoutDetailsInput("  Upravený tréning  ", "Poznámka")
        repository.setWorkoutCompleted(id, true).value()
        repository.updateWorkoutDetails(id, details).value()
        repository.setWorkoutCompleted(id, true).value()
        val completed = before.workout.copy(title = "Upravený tréning", note = details.note, isCompleted = true)
        assertEquals(completed, repository.loadWorkout(id).value()?.workout)
        repository.setWorkoutCompleted(id, false).value()
        assertEquals(completed.copy(isCompleted = false), repository.loadWorkout(id).value()?.workout)

        repository.deleteWorkout(id).value()
        assertNull(repository.loadWorkout(id).value())
        fixture.exercises.forEach { assertNull(repository.loadExercise(it).value()) }
        val day = repository.observeDay(PLAN_DATE).first().value()
        assertNull(day.workout)
        assertEquals(fixture.activities, day.activities.map { it.id })
        assertEquals(fixture.tasks.toSet(), day.tasks.map { it.id }.toSet())
        assertEquals(fixture.meals, day.meals.map { it.id })
        repository.updateWorkoutDetails(id, details).assertFailure(ErrorCode.NOT_FOUND)
        repository.deleteWorkout(id).assertFailure(ErrorCode.NOT_FOUND)
    }
}
