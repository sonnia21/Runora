package com.runora.app.coordination

import com.runora.app.data.repository.PlannerRepository
import com.runora.app.model.ErrorCode
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import java.lang.reflect.Proxy
import java.time.LocalDate
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskMutationCoordinatorTest {
    private val date = LocalDate.of(2026, 11, 19)
    private val input = TaskInput("Úloha", date, null)
    private val id = "00000000-0000-4000-8000-000000000001"

    @Test
    fun widgetFailureDoesNotUndoCommit() = runTest {
        var committed: TaskInput? = null
        var refreshes = 0
        var retries = 0
        val repository = repositoryStub { operation, arguments ->
            assertEquals("createTask", operation)
            committed = arguments[0] as TaskInput
            RepoResult.Success(id)
        }
        val widgets = object : TaskWidgetRefresh {
            override suspend fun refreshAll(): WidgetRefreshResult {
                assertEquals(input, committed)
                refreshes++
                return WidgetRefreshResult.RETRY_REQUIRED
            }

            override suspend fun scheduleRetry() {
                retries++
            }
        }

        assertEquals(RepoResult.Success(id), TaskMutationCoordinator(repository, widgets).createTask(input))
        assertEquals(input, committed)
        assertEquals(1, refreshes)
        assertEquals(1, retries)
    }

    @Test
    fun allFiveMutationsDelegateAndOnlySuccessRefreshes() = runTest {
        val calls = mutableListOf<Pair<String, List<Any?>>>()
        val failed = RepoResult.Failure(RepoError(ErrorCode.NOT_FOUND))
        val repository = repositoryStub { operation, arguments ->
            calls += operation to arguments
            when (operation) {
                "createTask" -> RepoResult.Success(id)
                "deleteTask" -> failed
                else -> RepoResult.Success(Unit)
            }
        }
        var refreshes = 0
        val widgets = object : TaskWidgetRefresh {
            override suspend fun refreshAll(): WidgetRefreshResult {
                refreshes++
                return WidgetRefreshResult.UPDATED
            }

            override suspend fun scheduleRetry() = error("Unexpected retry")
        }
        val coordinator = TaskMutationCoordinator(repository, widgets)

        assertEquals(RepoResult.Success(id), coordinator.createTask(input))
        assertEquals(RepoResult.Success(Unit), coordinator.updateTaskDetails(id, input))
        assertEquals(RepoResult.Success(Unit), coordinator.setTaskCompleted(id, false))
        assertEquals(RepoResult.Success(Unit), coordinator.completeTodayTask(id, date))
        assertEquals(failed, coordinator.deleteTask(id))
        assertEquals(
            listOf(
                "createTask" to listOf(input),
                "updateTaskDetails" to listOf(id, input),
                "setTaskCompleted" to listOf(id, false),
                "completeTodayTask" to listOf(id, date),
                "deleteTask" to listOf(id),
            ),
            calls,
        )
        assertEquals(4, refreshes)
    }

    @Test
    fun callerTimeoutBeforeCommitCancelsWriteWithoutRefreshing() = runTest {
        var attempts = 0
        var commits = 0
        val repository = object : PlannerRepository by repositoryStub({ _, _ -> error("Unexpected operation") }) {
            override suspend fun createTask(input: TaskInput): RepoResult<String> {
                attempts++
                delay(2_000)
                commits++
                return RepoResult.Success(id)
            }
        }
        val widgets = object : TaskWidgetRefresh {
            override suspend fun refreshAll(): WidgetRefreshResult = error("Refresh before commit")
            override suspend fun scheduleRetry() = error("Retry before commit")
        }
        val coordinator = TaskMutationCoordinator(repository, widgets)

        val failure = runCatching { withTimeout(1_000) { coordinator.createTask(input) } }.exceptionOrNull()

        assertTrue(failure is TimeoutCancellationException)
        assertEquals(1, attempts)
        assertEquals(0, commits)
    }

    @Test
    fun callerTimeoutDuringRefreshPropagatesWithoutRetrying() = runTest {
        var commits = 0
        var refreshes = 0
        val repository = repositoryStub { _, _ ->
            commits++
            RepoResult.Success(id)
        }
        val widgets = object : TaskWidgetRefresh {
            override suspend fun refreshAll(): WidgetRefreshResult {
                refreshes++
                awaitCancellation()
            }

            override suspend fun scheduleRetry() = error("Retry after caller cancellation")
        }
        val coordinator = TaskMutationCoordinator(repository, widgets)

        val failure = runCatching { withTimeout(1_000) { coordinator.createTask(input) } }.exceptionOrNull()

        assertTrue(failure is TimeoutCancellationException)
        assertEquals(1, commits)
        assertEquals(1, refreshes)
    }
}

internal fun repositoryStub(answer: (String, List<Any?>) -> RepoResult<*>): PlannerRepository =
    Proxy.newProxyInstance(
        PlannerRepository::class.java.classLoader,
        arrayOf(PlannerRepository::class.java),
    ) { _, method, arguments ->
        // The last argument of a suspend repository method is its continuation.
        answer(method.name, arguments.toList().dropLast(1))
    } as PlannerRepository
