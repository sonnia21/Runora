package com.runora.app.domain

import com.runora.app.model.ActivityInput
import com.runora.app.model.ErrorCode
import com.runora.app.model.ExerciseInput
import com.runora.app.model.FieldError
import com.runora.app.model.MealCreateInput
import com.runora.app.model.MealDetailsInput
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import com.runora.app.model.WorkoutCreateInput
import com.runora.app.model.WorkoutDetailsInput
import java.time.LocalDate
import java.time.LocalTime

object InputValidator {
    const val MAX_WEIGHT_HUNDREDTHS_KG = 99_999
    private const val MAX_TITLE_LENGTH = 120
    private const val MAX_NOTE_LENGTH = 2_000
    private val countRange = 1..999
    private val integerFormat = Regex("[+-]?[0-9]+")
    private val uuidFormat = Regex(
        "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}",
        RegexOption.IGNORE_CASE,
    )

    fun normalizeTitle(title: String): String = title.trim()

    fun normalizeNote(note: String?): String? = note?.trim()?.takeIf { it.isNotEmpty() }

    fun validate(input: ActivityInput): Map<String, FieldError> = buildMap {
        checkText(input.title, input.note)
        checkDate(input.date)
        checkTime(input.startTime, "startTime")
    }

    fun validate(input: TaskInput): Map<String, FieldError> = buildMap {
        checkText(input.title, input.note)
        checkDate(input.date)
    }

    fun validate(input: WorkoutCreateInput): Map<String, FieldError> = buildMap {
        checkText(input.title, input.note)
        checkDate(input.date)
    }

    fun validate(input: WorkoutDetailsInput): Map<String, FieldError> = buildMap {
        checkText(input.title, input.note)
    }

    fun validate(input: ExerciseInput): Map<String, FieldError> = buildMap {
        checkText(input.title, null)
        countError(input.sets)?.let { put("sets", it) }
        countError(input.reps)?.let { put("reps", it) }
        val weight = input.weightHundredthsKg
        if (weight != null && weight !in 0..MAX_WEIGHT_HUNDREDTHS_KG) {
            put("weight", FieldError.OUT_OF_RANGE)
        }
    }

    fun validate(input: MealCreateInput): Map<String, FieldError> =
        validateMealFields(input.title, input.note, input.time, input.date)

    fun validate(input: MealDetailsInput): Map<String, FieldError> =
        validateMealFields(input.title, input.note, input.time)

    internal fun validateMealFields(
        title: String, note: String?, time: LocalTime?, date: LocalDate? = null,
    ): Map<String, FieldError> = buildMap {
        checkText(title, note)
        if (date != null) checkDate(date)
        checkTime(time, "time")
    }

    fun validateDate(date: LocalDate, field: String = "date"): Map<String, FieldError> =
        buildMap { checkDate(date, field) }

    fun validateId(id: String, field: String = "id"): Map<String, FieldError> =
        if (uuidFormat.matches(id)) emptyMap() else mapOf(field to FieldError.INVALID_FORMAT)

    fun parseSets(text: String): RepoResult<Int> = parseCount(text, "sets")

    fun parseReps(text: String): RepoResult<Int> = parseCount(text, "reps")

    private fun parseCount(text: String, field: String): RepoResult<Int> {
        val value = text.trim()
        if (value.isEmpty()) return validationFailure(field, FieldError.REQUIRED)
        if (!integerFormat.matches(value)) return validationFailure(field, FieldError.INVALID_FORMAT)

        val count = value.toIntOrNull()
        if (count == null || countError(count) != null) {
            return validationFailure(field, FieldError.OUT_OF_RANGE)
        }
        return RepoResult.Success(count)
    }

    private fun countError(value: Int): FieldError? =
        FieldError.OUT_OF_RANGE.takeUnless { value in countRange }

    private fun MutableMap<String, FieldError>.checkText(title: String, note: String?) {
        val normalizedTitle = normalizeTitle(title)
        val normalizedNote = normalizeNote(note)
        when {
            normalizedTitle.isEmpty() -> put("title", FieldError.REQUIRED)
            normalizedTitle.codePointCount(0, normalizedTitle.length) > MAX_TITLE_LENGTH ->
                put("title", FieldError.TOO_LONG)
        }
        if (normalizedNote != null &&
            normalizedNote.codePointCount(0, normalizedNote.length) > MAX_NOTE_LENGTH
        ) {
            put("note", FieldError.TOO_LONG)
        }
    }

    private fun MutableMap<String, FieldError>.checkDate(date: LocalDate, field: String = "date") {
        if (!DateRules.isSupported(date)) put(field, FieldError.OUT_OF_RANGE)
    }

    private fun MutableMap<String, FieldError>.checkTime(time: LocalTime?, field: String) {
        if (time != null && (time.second != 0 || time.nano != 0)) {
            put(field, FieldError.INVALID_FORMAT)
        }
    }
}

internal fun validationFailure(fields: Map<String, FieldError>): RepoResult.Failure =
    RepoResult.Failure(RepoError(ErrorCode.VALIDATION_FAILED, fields))

internal fun validationFailure(field: String, error: FieldError): RepoResult.Failure =
    validationFailure(mapOf(field to error))
