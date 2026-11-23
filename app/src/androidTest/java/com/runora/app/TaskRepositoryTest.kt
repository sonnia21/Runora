package com.runora.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.NEXT_DATE
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.model.ErrorCode
import com.runora.app.model.TaskInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskRepositoryTest : RepositoryTest() {
    @Test
    fun lifecycleKeepsIdentity() = runBlocking {
        val input = TaskInput("Prezentácia", PLAN_DATE, "Spracovať")
        val id = repository.createTask(input).value()
        val second = repository.createTask(input.copy(title = "Druhá úloha")).value()
        val original = requireNotNull(repository.loadTask(id).value())
        assertFalse(original.isCompleted)

        repeat(2) { repository.setTaskCompleted(id, true).value() }
        assertEquals(original.copy(isCompleted = true), repository.loadTask(id).value())
        assertEquals(listOf(second, id), repository.observeDay(PLAN_DATE).first().value().tasks.map { it.id })
        repeat(2) { repository.setTaskCompleted(id, false).value() }
        assertEquals(original, repository.loadTask(id).value())

        clock.date = NEXT_DATE
        assertEquals(0, repository.loadTodayTasks(clock.today()).value().taskCount)
        assertEquals(original, repository.loadTask(id).value())

        repository.updateTaskDetails(id, input.copy(date = NEXT_DATE, note = null)).value()
        assertEquals(original.copy(date = NEXT_DATE, note = null), repository.loadTask(id).value())
        assertEquals(listOf(second), repository.observeDay(PLAN_DATE).first().value().tasks.map { it.id })
        assertEquals(listOf(id), repository.observeDay(NEXT_DATE).first().value().tasks.map { it.id })
        repository.deleteTask(id).value()
        assertNull(repository.loadTask(id).value())
    }

    @Test
    fun staleEditorCannotUndoWidgetOrResurrect() = runBlocking {
        val input = TaskInput("Prezentácia", PLAN_DATE, null)
        val id = repository.createTask(input).value()
        val draft = requireNotNull(repository.loadTask(id).value())
        val edited = TaskInput("Upravená prezentácia", draft.date, draft.note)

        repository.completeTodayTask(id, PLAN_DATE).value()
        repository.updateTaskDetails(id, edited).value()
        val updated = requireNotNull(repository.loadTask(id).value())
        assertTrue(updated.isCompleted)
        assertEquals(draft.copy(title = edited.title, isCompleted = true), updated)

        repository.deleteTask(id).value()
        repository.updateTaskDetails(id, edited).assertFailure(ErrorCode.NOT_FOUND)
        assertEquals(0, repository.loadTodayTasks(PLAN_DATE).value().taskCount)
        assertNull(repository.loadTask(id).value())
    }
}
