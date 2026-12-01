package com.runora.app.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.runora.app.R
import com.runora.app.domain.DateRules
import com.runora.app.domain.InputValidator
import com.runora.app.ui.components.BrandHeader
import com.runora.app.ui.components.EmptyMessage
import com.runora.app.ui.components.ShortDateFormat
import com.runora.app.ui.components.SlovakLocale
import com.runora.app.ui.components.initialUppercase
import com.runora.app.ui.day.DayScreen
import com.runora.app.ui.day.DayViewModel
import com.runora.app.ui.editor.EditorKind
import com.runora.app.ui.editor.EditorNavigation
import com.runora.app.ui.editor.EditorTarget
import com.runora.app.ui.editor.PlanEditorScreen
import com.runora.app.ui.editor.PlanEditorViewModel
import com.runora.app.ui.theme.RunoraDimensions
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private enum class PlannerTab(
    val route: String,
    @get:StringRes val title: Int,
    @get:DrawableRes val icon: Int,
) {
    DAY(Routes.DAY, R.string.nav_day, R.drawable.ic_day),
    WEEK(Routes.WEEK, R.string.nav_week, R.drawable.ic_week),
    MONTH(Routes.MONTH, R.string.nav_month, R.drawable.ic_month),
}

private val monthFormat = DateTimeFormatter.ofPattern("LLLL uuuu", SlovakLocale)

@Composable
internal fun RunoraNavHost(
    dayViewModel: DayViewModel,
    editorFactory: (EditorKind, EditorTarget) -> ViewModelProvider.Factory,
) {
    val state by dayViewModel.state.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val initialDayRoute = rememberSaveable { Routes.day(state.selectedDate) }
    var savedTab by rememberSaveable { mutableStateOf(PlannerTab.DAY) }
    var visibleWeekStart by rememberSaveable { mutableStateOf<Long?>(null) }
    var visibleMonth by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedTab = PlannerTab.entries.firstOrNull { it.route == entry?.destination?.route } ?: savedTab
    val editing = Routes.isEditor(entry?.destination?.route)

    fun openEditor(route: String) {
        if (navController.currentDestination?.route == Routes.DAY) navController.navigate(route)
    }

    fun openTab(target: PlannerTab) {
        if (navController.currentDestination?.route == target.route) return
        if (target == PlannerTab.DAY) {
            navController.popBackStack(Routes.DAY, inclusive = false)
            return
        }
        val route = when (target) {
            PlannerTab.DAY -> Routes.day(state.selectedDate)
            PlannerTab.WEEK -> {
                val start = visibleWeekStart?.let(Routes::weekStart) ?: DateRules.weekStart(state.selectedDate)
                visibleWeekStart = start.toEpochDay()
                Routes.week(start)
            }
            PlannerTab.MONTH -> {
                val month = visibleMonth?.let(YearMonth::parse) ?: YearMonth.from(state.selectedDate)
                visibleMonth = month.toString()
                Routes.month(month)
            }
        }
        navController.navigate(route) {
            popUpTo(Routes.DAY)
            launchSingleTop = true
        }
    }

    LaunchedEffect(entry, state.selectedDate) {
        val current = entry ?: return@LaunchedEffect
        if (current.destination.route == Routes.DAY &&
            current.arguments?.getLong(Routes.EPOCH_DAY) != state.selectedDate.toEpochDay()
        ) {
            navController.navigate(Routes.day(state.selectedDate)) { launchSingleTop = true }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = { if (!editing) PlannerNavigation(selectedTab, ::openTab) },
    ) { insets ->
        NavHost(
            navController = navController,
            startDestination = initialDayRoute,
            modifier = Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets),
            enterTransition = { fadeIn(tween(RunoraDimensions.transitionMillis)) },
            exitTransition = { fadeOut(tween(RunoraDimensions.transitionMillis)) },
        ) {
            composable(Routes.DAY, listOf(navArgument(Routes.EPOCH_DAY) { type = NavType.LongType })) {
                DayScreen(
                    state = state,
                    onDateChange = dayViewModel::selectDate,
                    onToday = dayViewModel::goToToday,
                    onRetry = dayViewModel::retry,
                    onAdd = { kind, date -> openEditor(Routes.newEditor(kind, date)) },
                    onEdit = { kind, id -> openEditor(Routes.editEditor(kind, id)) },
                    onTaskCompleted = dayViewModel::changeTaskCompleted,
                    onTaskRetry = dayViewModel::retryTaskWrite,
                )
            }
            editorDestination(Routes.NEW_ACTIVITY, EditorKind.ACTIVITY, false, navController, editorFactory)
            editorDestination(Routes.EDIT_ACTIVITY, EditorKind.ACTIVITY, true, navController, editorFactory)
            editorDestination(Routes.NEW_TASK, EditorKind.TASK, false, navController, editorFactory)
            editorDestination(Routes.EDIT_TASK, EditorKind.TASK, true, navController, editorFactory)
            editorDestination(Routes.NEW_WORKOUT, EditorKind.WORKOUT, false, navController, editorFactory)
            editorDestination(Routes.EDIT_WORKOUT, EditorKind.WORKOUT, true, navController, editorFactory)
            editorDestination(Routes.NEW_EXERCISE, EditorKind.EXERCISE, false, navController, editorFactory)
            editorDestination(Routes.EDIT_EXERCISE, EditorKind.EXERCISE, true, navController, editorFactory)
            editorDestination(Routes.NEW_MEAL, EditorKind.MEAL, false, navController, editorFactory)
            editorDestination(Routes.EDIT_MEAL, EditorKind.MEAL, true, navController, editorFactory)
            composable(Routes.WEEK, listOf(navArgument(Routes.WEEK_START) { type = NavType.LongType })) { backStack ->
                val start = backStack.arguments?.getLong(Routes.WEEK_START)?.let(Routes::weekStart)
                val period = if (start == null) null else stringResource(
                    R.string.week_dates,
                    start.format(ShortDateFormat),
                    start.plusDays(6).format(ShortDateFormat),
                )
                OverviewScreen(R.string.nav_week, R.string.week_unavailable, period)
            }
            composable(
                Routes.MONTH,
                listOf(
                    navArgument(Routes.YEAR) { type = NavType.IntType },
                    navArgument(Routes.MONTH_NUMBER) { type = NavType.IntType },
                ),
            ) { backStack ->
                val period = backStack.arguments?.let {
                    Routes.yearMonth(it.getInt(Routes.YEAR), it.getInt(Routes.MONTH_NUMBER))
                }
                OverviewScreen(
                    R.string.nav_month,
                    R.string.month_unavailable,
                    period?.format(monthFormat)?.initialUppercase(),
                )
            }
        }
        DisposableEffect(navController) {
            if (!Routes.isEditor(navController.currentDestination?.route)) openTab(savedTab)
            val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
                PlannerTab.entries.firstOrNull { it.route == destination.route }?.let { savedTab = it }
            }
            navController.addOnDestinationChangedListener(listener)
            onDispose { navController.removeOnDestinationChangedListener(listener) }
        }
    }
}

