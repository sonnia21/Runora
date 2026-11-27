package com.runora.app.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.runora.app.R
import com.runora.app.model.FieldError
import com.runora.app.ui.components.EmptyMessage
import com.runora.app.ui.components.ErrorMessage
import com.runora.app.ui.components.LoadingMessage
import com.runora.app.ui.components.RunoraConfirmationDialog
import com.runora.app.ui.components.RunoraDatePicker
import com.runora.app.ui.components.RunoraTextField
import com.runora.app.ui.components.ShortDateFormat
import com.runora.app.ui.components.displayTime
import com.runora.app.ui.theme.RunoraDimensions

@Composable
internal fun PlanEditorScreen(viewModel: PlanEditorViewModel, onFinish: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    BackHandler(onBack = viewModel::requestBack)
    LaunchedEffect(state.finished) {
        if (viewModel.consumeFinish()) onFinish()
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = RunoraDimensions.pageInset, vertical = RunoraDimensions.compactSpace),
        verticalArrangement = Arrangement.spacedBy(RunoraDimensions.sectionGap),
    ) {
        TextButton(
            onClick = {
                focusManager.clearFocus()
                viewModel.requestBack()
            },
            enabled = !state.isSaving,
            modifier = Modifier.sizeIn(minHeight = RunoraDimensions.touchTarget),
        ) {
            Text(stringResource(R.string.editor_back))
        }
        val heading = when (viewModel.kind) {
            EditorKind.ACTIVITY -> if (viewModel.isExisting) R.string.edit_activity else R.string.new_activity
            EditorKind.TASK -> if (viewModel.isExisting) R.string.edit_task else R.string.new_task
        }
        Text(
            stringResource(heading),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        when (state.read) {
            EditorRead.LOADING -> LoadingMessage(stringResource(R.string.editor_loading))
            EditorRead.ERROR -> ErrorMessage(stringResource(R.string.read_error), viewModel::retryRead)
            EditorRead.MISSING -> EditorProblem(stringResource(R.string.editor_missing))
            EditorRead.READY -> EditorFields(state, viewModel)
        }
    }

    val confirmation = state.confirmation
    if (confirmation != null) {
        val isDelete = confirmation == EditorConfirmation.DELETE
        val message = when {
            !isDelete -> R.string.discard_message
            viewModel.kind == EditorKind.ACTIVITY -> R.string.delete_activity_message
            else -> R.string.delete_task_message
        }
        RunoraConfirmationDialog(
            title = stringResource(if (isDelete) R.string.delete else R.string.discard_title),
            message = stringResource(message),
            confirmLabel = stringResource(if (isDelete) R.string.delete else R.string.discard),
            dismissLabel = stringResource(if (isDelete) R.string.cancel else R.string.keep_editing),
            onConfirm = viewModel::confirm,
            onDismiss = viewModel::dismissConfirmation,
            destructive = true,
        )
    }
}

