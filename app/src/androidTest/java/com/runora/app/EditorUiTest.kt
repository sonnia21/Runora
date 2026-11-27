package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.pressBack
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.model.ErrorCode
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class EditorUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)

    @After
    fun close() = fixture.close()

    @Test
    fun failedSaveKeepsDraft() {
        val writes = AtomicInteger()
        fixture.launch(object : PlannerRepository by fixture.repository {
            override suspend fun createTask(input: TaskInput): RepoResult<String> =
                if (writes.incrementAndGet() == 1) {
                    RepoResult.Failure(RepoError(ErrorCode.STORAGE_FAILURE))
                } else {
                    fixture.repository.createTask(input)
                }
        })
        openNewTask()
        compose.field("Názov*").performTextInput("Zachovaný názov")
        compose.field("Poznámka").performTextInput("Zachovaná poznámka")
        closeSoftKeyboard()
        val save = compose.onNodeWithText("Uložiť")
        save.revealAndClick()
        val message = "Zmenu sa nepodarilo uložiť."
        compose.awaitText(message).assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, message))
        compose.field("Názov*").assertTextContains("Zachovaný názov")
        compose.field("Poznámka").assertTextContains("Zachovaná poznámka")
        assertEquals(0, taskCount())
        captureUiEvidence("step4-editor-write-error")
        save.assertIsEnabled().revealAndClick()
        compose.awaitText("Zachovaný názov")
        assertEquals(2, writes.get())
        assertEquals(1, taskCount())
    }

    @Test
    fun recreateKeepsDraftAndNoDoubleSave() {
        val writes = AtomicInteger()
        val pending = CompletableDeferred<Unit>()
        fixture.launch(object : PlannerRepository by fixture.repository {
            override suspend fun createTask(input: TaskInput): RepoResult<String> {
                writes.incrementAndGet()
                pending.await()
                return fixture.repository.createTask(input)
            }
        })
        openNewTask()
        compose.field("Názov*").performTextInput("Zostane po otočení")
        compose.field("Poznámka").performTextInput("Aj poznámka")
        closeSoftKeyboard()
        val original = compose.activity
        compose.activityRule.scenario.recreate()
        assertNotSame(original, compose.activity)
        compose.awaitText("Nová úloha").assertIsDisplayed()
        compose.field("Názov*").assertTextContains("Zostane po otočení")
        compose.field("Poznámka").assertTextContains("Aj poznámka")
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Ukladá sa zmena…")
        compose.onNodeWithText("Uložiť").assertIsNotEnabled()
        assertEquals(0, taskCount())

        compose.activityRule.scenario.recreate()
        compose.awaitText("Ukladá sa zmena…")
        compose.onNodeWithText("Uložiť").assertIsNotEnabled()
        compose.onNodeWithText("Zostane po otočení").assertIsNotEnabled()
        assertEquals(1, writes.get())
        pending.complete(Unit)
        compose.awaitText("Zostane po otočení")
        compose.awaitNoText("Nová úloha")
        compose.activityRule.scenario.recreate()
        compose.awaitText("Zostane po otočení")
        assertEquals(1, taskCount())
        assertEquals(1, writes.get())
    }

    @Test
    fun backRequiresDiscard() {
        fixture.launch()
        openNewTask()
        compose.field("Názov*").performTextInput("Rozpísaná úloha")
        closeSoftKeyboard()
        pressBack()
        compose.awaitText("Zahodiť zmeny?").assertIsDisplayed()
        captureUiEvidence("step4-editor-discard")
        compose.onNodeWithText("Pokračovať v úprave").performClick()
        compose.field("Názov*").assertTextContains("Rozpísaná úloha")
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Zahodiť zmeny?")
        compose.onNodeWithText("Zahodiť").performClick()
        compose.awaitText("Tento deň ešte nemá plán.")
        assertEquals(0, taskCount())
    }

    @Test
    fun staleDraftKeepsNewCompletionAndDeletedRecordStaysMissing() {
        val repository = fixture.repository
        val date = TestFixtures.PLAN_DATE
        val id = runBlocking { (repository.createTask(TaskInput("Pôvodná", date, null)) as RepoResult.Success).value }
        fixture.launch()
        compose.awaitText("Pôvodná").revealAndClick()
        compose.awaitText("Splniť")
        compose.field("Názov*").performTextReplacement("Upravená")
        closeSoftKeyboard()
        assertEquals(RepoResult.Success(Unit), runBlocking { repository.completeTodayTask(id, date) })
        compose.awaitText("Znovu otvoriť")
        compose.field("Názov*").assertTextContains("Upravená")
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Upravená")
        val saved = runBlocking { (repository.loadTask(id) as RepoResult.Success).value!! }
        assertEquals("Upravená", saved.title)
        assertEquals(true, saved.isCompleted)

        compose.onNodeWithText("Upravená").revealAndClick()
        compose.awaitText("Znovu otvoriť")
        compose.field("Názov*").performTextReplacement("Nesmie vzniknúť")
        closeSoftKeyboard()
        assertEquals(RepoResult.Success(Unit), runBlocking { repository.deleteTask(id) })
        compose.awaitText("Táto položka už nie je dostupná.").assertIsDisplayed()
        compose.onNodeWithText("Uložiť").assertDoesNotExist()
        compose.onNodeWithText("Späť").revealAndClick()
        compose.onNodeWithText("Zahodiť").performClick()
        compose.awaitText("Tento deň ešte nemá plán.")
        assertEquals(0, taskCount())
        assertNull(runBlocking { (repository.loadTask(id) as RepoResult.Success).value })
    }

    private fun openNewTask() {
        compose.awaitText("Tento deň ešte nemá plán.")
        compose.onNodeWithContentDescription("Pridať úlohu").revealAndClick()
        compose.awaitText("Nová úloha").assertIsDisplayed()
    }

    private fun taskCount(): Int = runBlocking {
        (fixture.repository.loadTodayTasks(TestFixtures.PLAN_DATE) as RepoResult.Success).value.taskCount
    }
}