private fun NavGraphBuilder.editorDestination(
    route: String,
    kind: EditorKind,
    existing: Boolean,
    navController: NavController,
    factory: (EditorKind, EditorTarget) -> ViewModelProvider.Factory,
) {
    val argument = when {
        existing -> Routes.ID
        kind == EditorKind.EXERCISE -> Routes.WORKOUT_ID
        else -> Routes.EPOCH_DAY
    }
    val argumentType = if (argument == Routes.EPOCH_DAY) NavType.LongType else NavType.StringType
    composable(route, listOf(navArgument(argument) { type = argumentType })) { entry ->
        val arguments = entry.arguments
        val target = remember(entry) {
            when (argument) {
                Routes.EPOCH_DAY -> arguments?.getLong(argument)?.let(DateRules::supportedDate)?.let(EditorTarget::New)
                else -> arguments?.getString(argument)?.takeIf { InputValidator.validateId(it).isEmpty() }?.let {
                    if (existing) EditorTarget.Existing(it) else EditorTarget.NewExercise(it)
                }
            } ?: EditorTarget.Invalid
        }
        val editor: PlanEditorViewModel = viewModel(factory = factory(kind, target))
        PlanEditorScreen(
            editor,
            onNavigate = { destination ->
                if (navController.currentBackStackEntry == entry) {
                    when (destination) {
                        is EditorNavigation.OpenWorkout ->
                            navController.navigate(Routes.editEditor(EditorKind.WORKOUT, destination.id)) {
                                popUpTo(Routes.NEW_WORKOUT) { inclusive = true }
                            }
                        is EditorNavigation.AddExercise -> navController.navigate(Routes.newExercise(destination.workoutId))
                        is EditorNavigation.EditExercise ->
                            navController.navigate(Routes.editEditor(EditorKind.EXERCISE, destination.id))
                        EditorNavigation.ReturnToDay -> navController.popBackStack(Routes.DAY, inclusive = false)
                    }
                }
            },
            onFinish = {
                if (navController.currentBackStackEntry == entry) navController.popBackStack()
            },
        )
    }
}

@Composable
private fun PlannerNavigation(selectedTab: PlannerTab, onSelect: (PlannerTab) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
            ) {
                PlannerTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val labelColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier.weight(1f).sizeIn(
                            minWidth = RunoraDimensions.touchTarget,
                            minHeight = RunoraDimensions.touchTarget,
                        ).selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) })
                            .padding(vertical = RunoraDimensions.compactSpace),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(RunoraDimensions.grid),
                    ) {
                        val indicator = if (selected) {
                            Modifier.background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small)
                        } else {
                            Modifier
                        }
                        Box(
                            modifier = Modifier.size(width = 56.dp, height = 32.dp).then(indicator),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painterResource(tab.icon),
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else labelColor,
                                modifier = Modifier.size(RunoraDimensions.icon),
                            )
                        }
                        Text(
                            stringResource(tab.title),
                            color = labelColor,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewScreen(@StringRes title: Int, @StringRes message: Int, period: String?) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = RunoraDimensions.pageInset, vertical = RunoraDimensions.compactSpace),
        verticalArrangement = Arrangement.spacedBy(RunoraDimensions.sectionGap),
    ) {
        BrandHeader()
        Text(
            text = stringResource(title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
        if (period != null) {
            Text(period, style = MaterialTheme.typography.bodyLarge)
        }
        EmptyMessage(stringResource(message))
    }
}
