package com.runora.app.ui.editor

import androidx.lifecycle.SavedStateHandle
import com.runora.app.coordination.NoInstalledTaskWidgets
import com.runora.app.coordination.TaskMutationCoordinator
import com.runora.app.coordination.TaskWidgetRefresh
import com.runora.app.coordination.WidgetRefreshResult
import com.runora.app.coordination.repositoryStub
import com.runora.app.model.ErrorCode
import com.runora.app.model.FieldError
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlanEditorViewModelTest {
    @Before
    fun setDispatcher() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun resetDispatcher() = Dispatchers.resetMain()

    @Test
    fun validatesBeforeWriteAndOnlyRetriesOneCommit() = runTest {
        var attempts = 0
        val repository = repositoryStub { operation, _ ->
            assertEquals("createTask", operation)
            if (++attempts == 1) RepoResult.Failure(RepoError(ErrorCode.STORAGE_FAILURE))
            else RepoResult.Success("00000000-0000-4000-8000-000000000001")
        }
        val saved = SavedStateHandle()
        val coordinator = TaskMutationCoordinator(repository, NoInstalledTaskWidgets)
        val date = LocalDate.of(2026, 11, 19)
        fun newEditor() = PlanEditorViewModel(saved, EditorKind.TASK, EditorTarget.New(date), repository, coordinator) {
            emptyFlow()
        }

        val original = newEditor()
        original.save()
        assertEquals(FieldError.REQUIRED, original.state.value.fieldErrors["title"])
        assertEquals(0, attempts)
        original.changeTitle("  ${"🟢".repeat(121)}  ")
        original.save()
        assertEquals(FieldError.TOO_LONG, original.state.value.fieldErrors["title"])
        original.changeTitle("  ${"🟢".repeat(120)}  ")
        original.changeNote("Poznámka")

        val restored = newEditor()
        assertEquals(original.state.value.draft, restored.state.value.draft)
        assertTrue(restored.state.value.isDirty)
        restored.save()
        restored.save()
        assertTrue(restored.state.value.isSaving)
        runCurrent()
        assertEquals(1, attempts)
        assertTrue(restored.state.value.writeError)
        assertFalse(restored.consumeFinish())
        assertEquals("Poznámka", restored.state.value.draft!!.note)

        restored.save()
        restored.save()
        runCurrent()
        assertEquals(2, attempts)
        assertTrue(restored.consumeFinish())
        assertFalse(restored.consumeFinish())
    }

    @Test
    fun refreshTimeoutAfterCommitFinishesEditorAndPreventsDuplicate() {
        assertTimeoutAfterCommitFinishesEditor(timeoutInRefresh = true)
    }

    @Test
    fun retrySchedulingTimeoutAfterCommitFinishesEditorAndPreventsDuplicate() {
        assertTimeoutAfterCommitFinishesEditor(timeoutInRefresh = false)
    }

    private fun assertTimeoutAfterCommitFinishesEditor(timeoutInRefresh: Boolean) = runTest {
        var commits = 0
        var refreshes = 0
        var retries = 0
        val repository = repositoryStub { operation, _ ->
            assertEquals("createTask", operation)
            commits++
            RepoResult.Success("00000000-0000-4000-8000-000000000001")
        }
        val widgets = object : TaskWidgetRefresh {
            override suspend fun refreshAll(): WidgetRefreshResult {
                assertEquals(1, commits)
                refreshes++
                if (timeoutInRefresh) withTimeout(1_000) { awaitCancellation() }
                return WidgetRefreshResult.RETRY_REQUIRED
            }

            override suspend fun scheduleRetry() {
                retries++
                if (!timeoutInRefresh) withTimeout(1_000) { awaitCancellation() }
            }
        }
        val editor = PlanEditorViewModel(
            SavedStateHandle(),
            EditorKind.TASK,
            EditorTarget.New(LocalDate.of(2026, 11, 20)),
            repository,
            TaskMutationCoordinator(repository, widgets),
        ) { emptyFlow() }
        editor.changeTitle("Naplánovať budúci deň")

        editor.save()
        runCurrent()
        assertTrue(editor.state.value.isSaving)
        assertFalse(editor.state.value.finished)
        editor.save()
        advanceUntilIdle()

        assertTrue(editor.state.value.finished)
        assertFalse(editor.state.value.isSaving)
        assertFalse(editor.state.value.writeError)
        assertTrue(editor.consumeFinish())
        assertFalse(editor.consumeFinish())
        editor.save()
        advanceUntilIdle()
        assertEquals(1, commits)
        assertEquals(1, refreshes)
        assertEquals(1, retries)
    }
}
