package com.runora.app.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runora.app.coordination.TaskMutationCoordinator
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.domain.InputValidator
import com.runora.app.model.ActivityInput
import com.runora.app.model.ErrorCode
import com.runora.app.model.FieldError
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class EditorKind { ACTIVITY, TASK }

internal data class EditorDraft(
    val date: LocalDate,
    val title: String = "",
    val note: String = "",
    val startTime: LocalTime? = null,
) {
    fun taskInput() = TaskInput(title, date, note)

    fun activityInput(time: LocalTime) = ActivityInput(title, date, time, note)

    fun validate(kind: EditorKind): Map<String, FieldError> {
        if (kind == EditorKind.TASK) return InputValidator.validate(taskInput())
        val time = startTime
        return if (time == null) {
            InputValidator.validate(taskInput()) + ("startTime" to FieldError.REQUIRED)
        } else {
            InputValidator.validate(activityInput(time))
        }
    }

}

private fun SavedStateHandle.writeDraft(key: String, draft: EditorDraft) {
    this["$key.date"] = draft.date.toEpochDay()
    this["$key.title"] = draft.title
    this["$key.note"] = draft.note
    this["$key.startMinute"] = draft.startTime?.let { it.hour * 60 + it.minute }
}

private fun SavedStateHandle.readDraft(key: String): EditorDraft? {
    val date = get<Long>("$key.date")?.let(LocalDate::ofEpochDay) ?: return null
    return EditorDraft(
        date = date,
        title = get<String>("$key.title").orEmpty(),
        note = get<String>("$key.note").orEmpty(),
        startTime = get<Int>("$key.startMinute")?.let { LocalTime.of(it / 60, it % 60) },
    )
}

internal data class EditorRecord(val draft: EditorDraft, val completed: Boolean? = null)

internal sealed interface EditorTarget {
    data class New(val date: LocalDate) : EditorTarget
    data class Existing(val id: String) : EditorTarget
    data object Invalid : EditorTarget
}

internal enum class EditorRead { LOADING, READY, ERROR, MISSING }
internal enum class EditorConfirmation { DISCARD, DELETE }

internal data class EditorUiState(
    val draft: EditorDraft? = null,
    val original: EditorDraft? = null,
    val read: EditorRead = EditorRead.LOADING,
    val completed: Boolean? = null,
    val fieldErrors: Map<String, FieldError> = emptyMap(),
    val focusErrorRequest: Int = 0,
    val writeError: Boolean = false,
    val isSaving: Boolean = false,
    val confirmation: EditorConfirmation? = null,
    val finished: Boolean = false,
) {
    val isDirty: Boolean get() = draft != original
}

