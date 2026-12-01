package com.runora.app.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import com.runora.app.R
import com.runora.app.model.Exercise
import com.runora.app.model.FieldError
import com.runora.app.model.MealType
import com.runora.app.model.MoveDirection
import com.runora.app.ui.components.EmptyMessage
import com.runora.app.ui.components.RunoraTextField
import com.runora.app.ui.components.SectionCard
import com.runora.app.ui.components.labelResource
import com.runora.app.ui.components.rememberSlovakContext
import com.runora.app.ui.theme.RunoraDimensions

@Composable
internal fun MealTypeField(
    type: MealType?,
    error: FieldError?,
    enabled: Boolean,
    focus: FocusRequester,
    onSelect: (MealType) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        EditorPickerField(
            label = stringResource(R.string.meal_type_field),
            value = stringResource(type?.labelResource() ?: R.string.choose_meal_type),
            onClick = {
                focusManager.clearFocus()
                expanded = true
            },
            enabled = enabled,
            modifier = Modifier.focusRequester(focus),
            fieldError = fieldMessage("type", error),
        )
        DropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            MealType.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.labelResource())) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    modifier = Modifier.sizeIn(minHeight = RunoraDimensions.touchTarget),
                )
            }
        }
    }
}

@Composable
internal fun ExerciseFields(
    state: EditorUiState,
    viewModel: PlanEditorViewModel,
    setsFocus: FocusRequester,
    repsFocus: FocusRequester,
    weightFocus: FocusRequester,
    enabled: Boolean,
) {
    val draft = checkNotNull(state.draft)
    RunoraTextField(
        value = draft.sets,
        onValueChange = viewModel::changeSets,
        label = stringResource(R.string.exercise_sets_field),
        modifier = Modifier.focusRequester(setsFocus),
        fieldError = fieldMessage("sets", state.fieldErrors["sets"]),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    RunoraTextField(
        value = draft.reps,
        onValueChange = viewModel::changeReps,
        label = stringResource(R.string.exercise_reps_field),
        modifier = Modifier.focusRequester(repsFocus),
        fieldError = fieldMessage("reps", state.fieldErrors["reps"]),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    RunoraTextField(
        value = draft.weight,
        onValueChange = viewModel::changeWeight,
        label = stringResource(R.string.exercise_weight_field),
        modifier = Modifier.focusRequester(weightFocus),
        fieldError = fieldMessage("weight", state.fieldErrors["weight"]),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}

@Composable
internal fun WorkoutExerciseList(
    exercises: List<Exercise>,
    viewModel: PlanEditorViewModel,
    enabled: Boolean,
) {
    val focusManager = LocalFocusManager.current
    SectionCard(stringResource(R.string.exercises), R.drawable.ic_workout) {
        if (exercises.isEmpty()) EmptyMessage(stringResource(R.string.empty_exercises))
        exercises.forEachIndexed { index, exercise ->
            key(exercise.id) {
                if (index > 0) HorizontalDivider()
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.requestEditExercise(exercise.id)
                    },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = RunoraDimensions.touchTarget),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(exercise.title, style = MaterialTheme.typography.bodyLarge)
                        Text(exerciseDescription(exercise), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(RunoraDimensions.grid)) {
                    MoveExerciseButton(exercise, MoveDirection.UP, enabled && index > 0, Modifier.weight(1f)) {
                        focusManager.clearFocus()
                        viewModel.moveExercise(exercise.id, MoveDirection.UP)
                    }
                    MoveExerciseButton(
                        exercise, MoveDirection.DOWN, enabled && index < exercises.lastIndex, Modifier.weight(1f),
                    ) {
                        focusManager.clearFocus()
                        viewModel.moveExercise(exercise.id, MoveDirection.DOWN)
                    }
                }
            }
        }
        OutlinedButton(
            onClick = {
                focusManager.clearFocus()
                viewModel.requestAddExercise()
            },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = RunoraDimensions.touchTarget),
            shape = MaterialTheme.shapes.medium,
        ) { Text(stringResource(R.string.add_exercise)) }
    }
}

@Composable
private fun exerciseDescription(exercise: Exercise): String {
    val resources = rememberSlovakContext().resources
    val sets = resources.getQuantityString(R.plurals.exercise_sets, exercise.sets, exercise.sets)
    val reps = resources.getQuantityString(R.plurals.exercise_reps, exercise.reps, exercise.reps)
    val counts = stringResource(R.string.exercise_counts, sets, reps)
    return exercise.weightHundredthsKg?.let {
        stringResource(R.string.exercise_counts_and_weight, counts, it.displayWeight())
    } ?: counts
}

@Composable
private fun MoveExerciseButton(
    exercise: Exercise,
    direction: MoveDirection,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val up = direction == MoveDirection.UP
    val description = stringResource(
        if (up) R.string.move_exercise_up_description else R.string.move_exercise_down_description,
        exercise.title,
    )
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.sizeIn(minHeight = RunoraDimensions.touchTarget)
            .semantics { contentDescription = description },
        shape = MaterialTheme.shapes.medium,
    ) { Text(stringResource(if (up) R.string.move_exercise_up else R.string.move_exercise_down)) }
}

@Composable
internal fun ExerciseDraftDialog(viewModel: PlanEditorViewModel) {
    val action = Modifier.fillMaxWidth().sizeIn(minHeight = RunoraDimensions.touchTarget)
    Dialog(onDismissRequest = viewModel::dismissConfirmation) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(RunoraDimensions.cardInset),
                verticalArrangement = Arrangement.spacedBy(RunoraDimensions.compactSpace),
            ) {
                Text(stringResource(R.string.workout_draft_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.workout_draft_message), style = MaterialTheme.typography.bodyMedium)
                Button(viewModel::saveAndOpenExercise, modifier = action, shape = MaterialTheme.shapes.medium) {
                    Text(stringResource(R.string.save_open_exercise))
                }
                TextButton(
                    onClick = viewModel::confirm,
                    modifier = action,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.discard_open_exercise)) }
                TextButton(viewModel::dismissConfirmation, modifier = action) {
                    Text(stringResource(R.string.keep_editing))
                }
            }
        }
    }
}
