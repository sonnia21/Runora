package com.runora.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.domain.DateRules
import com.runora.app.ui.day.DayViewModel
import com.runora.app.ui.navigation.RunoraNavHost
import com.runora.app.ui.theme.RunoraTheme
import java.time.LocalDate
import org.junit.After
import org.junit.Rule
import org.junit.Test

class DayNavigationUiTest {
    @get:Rule
    val compose = createComposeRule()
    private val store = ViewModelStore()
    private val clock = TestFixtures.TestClock()
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        RunoraDatabase::class.java,
    ).build()

    @After
    fun close() {
        compose.runOnUiThread { store.clear() }
        database.close()
    }

    @Test
    fun emptyStartAndFutureDay() {
        val viewModel = createViewModel()
        val restoration = StateRestorationTester(compose)
        restoration.setContent { RunoraTheme { RunoraNavHost(viewModel) } }
        assertEmpty()
        compose.onNodeWithContentDescription("Štvrtok 19. 11. 2026, vybrať dátum").assertIsDisplayed()
        compose.onNodeWithContentDescription("Nasledujúci deň").performClick()
        compose.onNodeWithContentDescription("Piatok 20. 11. 2026, vybrať dátum").assertIsDisplayed()
        assertEmpty()

        compose.onNodeWithText("Týždeň").performClick()
        compose.onNodeWithText("16. 11. 2026 – 22. 11. 2026").assertIsDisplayed()
        compose.onNodeWithText("Týždenný prehľad zatiaľ nie je dostupný.").assertIsDisplayed()
        compose.onNodeWithText("Mesiac").performClick()
        compose.onNodeWithText("November 2026").assertIsDisplayed()
        compose.onNodeWithText("Mesačný prehľad zatiaľ nie je dostupný.").assertIsDisplayed()
        captureUiEvidence("fixture-month-navigation")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("November 2026").assertIsDisplayed()

        pressBack()
        compose.onNodeWithText("Deň").assertIsSelected()
        compose.onNodeWithContentDescription("Piatok 20. 11. 2026, vybrať dátum").assertIsDisplayed()

        compose.onNodeWithContentDescription("Piatok 20. 11. 2026, vybrať dátum").performClick()
        compose.onNodeWithText("Vybrať dátum").assertIsDisplayed()
        compose.onNodeWithContentDescription("Zmeniť na nasledujúci mesiac").performClick()
        selectCalendarDay("1. decembra 2026")
        compose.onNodeWithText("Potvrdiť").performClick()
        compose.onNodeWithContentDescription("Utorok 1. 12. 2026, vybrať dátum").assertIsDisplayed()
        compose.onNodeWithText("Týždeň").performClick()
        compose.onNodeWithText("16. 11. 2026 – 22. 11. 2026").assertIsDisplayed()
        compose.onNodeWithText("Mesiac").performClick()
        compose.onNodeWithText("November 2026").assertIsDisplayed()
        compose.onNodeWithText("Deň").performClick()
        compose.onNodeWithContentDescription("Utorok 1. 12. 2026, vybrať dátum").assertIsDisplayed()
        compose.onNodeWithText("Dnes").performClick()
        compose.onNodeWithContentDescription("Štvrtok 19. 11. 2026, vybrať dátum").assertIsDisplayed()
        assertEmpty()
    }

    @Test
    fun clampedTodayAndBothBoundaryArrows() {
        clock.date = DateRules.firstDate.minusDays(1)
        val viewModel = createViewModel()
        compose.setContent { RunoraTheme { RunoraNavHost(viewModel) } }
        compose.onNodeWithContentDescription("Štvrtok 1. 1. 2026, vybrať dátum").assertIsDisplayed()
        compose.onNodeWithContentDescription("Predchádzajúci deň").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Nasledujúci deň").performClick()
        compose.onNodeWithContentDescription("Piatok 2. 1. 2026, vybrať dátum").assertIsDisplayed()
        compose.runOnIdle { clock.date = DateRules.lastDate.plusDays(1) }
        compose.onNodeWithText("Dnes").performClick()
        compose.onNodeWithContentDescription("Piatok 31. 12. 2100, vybrať dátum").assertIsDisplayed()
        compose.onNodeWithContentDescription("Nasledujúci deň").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Predchádzajúci deň").performClick()
        compose.onNodeWithContentDescription("Štvrtok 30. 12. 2100, vybrať dátum").assertIsDisplayed()
    }

    @Test
    fun datePickerCancelKeepsDayAndLeapDateRequiresConfirmation() {
        clock.date = LocalDate.of(2028, 2, 28)
        val viewModel = createViewModel()
        compose.setContent { RunoraTheme { RunoraNavHost(viewModel) } }
        val original = compose.onNodeWithContentDescription("Pondelok 28. 2. 2028, vybrať dátum")
        original.performClick()
        selectCalendarDay("29. februára 2028")
        captureUiEvidence("fixture-date-picker")
        compose.onNodeWithText("Zrušiť").performClick()
        original.assertIsDisplayed().performClick()
        selectCalendarDay("29. februára 2028")
        compose.onNodeWithText("Potvrdiť").performClick()
        compose.onNodeWithContentDescription("Utorok 29. 2. 2028, vybrať dátum").assertIsDisplayed()
    }

    private fun createViewModel(): DayViewModel = compose.runOnUiThread {
        DayViewModel(SavedStateHandle(), clock, RoomPlannerRepository(database, clock)::observeDay)
            .also { store.put("day", it) }
    }

    private fun assertEmpty() {
        compose.waitUntil(5_000) {
            viewExists("Tento deň ešte nemá plán.")
        }
        compose.onNodeWithText("Tento deň ešte nemá plán.").assertIsDisplayed()
    }

    private fun selectCalendarDay(date: String) {
        compose.onNode(hasClickAction() and hasText(" $date", substring = true)).performClick()
    }

    private fun viewExists(text: String): Boolean =
        compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
}
