package com.runora.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.model.ExerciseInput
import com.runora.app.model.MoveDirection
import com.runora.app.model.WorkoutCreateInput
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExerciseRepositoryTest {
    @Test
    fun reorderDeleteAndReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "step2-exercise-order-test.db"
        context.deleteDatabase(name)
        fun open() = Room.databaseBuilder(context, RunoraDatabase::class.java, name).build()

        val clock = TestFixtures.TestClock()
        try {
            val (workoutId, expected) = open().useDatabase { database ->
                val repository = RoomPlannerRepository(database, clock)
                val workout = repository.createWorkout(WorkoutCreateInput("Tréning", PLAN_DATE, null)).value()
                val first = repository.createExercise(workout, ExerciseInput("A", 3, 10, null)).value()
                val second = repository.createExercise(workout, ExerciseInput("B", 4, 8, 2_550)).value()
                val third = repository.createExercise(workout, ExerciseInput("C", 2, 12, 0)).value()

                repository.moveExercise(first, MoveDirection.UP).value()
                repository.moveExercise(third, MoveDirection.DOWN).value()
                val initial = requireNotNull(repository.loadWorkout(workout).value()).exercises
                assertEquals(listOf(first, second, third), initial.map { it.id })
                assertEquals(listOf(0, 1, 2), initial.map { it.position })

                repository.moveExercise(first, MoveDirection.DOWN).value()
                repository.moveExercise(third, MoveDirection.UP).value()
                val reordered = requireNotNull(repository.loadWorkout(workout).value()).exercises
                assertEquals(listOf(second, third, first), reordered.map { it.id })
                assertEquals(listOf(0, 1, 2), reordered.map { it.position })
                repository.deleteExercise(second).value()
                assertNull(repository.loadExercise(second).value())
                val remaining = requireNotNull(repository.loadWorkout(workout).value()).exercises
                assertEquals(listOf(third, first), remaining.map { it.id })
                assertEquals(listOf(0, 1), remaining.map { it.position })

                val unmodified = requireNotNull(repository.loadExercise(first).value())
                repository.updateExercise(first, ExerciseInput("  A2  ", 999, 1, 99_999)).value()
                assertEquals(
                    unmodified.copy(title = "A2", sets = 999, reps = 1, weightHundredthsKg = 99_999),
                    repository.loadExercise(first).value(),
                )
                repository.updateExercise(first, ExerciseInput("A2", 999, 1, null)).value()
                val final = requireNotNull(repository.loadWorkout(workout).value()).exercises
                assertEquals(listOf(third, first), final.map { it.id })
                assertEquals(listOf(0, 1), final.map { it.position })
                assertEquals(listOf(0, null), final.map { it.weightHundredthsKg })
                workout to final
            }

            open().useDatabase {
                assertEquals(expected, RoomPlannerRepository(it, clock).loadWorkout(workoutId).value()?.exercises)
            }
        } finally {
            context.deleteDatabase(name)
        }
        Unit
    }
}
