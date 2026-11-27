package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.runora.app.model.RepoResult
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ActivityUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)

    @After
    fun close() = fixture.close()

    @Test
    fun validatesTimeCreatesSortsEditsAndMovesWithoutCopy() {
        fixture.launch()
        compose.awaitText("Tento deň ešte nemá plán.")
        compose.onNodeWithContentDescription("Pridať aktivitu").revealAndClick()
        compose.awaitText("Nová aktivita")
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Zadaj názov.")
        closeSoftKeyboard()
        compose.field("Názov*").performTextInput("Neskorá")
        closeSoftKeyboard()
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Vyber čas začiatku.")
        compose.onNodeWithText("Čas začiatku*").revealAndClick()
        compose.awaitText("Vybrať čas (24 hodín)")
        compose.onNodeWithText("Potvrdiť").assertIsNotEnabled()
        compose.field("Hodina (0–23)").performTextInput("24")
        compose.awaitText("Zadaj hodinu od 0 do 23.")
        compose.field("Minúta (0–59)").performTextInput("00")
        compose.onNodeWithText("Potvrdiť").assertIsNotEnabled()
        compose.field("Hodina (0–23)").performTextReplacement("09")
        closeSoftKeyboard()
        compose.onNodeWithText("Potvrdiť").revealAndClick()
        compose.field("Poznámka").performTextInput("Prvý záznam")
        closeSoftKeyboard()
        captureUiEvidence("step4-activity-editor")
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Neskorá").assertTextContains("09:00")

        create("Skorá", "08")
        create("Rovnaký čas", "08")
        val date = TestFixtures.PLAN_DATE
        val original = runBlocking {
            (fixture.repository.observeDay(date).first() as RepoResult.Success).value.activities
        }
        assertEquals(listOf("Skorá", "Rovnaký čas", "Neskorá"), original.map { it.title })
        val earlier = compose.awaitText("Skorá").fetchSemanticsNode().boundsInRoot.top
        val later = compose.awaitText("Neskorá").fetchSemanticsNode().boundsInRoot.top
        org.junit.Assert.assertTrue(earlier < later)

        compose.onNodeWithText("Neskorá").revealAndClick()
        compose.awaitText("Upraviť aktivitu")
        compose.field("Názov*").performTextReplacement("Presunutá aktivita")
        compose.field("Poznámka").performTextReplacement("")
        closeSoftKeyboard()
        compose.onNodeWithText("Dátum*").revealAndClick()
        compose.onNode(hasClickAction() and hasText(" 20. novembra 2026", substring = true)).performClick()
        compose.onNodeWithText("Potvrdiť").performClick()
        pickTime("00", "00")
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Skorá")
        compose.awaitNoText("Neskorá")
        compose.onNodeWithContentDescription("Nasledujúci deň").revealAndClick()
        compose.awaitText("Presunutá aktivita").assertTextContains("00:00")

        val moved = runBlocking {
            (fixture.repository.observeDay(date.plusDays(1)).first() as RepoResult.Success).value.activities.single()
        }
        assertEquals(original.last().id, moved.id)
        assertEquals(original.last().createdAt, moved.createdAt)
        assertEquals(LocalTime.MIDNIGHT, moved.startTime)
        assertNull(moved.note)
    }

    private fun create(title: String, hour: String) {
        compose.onNodeWithContentDescription("Pridať aktivitu").revealAndClick()
        compose.awaitText("Nová aktivita").assertIsDisplayed()
        compose.field("Názov*").performTextInput(title)
        closeSoftKeyboard()
        pickTime(hour, "00")
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText(title)
    }

    private fun pickTime(hour: String, minute: String) {
        compose.onNodeWithText("Čas začiatku*").revealAndClick()
        compose.field("Hodina (0–23)").performTextReplacement(hour)
        compose.field("Minúta (0–59)").performTextReplacement(minute)
        closeSoftKeyboard()
        compose.onNodeWithText("Potvrdiť").revealAndClick()
    }
}
