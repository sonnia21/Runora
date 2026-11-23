package com.runora.app

import androidx.room.withTransaction
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.local.entity.ActivityEntity
import com.runora.app.data.local.entity.ExerciseEntity
import com.runora.app.data.local.entity.MealEntity
import com.runora.app.data.local.entity.TaskEntity
import com.runora.app.data.local.entity.WorkoutEntity
import com.runora.app.data.local.mappers.toMinuteOfDay
import com.runora.app.domain.AppClock
import com.runora.app.model.ErrorCode
import com.runora.app.model.FieldError
import com.runora.app.model.MealType
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.atomic.AtomicLong
import org.junit.Assert.assertEquals

internal object TestFixtures {
    val PLAN_DATE: LocalDate = LocalDate.of(2026, 11, 19)
    val NEXT_DATE: LocalDate = PLAN_DATE.plusDays(1)
    const val MISSING_ID = "00000000-0000-4000-8000-000000000001"
    const val OTHER_ID = "00000000-0000-4000-8000-000000000002"
    const val INVALID_ID = "1-2-3-4-5"

    private const val SCHOOL_ID = "00000000-0000-4000-8000-000000000010"
    private const val WALK_ID = "00000000-0000-4000-8000-000000000011"
    private const val PRESENTATION_ID = "00000000-0000-4000-8000-000000000012"
    private const val SHOPPING_ID = "00000000-0000-4000-8000-000000000013"
    private const val READING_ID = "00000000-0000-4000-8000-000000000014"
    private const val WORKOUT_ID = "00000000-0000-4000-8000-000000000015"
    private const val EXERCISE_A_ID = "00000000-0000-4000-8000-000000000016"
    private const val EXERCISE_B_ID = "00000000-0000-4000-8000-000000000017"
    private const val EXERCISE_C_ID = "00000000-0000-4000-8000-000000000018"
    private const val BREAKFAST_ID = "00000000-0000-4000-8000-000000000019"
    private const val LUNCH_ID = "00000000-0000-4000-8000-000000000020"
    private const val TIMED_SNACK_ID = "00000000-0000-4000-8000-000000000021"
    private const val UNTIMED_SNACK_ID = "00000000-0000-4000-8000-000000000022"

    class TestClock : AppClock {
        private val timestamp = AtomicLong(Instant.parse("2026-11-19T10:00:00Z").toEpochMilli())
        @Volatile var date: LocalDate = PLAN_DATE

        override fun today(): LocalDate = date
        override fun nowMillis(): Long = timestamp.getAndIncrement()
    }

    data class PlannedDay(
        val activities: List<String>,
        val tasks: List<String>,
        val workout: String,
        val exercises: List<String>,
        val meals: List<String>,
    )

    suspend fun seedPlannedDay(database: RunoraDatabase, clock: TestClock): PlannedDay =
        database.withTransaction {
            val date = PLAN_DATE.toEpochDay()
            val activities = database.activities()
            activities.insert(
                ActivityEntity(SCHOOL_ID, date, LocalTime.of(9, 0).toMinuteOfDay(), "Škola", null, clock.nowMillis()),
            )
            activities.insert(
                ActivityEntity(WALK_ID, date, LocalTime.of(18, 0).toMinuteOfDay(), "Prechádzka", null, clock.nowMillis()),
            )

            val tasks = database.tasks()
            tasks.insert(TaskEntity(PRESENTATION_ID, date, "Prezentácia", null, false, clock.nowMillis()))
            tasks.insert(TaskEntity(SHOPPING_ID, date, "Nakúpiť", null, true, clock.nowMillis()))
            tasks.insert(TaskEntity(READING_ID, date, "Čítať", null, false, clock.nowMillis()))

            val workout = WorkoutEntity(WORKOUT_ID, date, "Horná časť tela", null, false, clock.nowMillis())
            check(database.workouts().insertIfUnique(workout) != -1L)
            val exercises = database.exercises()
            exercises.insert(ExerciseEntity(EXERCISE_A_ID, WORKOUT_ID, "A", 3, 10, null, 0, clock.nowMillis()))
            exercises.insert(ExerciseEntity(EXERCISE_B_ID, WORKOUT_ID, "B", 4, 8, 2_550, 1, clock.nowMillis()))
            exercises.insert(ExerciseEntity(EXERCISE_C_ID, WORKOUT_ID, "C", 2, 12, 0, 2, clock.nowMillis()))

            val meals = database.meals()
            meals.insert(
                MealEntity(
                    BREAKFAST_ID, date, "Raňajky", MealType.BREAKFAST.name,
                    LocalTime.of(7, 0).toMinuteOfDay(), null, clock.nowMillis(),
                ),
            )
            meals.insert(
                MealEntity(
                    LUNCH_ID, date, "Obed", MealType.LUNCH.name,
                    LocalTime.of(12, 0).toMinuteOfDay(), null, clock.nowMillis(),
                ),
            )
            meals.insert(
                MealEntity(
                    TIMED_SNACK_ID, date, "Olovrant", MealType.SNACK.name,
                    LocalTime.of(15, 0).toMinuteOfDay(), null, clock.nowMillis(),
                ),
            )
            meals.insert(MealEntity(UNTIMED_SNACK_ID, date, "Desiata", MealType.SNACK.name, null, null, clock.nowMillis()))

            PlannedDay(
                activities = listOf(SCHOOL_ID, WALK_ID),
                tasks = listOf(PRESENTATION_ID, SHOPPING_ID, READING_ID),
                workout = WORKOUT_ID,
                exercises = listOf(EXERCISE_A_ID, EXERCISE_B_ID, EXERCISE_C_ID),
                meals = listOf(BREAKFAST_ID, LUNCH_ID, TIMED_SNACK_ID, UNTIMED_SNACK_ID),
            )
        }
}

internal fun <T> RepoResult<T>.value(): T = when (this) {
    is RepoResult.Success -> value
    is RepoResult.Failure -> error("Expected Success, got $error")
}

internal inline fun <T> RunoraDatabase.useDatabase(block: (RunoraDatabase) -> T): T =
    try {
        block(this)
    } finally {
        close()
    }

internal fun RepoResult<*>.assertFailure(
    code: ErrorCode,
    fields: Map<String, FieldError> = emptyMap(),
    entityId: String? = null,
) {
    assertEquals(RepoResult.Failure(RepoError(code, fields, entityId)), this)
}
