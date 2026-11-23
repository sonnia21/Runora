package com.runora.app

import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.OTHER_ID
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.TestFixtures.seedPlannedDay
import com.runora.app.data.local.entity.ExerciseEntity
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.data.repository.RoomPlannerRepository.MutationCheckpoint.AFTER_FIRST_POSITION_UPDATE
import com.runora.app.data.repository.RoomPlannerRepository.MutationCheckpoint.AFTER_WORKOUT_DELETE
import com.runora.app.model.ErrorCode
import com.runora.app.model.MoveDirection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionTest : RepositoryTest() {
    @Test
    fun failureRollsBackCascadeAndReorder() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val before = repository.observeDay(PLAN_DATE).first().value()
        val checkpoints = mutableListOf<RoomPlannerRepository.MutationCheckpoint>()
        val failing = RoomPlannerRepository(database, clock) {
            checkpoints.add(it)
            throw IllegalStateException("Injected transaction failure")
        }
        failing.deleteWorkout(fixture.workout).assertFailure(ErrorCode.STORAGE_FAILURE)
        assertEquals(before, repository.observeDay(PLAN_DATE).first().value())

        failing.moveExercise(fixture.exercises.last(), MoveDirection.UP).assertFailure(ErrorCode.STORAGE_FAILURE)
        assertEquals(before, repository.observeDay(PLAN_DATE).first().value())
        assertEquals(listOf(AFTER_WORKOUT_DELETE, AFTER_FIRST_POSITION_UPDATE), checkpoints)
    }

    @Test
    fun cancellationPropagatesAndRollsBack() = runBlocking {
        val fixture = seedPlannedDay(database, clock)
        val before = repository.loadWorkout(fixture.workout).value()
        val cancelled = RoomPlannerRepository(database, clock) { throw CancellationException("Injected cancellation") }
        val thrown = runCatching {
            cancelled.moveExercise(fixture.exercises.last(), MoveDirection.UP)
        }.exceptionOrNull()
        assertTrue(thrown is CancellationException)
        assertEquals(before, repository.loadWorkout(fixture.workout).value())
    }

    @Test
    fun foreignKeyRejectsOrphans() = runBlocking {
        val thrown = runCatching {
            database.exercises().insert(ExerciseEntity(OTHER_ID, TestFixtures.MISSING_ID, "Cvik", 3, 10, 0, 0, 0L))
        }.exceptionOrNull()
        assertTrue(thrown is SQLiteConstraintException)
        assertNull(repository.loadExercise(OTHER_ID).value())
    }
}