internal class PlanEditorViewModel(
    private val savedState: SavedStateHandle,
    val kind: EditorKind,
    private val target: EditorTarget,
    private val repository: PlannerRepository,
    private val taskMutations: TaskMutationCoordinator,
    private val observeRecord: (String) -> Flow<RepoResult<EditorRecord?>>,
) : ViewModel() {
    val isExisting: Boolean get() = target is EditorTarget.Existing
    private val mutableState = MutableStateFlow(EditorUiState(
        draft = savedState.readDraft(DRAFT),
        original = savedState.readDraft(ORIGINAL),
    ))
    val state = mutableState.asStateFlow()
    private var recordRead: Job? = null
    private var navigationConsumed = false

    init {
        when (target) {
            is EditorTarget.New -> showRecord(EditorRecord(EditorDraft(target.date)))
            is EditorTarget.Existing -> retryRead()
            EditorTarget.Invalid -> showMissing()
        }
    }

    fun retryRead() {
        val existing = target as? EditorTarget.Existing ?: return
        recordRead?.cancel()
        mutableState.value = state.value.copy(read = EditorRead.LOADING)
        recordRead = viewModelScope.launch {
            observeRecord(existing.id).collect { result ->
                if (!state.value.finished && state.value.read != EditorRead.MISSING) {
                    when (result) {
                        is RepoResult.Success -> result.value?.let(::showRecord) ?: showMissing()
                        is RepoResult.Failure -> if (result.error.code == ErrorCode.STORAGE_FAILURE) {
                            mutableState.value = state.value.copy(read = EditorRead.ERROR)
                        } else {
                            showMissing()
                        }
                    }
                }
            }
        }
    }

    fun changeTitle(title: String) = changeDraft("title") { copy(title = title) }
    fun changeDate(date: LocalDate) = changeDraft("date") { copy(date = date) }
    fun changeTime(time: LocalTime) = changeDraft("startTime") { copy(startTime = time) }
    fun changeNote(note: String) = changeDraft("note") { copy(note = note) }

    fun save() {
        val draft = state.value.draft ?: return
        if (!canWrite()) return
        val errors = draft.validate(kind)
        if (errors.isNotEmpty()) {
            showFieldErrors(errors)
            return
        }
        write(closeOnSuccess = true) {
            when (kind) {
                EditorKind.ACTIVITY -> {
                    val input = draft.activityInput(checkNotNull(draft.startTime))
                    if (target is EditorTarget.Existing) repository.updateActivity(target.id, input)
                    else repository.createActivity(input)
                }
                EditorKind.TASK -> {
                    val input = draft.taskInput()
                    if (target is EditorTarget.Existing) taskMutations.updateTaskDetails(target.id, input)
                    else taskMutations.createTask(input)
                }
            }
        }
    }

    fun setCompleted(completed: Boolean) {
        val existing = target as? EditorTarget.Existing ?: return
        if (kind != EditorKind.TASK || state.value.completed == null || state.value.completed == completed) return
        write(closeOnSuccess = false) { taskMutations.setTaskCompleted(existing.id, completed) }
    }

    fun requestDelete() {
        if (target is EditorTarget.Existing && canWrite()) {
            mutableState.value = state.value.copy(confirmation = EditorConfirmation.DELETE)
        }
    }

    fun requestBack() {
        if (state.value.isSaving || state.value.finished || state.value.confirmation != null) return
        if (state.value.isDirty) {
            mutableState.value = state.value.copy(confirmation = EditorConfirmation.DISCARD)
        } else {
            mutableState.value = state.value.copy(finished = true)
        }
    }

    fun dismissConfirmation() {
        mutableState.value = state.value.copy(confirmation = null)
    }

    fun confirm() {
        val confirmation = state.value.confirmation ?: return
        dismissConfirmation()
        when (confirmation) {
            EditorConfirmation.DISCARD -> mutableState.value = state.value.copy(finished = true)
            EditorConfirmation.DELETE -> {
                val existing = target as? EditorTarget.Existing ?: return
                write(closeOnSuccess = true) {
                    when (kind) {
                        EditorKind.ACTIVITY -> repository.deleteActivity(existing.id)
                        EditorKind.TASK -> taskMutations.deleteTask(existing.id)
                    }
                }
            }
        }
    }

    fun consumeFinish(): Boolean {
        if (!state.value.finished || navigationConsumed) return false
        navigationConsumed = true
        return true
    }

    private fun canWrite(): Boolean = state.value.let {
        it.read == EditorRead.READY && !it.isSaving && !it.finished && it.confirmation == null
    }

    private fun changeDraft(field: String, change: EditorDraft.() -> EditorDraft) {
        if (!canWrite()) return
        val draft = state.value.draft?.change() ?: return
        savedState.writeDraft(DRAFT, draft)
        mutableState.value = state.value.copy(draft = draft, fieldErrors = state.value.fieldErrors - field)
    }

    private fun showRecord(record: EditorRecord) {
        val original = state.value.original ?: record.draft
        val draft = state.value.draft ?: original
        if (state.value.original == null) savedState.writeDraft(ORIGINAL, original)
        if (state.value.draft == null) savedState.writeDraft(DRAFT, draft)
        mutableState.value = state.value.copy(
            draft = draft,
            original = original,
            completed = record.completed,
            read = EditorRead.READY,
        )
    }

    private fun showMissing() {
        mutableState.value = state.value.copy(
            read = EditorRead.MISSING,
            completed = null,
            confirmation = state.value.confirmation.takeUnless { it == EditorConfirmation.DELETE },
        )
    }

    private fun showFieldErrors(errors: Map<String, FieldError>) {
        mutableState.value = state.value.copy(
            fieldErrors = errors,
            focusErrorRequest = state.value.focusErrorRequest + 1,
            writeError = false,
        )
    }

    private fun write(closeOnSuccess: Boolean, action: suspend () -> RepoResult<*>) {
        if (!canWrite()) return
        mutableState.value = state.value.copy(isSaving = true, writeError = false)
        viewModelScope.launch {
            try {
                when (val result = action()) {
                    is RepoResult.Success -> if (closeOnSuccess) {
                        mutableState.value = state.value.copy(finished = true)
                    }
                    is RepoResult.Failure -> when (result.error.code) {
                        ErrorCode.NOT_FOUND -> showMissing()
                        ErrorCode.VALIDATION_FAILED -> showFieldErrors(result.error.fields)
                        else -> mutableState.value = state.value.copy(writeError = true)
                    }
                }
            } finally {
                mutableState.value = state.value.copy(isSaving = false)
            }
        }
    }

    private companion object {
        const val DRAFT = "editorDraft"
        const val ORIGINAL = "editorOriginal"
    }
}
