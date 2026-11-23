package com.runora.app

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.INVALID_ID
import com.runora.app.TestFixtures.MISSING_ID
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.domain.DateRules
import com.runora.app.model.ActivityInput
import com.runora.app.model.ErrorCode
import com.runora.app.model.ExerciseInput
import com.runora.app.model.FieldError
import com.runora.app.model.MealDetailsInput
import com.runora.app.model.MealType
import com.runora.app.model.MoveDirection
import com.runora.app.model.TaskInput
import com.runora.app.model.WorkoutCreateInput
import com.runora.app.model.WorkoutDetailsInput
import java.time.LocalTime
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositoryContractTest {
    @Test
    fun validationAndFailurePrecedence() = runBlocking {
        val queryCount = AtomicInteger()
        val callback = object : RoomDatabase.QueryCallback {
            override fun onQuery(sqlQuery: String, bindArgs: List<Any?>) {
                queryCount.incrementAndGet()
            }
        }
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            RunoraDatabase::class.java,
        ).setQueryCallback(callback, Executor { it.run() }).build()
        database.useDatabase {
            val clock = TestFixtures.TestClock()
            val repository = RoomPlannerRepository(database, clock)
            val unsupported = DateRules.firstDate.minusDays(1)
            val activity = ActivityInput("Škola", PLAN_DATE, LocalTime.of(9, 0), null)
            val task = TaskInput("Prezentácia", PLAN_DATE, null)
            val workout = WorkoutCreateInput("Tréning", PLAN_DATE, null)
            val workoutDetails = WorkoutDetailsInput(workout.title, workout.note)
            val exercise = ExerciseInput("Cvik", 3, 10, null)
            val meal = MealDetailsInput("Obed", MealType.LUNCH, null, null)

            repository.updateActivity(INVALID_ID, ActivityInput(" ", unsupported, LocalTime.of(9, 0, 1), "a".repeat(2_001)))
                .assertFailure(
                    ErrorCode.VALIDATION_FAILED,
                    mapOf(
                        "id" to FieldError.INVALID_FORMAT, "title" to FieldError.REQUIRED, "note" to FieldError.TOO_LONG,
                        "date" to FieldError.OUT_OF_RANGE, "startTime" to FieldError.INVALID_FORMAT,
                    ),
                )
            repository.createExercise(INVALID_ID, exercise.copy(sets = 0, reps = 1_000, weightHundredthsKg = -1))
                .assertFailure(
                    ErrorCode.VALIDATION_FAILED,
                    mapOf(
                        "workoutId" to FieldError.INVALID_FORMAT, "sets" to FieldError.OUT_OF_RANGE,
                        "reps" to FieldError.OUT_OF_RANGE, "weight" to FieldError.OUT_OF_RANGE,
                    ),
                )
            repository.loadTask(INVALID_ID).assertFailure(ErrorCode.VALIDATION_FAILED, mapOf("id" to FieldError.INVALID_FORMAT))
            repository.observeDay(unsupported).first()
                .assertFailure(ErrorCode.VALIDATION_FAILED, mapOf("date" to FieldError.OUT_OF_RANGE))
            repository.completeTodayTask(INVALID_ID, unsupported).assertFailure(
                ErrorCode.VALIDATION_FAILED,
                mapOf("id" to FieldError.INVALID_FORMAT, "expectedDate" to FieldError.OUT_OF_RANGE),
            )
            assertEquals(0, queryCount.get())

            val fixture = TestFixtures.seedPlannedDay(database, clock)
            val original = repository.observeDay(PLAN_DATE).first().value()
            assertNull(repository.loadActivity(MISSING_ID).value())
            assertNull(repository.loadTask(MISSING_ID).value())
            assertNull(repository.loadWorkout(MISSING_ID).value())
            assertNull(repository.loadExercise(MISSING_ID).value())
            assertNull(repository.loadMeal(MISSING_ID).value())

            repository.updateActivity(MISSING_ID, activity.copy(title = " ")).assertFailure(
                ErrorCode.VALIDATION_FAILED, mapOf("title" to FieldError.REQUIRED),
            )
            repository.createWorkout(workout.copy(title = " ")).assertFailure(
                ErrorCode.VALIDATION_FAILED, mapOf("title" to FieldError.REQUIRED),
            )
            repository.createWorkout(workout).assertFailure(ErrorCode.WORKOUT_EXISTS, entityId = fixture.workout)
            listOf(
                repository.updateActivity(MISSING_ID, activity),
                repository.updateTaskDetails(MISSING_ID, task),
                repository.setTaskCompleted(MISSING_ID, true),
                repository.completeTodayTask(MISSING_ID, PLAN_DATE),
                repository.updateWorkoutDetails(MISSING_ID, workoutDetails),
                repository.setWorkoutCompleted(MISSING_ID, true),
                repository.createExercise(MISSING_ID, exercise),
                repository.updateExercise(MISSING_ID, exercise),
                repository.moveExercise(MISSING_ID, MoveDirection.UP),
                repository.updateMealDetails(MISSING_ID, meal),
                repository.deleteActivity(MISSING_ID),
                repository.deleteTask(MISSING_ID),
                repository.deleteWorkout(MISSING_ID),
                repository.deleteExercise(MISSING_ID),
                repository.deleteMeal(MISSING_ID),
            ).forEach { it.assertFailure(ErrorCode.NOT_FOUND) }
            assertEquals(original, repository.observeDay(PLAN_DATE).first().value())
        }
    }

    @Test
    fun readFailureIsNotAnEmptySnapshot() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            RunoraDatabase::class.java,
        ).addCallback(object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                error("Injected open failure")
            }
        }).build()
        database.useDatabase {
            val repository = RoomPlannerRepository(database, TestFixtures.TestClock())
            withTimeout(5_000) {
                repository.loadTodayTasks(PLAN_DATE).assertFailure(ErrorCode.STORAGE_FAILURE)
                repository.observeDay(PLAN_DATE).first().assertFailure(ErrorCode.STORAGE_FAILURE)
                repository.observeSummaries(PLAN_DATE, PLAN_DATE.plusDays(1)).first()
                    .assertFailure(ErrorCode.STORAGE_FAILURE)
            }
        }
    }
}
