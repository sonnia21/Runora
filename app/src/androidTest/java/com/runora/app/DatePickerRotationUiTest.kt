package com.runora.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.runner.lifecycle.ActivityLifecycleCallback
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.runora.app.ui.components.DateHeader
import com.runora.app.ui.theme.RunoraTheme
import java.time.LocalDate
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DatePickerRotationUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun sixRowMonthRemainsSelectableAfterRotation() {
        rotateTo(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT)
        val portraitActivity = compose.activity
        val lifecycle = ActivityLifecycleMonitorRegistry.getInstance()
        val restoreFixture = ActivityLifecycleCallback { activity, stage ->
            if (stage == Stage.CREATED && activity.javaClass == ComponentActivity::class.java) {
                setFixtureContent(activity as ComponentActivity)
            }
        }
        compose.runOnUiThread {
            lifecycle.addLifecycleCallback(restoreFixture)
            setFixtureContent(portraitActivity)
        }
        try {
            val original = compose.onNodeWithContentDescription("Štvrtok 19. 11. 2026, vybrať dátum")
            original.tapVisibleTarget()
            compose.onNodeWithText("Vybrať dátum").assertIsDisplayed()

            rotateTo(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, Configuration.ORIENTATION_LANDSCAPE)
            assertNotSame(portraitActivity, compose.activity)
            val cancel = compose.onNodeWithText("Zrušiť")
            val confirm = compose.onNodeWithText("Potvrdiť")

            val firstDay = calendarDay("1. novembra 2026")
            firstDay.revealCalendarDay().tapVisibleTarget()
            firstDay.assertIsSelected()
            captureUiEvidence("fixture-date-picker-landscape-first")
            confirm.assertIsDisplayed()
            cancel.tapVisibleTarget()
            original.tapVisibleTarget()

            val lastDay = calendarDay("30. novembra 2026")
            lastDay.revealCalendarDay().tapVisibleTarget()
            lastDay.assertIsSelected()
            captureUiEvidence("fixture-date-picker-landscape-last")
            cancel.assertIsDisplayed()
            confirm.tapVisibleTarget()
            compose.onNodeWithContentDescription("Pondelok 30. 11. 2026, vybrať dátum")
                .assertIsDisplayed()
        } finally {
            compose.runOnUiThread { lifecycle.removeLifecycleCallback(restoreFixture) }
            compose.activityRule.scenario.onActivity {
                it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    private fun setFixtureContent(activity: ComponentActivity) {
        activity.setContent {
            RunoraTheme {
                var epochDay by rememberSaveable { mutableStateOf(TestFixtures.PLAN_DATE.toEpochDay()) }
                DateHeader(
                    date = LocalDate.ofEpochDay(epochDay),
                    onDateChange = { epochDay = it.toEpochDay() },
                    onToday = { epochDay = TestFixtures.PLAN_DATE.toEpochDay() },
                )
            }
        }
    }

    private fun rotateTo(requestedOrientation: Int, expectedOrientation: Int) {
        compose.activityRule.scenario.onActivity { it.requestedOrientation = requestedOrientation }
        compose.waitUntil(10_000) {
            compose.activity.resources.configuration.orientation == expectedOrientation
        }
    }

    private fun calendarDay(date: String): SemanticsNodeInteraction =
        compose.onNode(hasClickAction() and hasText(" $date", substring = true))

    private fun SemanticsNodeInteraction.revealCalendarDay(): SemanticsNodeInteraction {
        val scrollableCalendar = compose.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange),
        )
        val step = with(compose.density) { 64.dp.toPx() }
        repeat(8) {
            if (isDisplayed() && hasFullTouchBounds()) return this
            scrollableCalendar.performTouchInput {
                swipe(center, center - Offset(0f, step), durationMillis = 500)
            }
        }
        return this
    }

    private fun SemanticsNodeInteraction.tapVisibleTarget() {
        assertIsDisplayed()
        assertTrue(
            "Expected a visible 48 × 48 dp target, got ${fetchSemanticsNode().boundsInRoot}",
            hasFullTouchBounds(),
        )
        performTouchInput { click() }
    }

    private fun SemanticsNodeInteraction.hasFullTouchBounds(): Boolean {
        val bounds = fetchSemanticsNode().boundsInRoot
        val minimum = with(compose.density) { 48.dp.toPx() }
        return bounds.width >= minimum && bounds.height >= minimum
    }
}
