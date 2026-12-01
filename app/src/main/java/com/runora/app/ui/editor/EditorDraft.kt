package com.runora.app.ui.editor

import androidx.lifecycle.SavedStateHandle
import com.runora.app.domain.InputValidator
import com.runora.app.domain.WeightParser
import com.runora.app.domain.validationFailure
import com.runora.app.model.ActivityInput
import com.runora.app.model.ExerciseInput
import com.runora.app.model.FieldError
import com.runora.app.model.MealType
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import com.runora.app.model.WorkoutCreateInput
import com.runora.app.model.WorkoutDetailsInput
import java.time.LocalDate
import java.time.LocalTime

internal enum class EditorKind { ACTIVITY, TASK, WORKOUT, EXERCISE, MEAL }

internal data class EditorDraft(
    val date: LocalDate,
    val title: String = "",
    val note: String = "",
    val startTime: LocalTime? = null,
    val mealType: MealType? = null,
    val sets: String = "",
    val reps: String = "",
    val weight: String = "",
) {
    fun taskInput() = TaskInput(title, date, note)

    fun activityInput(time: LocalTime) = ActivityInput(title, date, time, note)

    fun workoutDetails() = WorkoutDetailsInput(title, note)

    fun exerciseInput(): RepoResult<ExerciseInput> {
        val parsedSets = InputValidator.parseSets(sets)
        val parsedReps = InputValidator.parseReps(reps)
        val parsedWeight = WeightParser.parse(weight)
        val errors = InputValidator.validate(WorkoutDetailsInput(title, null)) + buildMap {
            for (result in listOf(parsedSets, parsedReps, parsedWeight)) {
                if (result is RepoResult.Failure) putAll(result.error.fields)
            }
        }
        if (errors.isNotEmpty()) return validationFailure(errors)
        return RepoResult.Success(
            ExerciseInput(
                title,
                (parsedSets as RepoResult.Success).value,
                (parsedReps as RepoResult.Success).value,
                (parsedWeight as RepoResult.Success).value,
            ),
        )
    }

    fun validate(kind: EditorKind, isExisting: Boolean): Map<String, FieldError> = when (kind) {
        EditorKind.TASK -> InputValidator.validate(taskInput())
        EditorKind.ACTIVITY -> {
            val time = startTime
            if (time == null) InputValidator.validate(taskInput()) + ("startTime" to FieldError.REQUIRED)
            else InputValidator.validate(activityInput(time))
        }
        EditorKind.WORKOUT -> if (isExisting) InputValidator.validate(workoutDetails())
            else InputValidator.validate(WorkoutCreateInput(title, date, note))
        EditorKind.MEAL -> {
            val fields = InputValidator.validateMealFields(title, note, startTime, date.takeUnless { isExisting })
            if (mealType == null) fields + ("type" to FieldError.REQUIRED) else fields
        }
        EditorKind.EXERCISE -> when (val input = exerciseInput()) {
            is RepoResult.Success -> emptyMap()
            is RepoResult.Failure -> input.error.fields
        }
    }
}

internal fun SavedStateHandle.writeDraft(key: String, draft: EditorDraft) {
    this["$key.date"] = draft.date.toEpochDay()
    this["$key.title"] = draft.title
    this["$key.note"] = draft.note
    this["$key.startMinute"] = draft.startTime?.let { it.hour * 60 + it.minute }
    this["$key.mealType"] = draft.mealType?.name
    this["$key.sets"] = draft.sets
    this["$key.reps"] = draft.reps
    this["$key.weight"] = draft.weight
}

internal fun SavedStateHandle.readDraft(key: String): EditorDraft? {
    val date = get<Long>("$key.date")?.let(LocalDate::ofEpochDay) ?: return null
    return EditorDraft(
        date = date,
        title = get<String>("$key.title").orEmpty(),
        note = get<String>("$key.note").orEmpty(),
        startTime = get<Int>("$key.startMinute")?.let { LocalTime.of(it / 60, it % 60) },
        mealType = MealType.entries.find { it.name == get<String>("$key.mealType") },
        sets = get<String>("$key.sets").orEmpty(),
        reps = get<String>("$key.reps").orEmpty(),
        weight = get<String>("$key.weight").orEmpty(),
    )
}

internal fun Int.displayWeight(): String =
    java.math.BigDecimal.valueOf(toLong(), 2).stripTrailingZeros().toPlainString().replace('.', ',')