@Composable
private fun EditorFields(state: EditorUiState, viewModel: PlanEditorViewModel) {
    val draft = checkNotNull(state.draft)
    val focusManager = LocalFocusManager.current
    val titleFocus = remember { FocusRequester() }
    val dateFocus = remember { FocusRequester() }
    val timeFocus = remember { FocusRequester() }
    val noteFocus = remember { FocusRequester() }
    var pickingDate by rememberSaveable { mutableStateOf(false) }
    var pickingTime by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isSaving && !state.finished

    LaunchedEffect(state.focusErrorRequest) {
        if (state.focusErrorRequest == 0) return@LaunchedEffect
        when {
            "title" in state.fieldErrors -> titleFocus.requestFocus()
            "date" in state.fieldErrors -> dateFocus.requestFocus()
            "startTime" in state.fieldErrors -> timeFocus.requestFocus()
            "note" in state.fieldErrors -> noteFocus.requestFocus()
        }
    }

    RunoraTextField(
        value = draft.title,
        onValueChange = viewModel::changeTitle,
        label = stringResource(R.string.editor_title_field),
        modifier = Modifier.focusRequester(titleFocus),
        fieldError = fieldMessage("title", state.fieldErrors["title"]),
        enabled = enabled,
    )
    EditorPickerField(
        label = stringResource(R.string.editor_date_field),
        value = draft.date.format(ShortDateFormat),
        onClick = {
            focusManager.clearFocus()
            pickingDate = true
        },
        enabled = enabled,
        modifier = Modifier.focusRequester(dateFocus),
        fieldError = fieldMessage("date", state.fieldErrors["date"]),
    )
    if (viewModel.kind == EditorKind.ACTIVITY) {
        EditorPickerField(
            label = stringResource(R.string.editor_start_field),
            value = draft.startTime?.displayTime() ?: stringResource(R.string.editor_choose_time),
            onClick = {
                focusManager.clearFocus()
                pickingTime = true
            },
            enabled = enabled,
            modifier = Modifier.focusRequester(timeFocus),
            fieldError = fieldMessage("startTime", state.fieldErrors["startTime"]),
        )
    }
    RunoraTextField(
        value = draft.note,
        onValueChange = viewModel::changeNote,
        label = stringResource(R.string.editor_note_field),
        modifier = Modifier.focusRequester(noteFocus),
        fieldError = fieldMessage("note", state.fieldErrors["note"]),
        enabled = enabled,
        singleLine = false,
        maxLines = 5,
    )
    if (state.writeError) {
        EditorProblem(stringResource(R.string.write_error))
    }
    if (state.isSaving) {
        LoadingMessage(stringResource(R.string.editor_saving))
    }
    Button(
        onClick = {
            focusManager.clearFocus()
            viewModel.save()
        },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = RunoraDimensions.touchTarget),
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(stringResource(R.string.save))
    }
    state.completed?.let { completed ->
        val status = stringResource(if (completed) R.string.task_completed else R.string.task_pending)
        EmptyMessage(
            status,
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        OutlinedButton(
            onClick = {
                focusManager.clearFocus()
                viewModel.setCompleted(!completed)
            },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = RunoraDimensions.touchTarget),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(stringResource(if (completed) R.string.reopen_task else R.string.complete_task))
        }
    }
    if (viewModel.isExisting) {
        TextButton(
            onClick = {
                focusManager.clearFocus()
                viewModel.requestDelete()
            },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = RunoraDimensions.touchTarget),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Text(stringResource(R.string.delete))
        }
    }

    if (pickingDate) {
        RunoraDatePicker(
            initialDate = draft.date,
            onDateSelected = viewModel::changeDate,
            onDismiss = { pickingDate = false },
        )
    }
    if (pickingTime) {
        RunoraTimePicker(
            initialTime = draft.startTime,
            onConfirm = {
                viewModel.changeTime(it)
                pickingTime = false
            },
            onDismiss = { pickingTime = false },
        )
    }
}

@Composable
private fun EditorPickerField(
    label: String,
    value: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier,
    fieldError: String?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RunoraDimensions.grid)) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.fillMaxWidth().sizeIn(minHeight = RunoraDimensions.touchTarget)
                .semantics { if (fieldError != null) error(fieldError) },
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(Modifier.fillMaxWidth()) {
                Text(label, style = MaterialTheme.typography.labelLarge)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (fieldError != null) {
            EditorProblem(fieldError)
        }
    }
}

@Composable
private fun EditorProblem(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.semantics {
            error(message)
            liveRegion = LiveRegionMode.Polite
        },
    )
}

@Composable
private fun fieldMessage(field: String, error: FieldError?): String? = when (error) {
    null -> null
    FieldError.REQUIRED -> stringResource(
        when (field) {
            "title" -> R.string.title_required
            "startTime" -> R.string.time_required
            else -> R.string.field_required
        },
    )
    FieldError.TOO_LONG -> stringResource(
        if (field == "title") R.string.title_too_long else R.string.note_too_long,
    )
    FieldError.OUT_OF_RANGE -> stringResource(
        if (field == "date") R.string.date_out_of_range else R.string.field_invalid,
    )
    FieldError.INVALID_FORMAT, FieldError.INVALID_CHOICE -> stringResource(R.string.field_invalid)
}
