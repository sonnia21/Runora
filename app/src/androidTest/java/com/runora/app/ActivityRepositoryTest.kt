package com.runora.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.NEXT_DATE
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.model.ActivityInput
import com.runora.app.model.TaskInput
import java.time.LocalTime
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ActivityRepositoryTest : RepositoryTest() {
    @Test
    fun crudMoveAndSort() = runBlocking {
        val morning = ActivityInput("  Škola  ", PLAN_DATE, LocalTime.of(9, 0), "  Písomka  \n test  ")
        val school = repository.createActivity(morning).value()
        val breakfast = repository.createActivity(ActivityInput("Raňajky", PLAN_DATE, LocalTime.of(8, 0), null)).value()
        val sameTime = repository.createActivity(morning.copy(title = "Stretnutie")).value()
        val task = repository.createTask(TaskInput("Úloha", PLAN_DATE, null)).value()
        val before = requireNotNull(repository.loadActivity(school).value())
        assertEquals(school, UUID.fromString(school).toString())
        assertEquals("Škola", before.title)
        assertEquals("Písomka  \n test", before.note)
        assertEquals(
            listOf(breakfast, school, sameTime),
            repository.observeDay(PLAN_DATE).first().value().activities.map { it.id },
        )

        repository.updateActivity(school, morning.copy(date = NEXT_DATE, title = "Projekt", note = " ")).value()
        val moved = requireNotNull(repository.loadActivity(school).value())
        assertEquals(before.copy(date = NEXT_DATE, title = "Projekt", note = null), moved)
        assertEquals(listOf(moved), repository.observeDay(NEXT_DATE).first().value().activities)
        assertEquals(listOf(breakfast, sameTime), repository.observeDay(PLAN_DATE).first().value().activities.map { it.id })

        repository.deleteActivity(school).value()
        assertNull(repository.loadActivity(school).value())
        val originalDay = repository.observeDay(PLAN_DATE).first().value()
        assertEquals(listOf(breakfast, sameTime), originalDay.activities.map { it.id })
        assertEquals(task, originalDay.tasks.single().id)
    }
}
