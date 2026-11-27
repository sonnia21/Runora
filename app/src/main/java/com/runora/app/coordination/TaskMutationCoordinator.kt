package com.runora.app.coordination

import com.runora.app.data.repository.PlannerRepository
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal enum class WidgetRefreshResult { UPDATED, RETRY_REQUIRED }

internal interface TaskWidgetRefresh {
    suspend fun refreshAll(): WidgetRefreshResult
    suspend fun scheduleRetry()
}

/** Step 4 has no widget provider or installed widget instances to update. */
internal object NoInstalledTaskWidgets : TaskWidgetRefresh {
    override suspend fun refreshAll() = WidgetRefreshResult.UPDATED
    override suspend fun scheduleRetry() = Unit
}

internal class TaskMutationCoordinator(
    private val repository: PlannerRepository,
    private val widgets: TaskWidgetRefresh,
) {
    suspend fun createTask(input: TaskInput): RepoResult<String> =
        afterMutation(repository.createTask(input))

    suspend fun updateTaskDetails(id: String, input: TaskInput): RepoResult<Unit> =
        afterMutation(repository.updateTaskDetails(id, input))

    suspend fun setTaskCompleted(id: String, completed: Boolean): RepoResult<Unit> =
        afterMutation(repository.setTaskCompleted(id, completed))

    suspend fun completeTodayTask(id: String, expectedDate: LocalDate): RepoResult<Unit> =
        afterMutation(repository.completeTodayTask(id, expectedDate))

    suspend fun deleteTask(id: String): RepoResult<Unit> =
        afterMutation(repository.deleteTask(id))

    private suspend fun <T> afterMutation(result: RepoResult<T>): RepoResult<T> {
        if (result is RepoResult.Success && needsRetry()) {
            try {
                widgets.scheduleRetry()
            } catch (_: CancellationException) {
                currentCoroutineContext().ensureActive()
            } catch (_: Exception) {
                // A widget scheduler error cannot change the confirmed database result.
            }
        }
        return result
    }

    private suspend fun needsRetry(): Boolean =
        try {
            widgets.refreshAll() == WidgetRefreshResult.RETRY_REQUIRED
        } catch (_: CancellationException) {
            // A local refresh timeout can occur while the caller is still active.
            currentCoroutineContext().ensureActive()
            true
        } catch (_: Exception) {
            true
        }
}
