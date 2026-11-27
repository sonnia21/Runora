package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TaskUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)
    private val date = TestFixtures.PLAN_DATE

    @After
    fun close() = fixture.close()

    @Test
    fun createCompleteReopenMoveDelete() {
        fixture.launch()
        compose.awaitText("Tento deň ešte nemá plán.")
        compose.onNodeWithContentDescription("Nasledujúci deň").performClick()
        compose.awaitText("Tento deň ešte nemá plán.")
        compose.onNodeWithContentDescription("Pridať úlohu").revealAndClick()
        compose.awaitText("Nová úloha").assertIsDisplayed()
        compose.onNodeWithText("Deň").assertDoesNotExist()
        compose.onNodeWithText("20. 11. 2026").assertIsDisplayed()
        compose.field("Názov*").performTextInput("Pripraviť plán")
        compose.field("Poznámka").performTextInput("Vlastná poznámka")
        closeSoftKeyboard()
        compose.onNodeWithText("Uložiť").revealAndClick()

        compose.awaitText("Pripraviť plán")
        val checkbox = compose.onNodeWithContentDescription("Stav úlohy Pripraviť plán")
        checkbox.assertIsOff().revealAndClick()
        compose.awaitText("1 z 1")
        checkbox.assertIsOn()
        captureUiEvidence("step4-task-completed")
        checkbox.revealAndClick()
        compose.awaitText("0 z 1")
        checkbox.assertIsOff()
        val task = runBlocking {
            (fixture.repository.loadTodayTasks(date.plusDays(1)) as RepoResult.Success).value.incompleteTasks.single()
        }
        assertEquals("Vlastná poznámka", task.note)

        compose.onNodeWithText("Pripraviť plán").revealAndClick()
        compose.awaitText("Upraviť úlohu")
        compose.field("Názov*").performTextReplacement("Presunutý plán")
        closeSoftKeyboard()
        compose.onNodeWithText("Splniť").revealAndClick()
        compose.awaitText("Znovu otvoriť")
        assertEquals("Pripraviť plán", runBlocking {
            (fixture.repository.loadTask(task.id) as RepoResult.Success).value?.title
        })
        compose.onNodeWithText("Dátum*").revealAndClick()
        compose.onNode(hasClickAction() and hasText(" 21. novembra 2026", substring = true)).performClick()
        compose.onNodeWithText("Potvrdiť").performClick()
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Tento deň ešte nemá plán.")
        compose.onNodeWithContentDescription("Nasledujúci deň").performClick()
        compose.awaitText("Presunutý plán")
        compose.onNodeWithContentDescription("Stav úlohy Presunutý plán").assertIsOn()
        val moved = runBlocking { (fixture.repository.loadTask(task.id) as RepoResult.Success).value }
        assertEquals(task.copy(title = "Presunutý plán", date = date.plusDays(2), isCompleted = true), moved)

        compose.onNodeWithText("Presunutý plán").revealAndClick()
        compose.awaitText("Upraviť úlohu")
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.awaitText("Vymazať túto úlohu?")
        compose.onNodeWithText("Zrušiť").performClick()
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.confirmDelete().performClick()
        compose.awaitText("Tento deň ešte nemá plán.")
        assertNull(runBlocking { (fixture.repository.loadTask(task.id) as RepoResult.Success).value })
    }

    @Test
    fun eachCheckboxTracksOnlyItsOwnWriteAndOtherRowsStayOpenable() {
        val first = runBlocking {
            (fixture.repository.createTask(TaskInput("Prvá", date, null)) as RepoResult.Success).value
        }
        runBlocking { fixture.repository.createTask(TaskInput("Druhá", date, null)) }
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val writes = object : PlannerRepository by fixture.repository {
            override suspend fun setTaskCompleted(id: String, completed: Boolean): RepoResult<Unit> {
                if (id == first) {
                    entered.complete(Unit)
                    release.await()
                }
                return fixture.repository.setTaskCompleted(id, completed)
            }
        }
        fixture.launch(writes)
        compose.awaitText("Prvá")
        val firstControl = compose.onNodeWithContentDescription("Stav úlohy Prvá")
        val secondControl = compose.onNodeWithContentDescription("Stav úlohy Druhá")
        firstControl.revealAndClick()
        compose.waitUntil(5_000) { entered.isCompleted }
        firstControl.assertIsNotEnabled().assertIsOff()
        secondControl.assertIsEnabled().revealAndClick()
        compose.awaitText("1 z 2")
        secondControl.assertIsOn()
        firstControl.assertIsNotEnabled()
        compose.onNodeWithText("Prvá").revealAndClick()
        compose.awaitText("Upraviť úlohu")
        release.complete(Unit)
        compose.awaitText("Znovu otvoriť").assertExists()
        assertTrue(runBlocking { (fixture.repository.loadTask(first) as RepoResult.Success).value!!.isCompleted })
    }
}
