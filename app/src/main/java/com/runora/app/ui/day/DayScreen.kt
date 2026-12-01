package com.runora.app.ui.day

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.runora.app.R
import com.runora.app.domain.DateRules
import com.runora.app.model.DaySnapshot
import com.runora.app.model.ErrorCode
import com.runora.app.model.TaskItem
import com.runora.app.ui.components.BrandHeader
import com.runora.app.ui.components.DateHeader
import com.runora.app.ui.components.EmptyMessage
import com.runora.app.ui.components.ErrorMessage
import com.runora.app.ui.components.LoadingMessage
import com.runora.app.ui.components.SectionCard
import com.runora.app.ui.components.displayTime
import com.runora.app.ui.components.labelResource
import com.runora.app.ui.editor.EditorKind
import com.runora.app.ui.theme.RunoraDimensions
import java.time.LocalDate

@Composable
internal fun DayScreen(
    state: DayUiState,
    onDateChange: (LocalDate) -> Unit,
    onToday: () -> Unit,
    onRetry: () -> Unit,
    onAdd: (EditorKind, LocalDate) -> Unit,
    onEdit: (EditorKind, String) -> Unit,
    onTaskCompleted: (String, Boolean) -> Unit,
    onTaskRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = key(state.selectedDate) { rememberScrollState() }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(scrollState)
            .padding(horizontal = RunoraDimensions.pageInset)
            .padding(bottom = RunoraDimensions.pageInset),
        verticalArrangement = Arrangement.spacedBy(RunoraDimensions.sectionGap),
    ) {
        BrandHeader()
        DateHeader(state.selectedDate, onDateChange, onToday)
        if (!DateRules.isSupported(state.today)) {
            DayNotice(stringResource(R.string.date_unsupported))
        }
        state.taskWriteError?.let { error ->
            if (error.code == ErrorCode.NOT_FOUND) {
                DayNotice(stringResource(R.string.editor_missing))
            } else {
                ErrorMessage(stringResource(R.string.write_error), onTaskRetry)
            }
        }
        when (val content = state.content) {
            DayContent.Loading -> LoadingMessage(stringResource(R.string.loading))
            DayContent.Error -> ErrorMessage(stringResource(R.string.read_error), onRetry)
            DayContent.Empty -> {
                DayNotice(stringResource(R.string.empty_day))
                DaySections(null, state.writingTaskIds, { onAdd(it, state.selectedDate) }, onEdit, onTaskCompleted)
            }
            is DayContent.Content ->
                DaySections(content.snapshot, state.writingTaskIds, { onAdd(it, state.selectedDate) }, onEdit, onTaskCompleted)
        }
    }
}

@Composable
private fun DayNotice(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(RunoraDimensions.sectionGap),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun DaySections(
    snapshot: DaySnapshot?,
    writingTaskIds: Set<String>,
    onAdd: (EditorKind) -> Unit,
    onEdit: (EditorKind, String) -> Unit,
    onTaskCompleted: (String, Boolean) -> Unit,
) {
    SectionCard(
        stringResource(R.string.activities),
        R.drawable.ic_activity,
        detail = { AddAction(stringResource(R.string.add_activity)) { onAdd(EditorKind.ACTIVITY) } },
    ) {
        DayRows(snapshot?.activities.orEmpty(), R.string.empty_activities) { activity ->
            PlanRow(activity.title, activity.startTime.displayTime(), Modifier.planClick {
                onEdit(EditorKind.ACTIVITY, activity.id)
            })
        }
    }
    val tasks = snapshot?.tasks.orEmpty()
    SectionCard(
        stringResource(R.string.tasks),
        R.drawable.ic_tasks,
        detail = {
            if (tasks.isNotEmpty()) TaskCount(tasks.count { it.isCompleted }, tasks.size)
            AddAction(stringResource(R.string.add_task)) { onAdd(EditorKind.TASK) }
        },
    ) {
        DayRows(tasks, R.string.empty_tasks) { task ->
            key(task.id) {
                TaskRow(
                    task = task,
                    enabled = task.id !in writingTaskIds,
                    onOpen = { onEdit(EditorKind.TASK, task.id) },
                    onCompleted = { onTaskCompleted(task.id, it) },
                )
            }
        }
    }
    val workout = snapshot?.workout?.workout
    SectionCard(
        stringResource(R.string.workout),
        R.drawable.ic_workout,
        detail = if (workout == null) {
            { AddAction(stringResource(R.string.add_workout)) { onAdd(EditorKind.WORKOUT) } }
        } else null,
    ) {
        if (workout == null) {
            EmptyMessage(stringResource(R.string.empty_workout))
        } else {
            val status = if (workout.isCompleted) R.string.workout_completed else R.string.workout_pending
            PlanRow(workout.title, stringResource(status), Modifier.planClick { onEdit(EditorKind.WORKOUT, workout.id) })
        }
    }
    SectionCard(
        stringResource(R.string.meals),
        R.drawable.ic_meals,
        detail = { AddAction(stringResource(R.string.add_meal)) { onAdd(EditorKind.MEAL) } },
    ) {
        DayRows(snapshot?.meals.orEmpty(), R.string.empty_meals) { meal ->
            val type = stringResource(meal.type.labelResource())
            val detail = meal.time?.let { stringResource(R.string.meal_type_and_time, type, it.displayTime()) }
                ?: type
            PlanRow(meal.title, detail, Modifier.planClick { onEdit(EditorKind.MEAL, meal.id) })
        }
    }
}

@Composable
private fun AddAction(description: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(RunoraDimensions.touchTarget)
            .semantics { contentDescription = description },
    ) {
        Text("+", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun TaskRow(task: TaskItem, enabled: Boolean, onOpen: () -> Unit, onCompleted: (Boolean) -> Unit) {
    val status = stringResource(if (task.isCompleted) R.string.task_completed else R.string.task_pending)
    val label = stringResource(R.string.task_checkbox, task.title)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = onCompleted,
            enabled = enabled,
            modifier = Modifier.size(RunoraDimensions.touchTarget).semantics {
                contentDescription = label
                stateDescription = status
            },
        )
        PlanRow(task.title, status, Modifier.weight(1f).planClick(onOpen))
    }
}

private fun Modifier.planClick(onClick: () -> Unit): Modifier =
    sizeIn(minHeight = RunoraDimensions.touchTarget).clickable(onClick = onClick)

@Composable
private fun <T> DayRows(items: List<T>, emptyMessage: Int, row: @Composable (T) -> Unit) {
    if (items.isEmpty()) {
        EmptyMessage(stringResource(emptyMessage))
    }
    items.forEachIndexed { index, item ->
        if (index > 0) HorizontalDivider()
        row(item)
    }
}

@Composable
private fun TaskCount(completed: Int, total: Int) {
    val description = stringResource(R.string.task_count_description, completed, total)
    Text(
        text = stringResource(R.string.task_count, completed, total),
        modifier = Modifier.semantics { contentDescription = description },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
private fun PlanRow(title: String, detail: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(RunoraDimensions.grid),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(
            detail,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
