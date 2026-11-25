package com.runora.app.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.runora.app.R
import com.runora.app.domain.DateRules
import com.runora.app.model.DaySnapshot
import com.runora.app.model.MealType
import com.runora.app.ui.components.BrandHeader
import com.runora.app.ui.components.DateHeader
import com.runora.app.ui.components.EmptyMessage
import com.runora.app.ui.components.ErrorMessage
import com.runora.app.ui.components.LoadingMessage
import com.runora.app.ui.components.SectionCard
import com.runora.app.ui.components.displayTime
import com.runora.app.ui.theme.RunoraDimensions
import java.time.LocalDate

@Composable
internal fun DayScreen(
    state: DayUiState,
    onDateChange: (LocalDate) -> Unit,
    onToday: () -> Unit,
    onRetry: () -> Unit,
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
        when (val content = state.content) {
            DayContent.Loading -> LoadingMessage(stringResource(R.string.loading))
            DayContent.Error -> ErrorMessage(stringResource(R.string.read_error), onRetry)
            DayContent.Empty -> {
                DayNotice(stringResource(R.string.empty_day))
                DaySections(snapshot = null)
            }
            is DayContent.Content -> DaySections(content.snapshot)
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
private fun DaySections(snapshot: DaySnapshot?) {
    SectionCard(stringResource(R.string.activities), R.drawable.ic_activity) {
        DayRows(snapshot?.activities.orEmpty(), R.string.empty_activities) { activity ->
            PlanRow(activity.title, activity.startTime.displayTime())
        }
    }
    val tasks = snapshot?.tasks.orEmpty()
    SectionCard(
        stringResource(R.string.tasks),
        R.drawable.ic_tasks,
        detail = if (tasks.isNotEmpty()) {
            { TaskCount(tasks.count { it.isCompleted }, tasks.size) }
        } else {
            null
        },
    ) {
        DayRows(tasks, R.string.empty_tasks) { task ->
            val status = if (task.isCompleted) R.string.task_completed else R.string.task_pending
            PlanRow(task.title, stringResource(status))
        }
    }
    SectionCard(stringResource(R.string.workout), R.drawable.ic_workout) {
        val workout = snapshot?.workout?.workout
        if (workout == null) {
            EmptyMessage(stringResource(R.string.empty_workout))
        } else {
            val status = if (workout.isCompleted) R.string.workout_completed else R.string.workout_pending
            PlanRow(workout.title, stringResource(status))
        }
    }
    SectionCard(stringResource(R.string.meals), R.drawable.ic_meals) {
        DayRows(snapshot?.meals.orEmpty(), R.string.empty_meals) { meal ->
            val type = stringResource(
                when (meal.type) {
                    MealType.BREAKFAST -> R.string.meal_breakfast
                    MealType.LUNCH -> R.string.meal_lunch
                    MealType.DINNER -> R.string.meal_dinner
                    MealType.SNACK -> R.string.meal_snack
                },
            )
            val detail = meal.time?.let { stringResource(R.string.meal_type_and_time, type, it.displayTime()) }
                ?: type
            PlanRow(meal.title, detail)
        }
    }
}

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
private fun PlanRow(title: String, detail: String) {
    Column(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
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
