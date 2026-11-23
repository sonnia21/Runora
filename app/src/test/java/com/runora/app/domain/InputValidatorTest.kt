package com.runora.app.domain

import com.runora.app.model.ActivityInput
import com.runora.app.model.ExerciseInput
import com.runora.app.model.FieldError
import com.runora.app.model.MealDetailsInput
import com.runora.app.model.MealType
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorTest {
    @Test
    fun textNumbersAndDates() {
        val date = LocalDate.of(2026, 11, 19)
        val emoji = "🧙"
        val titleLimit = emoji.repeat(120)
        val noteLimit = emoji.repeat(2_000)
        assertTrue(InputValidator.validate(TaskInput("  $titleLimit  ", date, " $noteLimit ")).isEmpty())
        assertEquals(
            mapOf("title" to FieldError.TOO_LONG, "note" to FieldError.TOO_LONG),
            InputValidator.validate(TaskInput(titleLimit + emoji, date, noteLimit + emoji)),
        )
        assertEquals(mapOf("title" to FieldError.REQUIRED), InputValidator.validate(TaskInput(" \t ", date, null)))
        assertEquals("Plán", InputValidator.normalizeTitle("  Plán  "))
        assertEquals("line  one\nline two", InputValidator.normalizeNote("  line  one\nline two\t "))
        assertNull(InputValidator.normalizeNote(" \n\t "))

        listOf(1, 999).forEach {
            assertTrue(InputValidator.validate(ExerciseInput("Cvik", it, it, null)).isEmpty())
            assertEquals(RepoResult.Success(it), InputValidator.parseSets(it.toString()))
            assertEquals(RepoResult.Success(it), InputValidator.parseReps(it.toString()))
        }
        listOf(0, 1_000).forEach {
            assertEquals(
                mapOf("sets" to FieldError.OUT_OF_RANGE, "reps" to FieldError.OUT_OF_RANGE),
                InputValidator.validate(ExerciseInput("Cvik", it, it, 0)),
            )
            assertEquals(validationFailure("sets", FieldError.OUT_OF_RANGE), InputValidator.parseSets(it.toString()))
            assertEquals(validationFailure("reps", FieldError.OUT_OF_RANGE), InputValidator.parseReps(it.toString()))
        }
        assertEquals(validationFailure("sets", FieldError.INVALID_FORMAT), InputValidator.parseSets("1.5"))
        assertEquals(validationFailure("reps", FieldError.INVALID_FORMAT), InputValidator.parseReps("1,5"))
        assertEquals(validationFailure("sets", FieldError.REQUIRED), InputValidator.parseSets(" "))
        assertEquals(validationFailure("reps", FieldError.OUT_OF_RANGE), InputValidator.parseReps("2147483648"))
        assertTrue(InputValidator.validate(ExerciseInput("Cvik", 1, 1, 99_999)).isEmpty())
        assertEquals(
            mapOf("weight" to FieldError.OUT_OF_RANGE),
            InputValidator.validate(ExerciseInput("Cvik", 1, 1, 100_000)),
        )

        listOf("2026-01-01", "2028-02-29", "2100-12-31").forEach {
            assertTrue(InputValidator.validate(TaskInput("Úloha", LocalDate.parse(it), null)).isEmpty())
        }
        listOf("2025-12-31", "2101-01-01").forEach {
            assertEquals(
                mapOf("date" to FieldError.OUT_OF_RANGE),
                InputValidator.validate(TaskInput("Úloha", LocalDate.parse(it), null)),
            )
        }
        assertEquals(
            mapOf("startTime" to FieldError.INVALID_FORMAT),
            InputValidator.validate(ActivityInput("Aktivita", date, LocalTime.of(9, 0, 1), null)),
        )
        assertEquals(
            mapOf("time" to FieldError.INVALID_FORMAT),
            InputValidator.validate(MealDetailsInput("Jedlo", MealType.LUNCH, LocalTime.of(9, 0, 0, 1), null)),
        )
        assertTrue(InputValidator.validate(ActivityInput("Aktivita", date, LocalTime.MIDNIGHT, null)).isEmpty())
        assertTrue(InputValidator.validate(ActivityInput("Aktivita", date, LocalTime.of(23, 59), null)).isEmpty())
    }
}
