package com.runora.app

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleCallback
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.runora.app.coordination.NoInstalledTaskWidgets
import com.runora.app.coordination.TaskMutationCoordinator
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.di.editorFactory
import com.runora.app.model.RepoResult
import com.runora.app.ui.day.DayViewModel
import com.runora.app.ui.editor.EditorKind
import com.runora.app.ui.editor.EditorRecord
import com.runora.app.ui.editor.EditorTarget
import com.runora.app.ui.editor.PlanEditorViewModel
import com.runora.app.ui.navigation.RunoraNavHost
import com.runora.app.ui.theme.RunoraTheme
import kotlinx.coroutines.flow.Flow

internal typealias EditorFactory = (EditorKind, EditorTarget) -> ViewModelProvider.Factory
internal typealias PlanComposeRule = AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>

internal class PlanUiFixture(private val compose: PlanComposeRule) {
    private val clock = TestFixtures.TestClock()
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        RunoraDatabase::class.java,
    ).build()
    val repository = RoomPlannerRepository(database, clock)
    private val lifecycle = ActivityLifecycleMonitorRegistry.getInstance()
    private var callback: ActivityLifecycleCallback? = null

    fun launch(
        taskWrites: PlannerRepository = repository,
        editorWrites: PlannerRepository = repository,
        recordObserver: ((EditorKind, EditorTarget) -> ((String) -> Flow<RepoResult<EditorRecord?>>)?)? = null,
    ) {
        val taskMutations = TaskMutationCoordinator(taskWrites, NoInstalledTaskWidgets)
        val dayFactory = viewModelFactory {
            initializer {
                DayViewModel(createSavedStateHandle(), clock, repository::observeDay, taskMutations::setTaskCompleted)
            }
        }

        fun install(activity: ComponentActivity) {
            activity.setContent {
                RunoraTheme {
                    val day: DayViewModel = viewModel(factory = dayFactory)
                    RunoraNavHost(day) { kind, target ->
                        val override = recordObserver?.invoke(kind, target)
                        if (override == null) editorFactory(kind, target, repository, taskMutations, editorWrites)
                        else viewModelFactory {
                            initializer {
                                PlanEditorViewModel(
                                    createSavedStateHandle(), kind, target, editorWrites, taskMutations, override,
                                )
                            }
                        }
                    }
                }
            }
        }

        val activity = compose.activity
        compose.runOnUiThread {
            callback = ActivityLifecycleCallback { created, stage ->
                if (stage == Stage.CREATED && created.javaClass == ComponentActivity::class.java) {
                    install(created as ComponentActivity)
                }
            }.also(lifecycle::addLifecycleCallback)
            install(activity)
        }
    }

    fun close() {
        compose.runOnUiThread { callback?.let(lifecycle::removeLifecycleCallback) }
        database.close()
    }

    suspend fun seedPlannedDay() = TestFixtures.seedPlannedDay(database, clock)
}

internal fun PlanComposeRule.awaitText(text: String): SemanticsNodeInteraction {
    waitUntil(10_000) { onAllNodes(hasText(text)).fetchSemanticsNodes().size == 1 }
    return onNodeWithText(text)
}

internal fun PlanComposeRule.awaitNoText(text: String) {
    waitUntil(10_000) { onAllNodes(hasText(text)).fetchSemanticsNodes().isEmpty() }
}

internal fun PlanComposeRule.field(label: String): SemanticsNodeInteraction =
    onNode(hasSetTextAction() and hasText(label))

internal fun SemanticsNodeInteraction.revealAndClick() {
    if (!isDisplayed()) performScrollTo()
    performClick()
}
