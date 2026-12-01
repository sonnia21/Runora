package com.runora.app.ui.components

import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.runora.app.R
import com.runora.app.domain.DateRules
import com.runora.app.ui.theme.RunoraDimensions
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val SlovakLocale: Locale = Locale.forLanguageTag("sk-SK")
internal val ShortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d. M. uuuu", SlovakLocale)
private val weekdayFormat = DateTimeFormatter.ofPattern("EEEE", SlovakLocale)
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", SlovakLocale)

internal fun LocalTime.displayTime(): String = format(timeFormat)
internal fun String.initialUppercase(): String = replaceFirstChar { it.titlecase(SlovakLocale) }

@Composable
internal fun DateHeader(
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingDate by rememberSaveable { mutableStateOf(false) }
    val weekday = date.format(weekdayFormat).initialUppercase()
    val shortDate = date.format(ShortDateFormat)
    val chooseDate = stringResource(R.string.choose_date, "$weekday $shortDate")
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RunoraDimensions.grid),
        ) {
            DateArrow(R.drawable.ic_previous, R.string.previous_day, date > DateRules.firstDate) {
                onDateChange(date.minusDays(1))
            }
            TextButton(
                onClick = { choosingDate = true },
                modifier = Modifier.weight(1f)
                    .sizeIn(minHeight = RunoraDimensions.touchTarget)
                    .semantics {
                        heading()
                        contentDescription = chooseDate
                    },
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(weekday, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                    Text(shortDate, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                }
            }
            DateArrow(R.drawable.ic_next, R.string.next_day, date < DateRules.lastDate) {
                onDateChange(date.plusDays(1))
            }
        }
        TextButton(
            onClick = onToday,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.sizeIn(
                minWidth = RunoraDimensions.touchTarget,
                minHeight = RunoraDimensions.touchTarget,
            ),
        ) {
            Text(stringResource(R.string.today))
        }
    }
    if (choosingDate) {
        RunoraDatePicker(
            initialDate = date,
            onDateSelected = onDateChange,
            onDismiss = { choosingDate = false },
        )
    }
}

@Composable
private fun DateArrow(icon: Int, description: Int, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick, modifier = Modifier.size(RunoraDimensions.touchTarget), enabled = enabled) {
        Icon(painterResource(icon), contentDescription = stringResource(description))
    }
}

@Composable
internal fun rememberSlovakContext(): android.content.Context {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val slovakConfiguration = remember(configuration) {
        Configuration(configuration).apply { setLocales(LocaleList(SlovakLocale)) }
    }
    return remember(context, slovakConfiguration) {
        context.createConfigurationContext(slovakConfiguration)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun RunoraDatePicker(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val slovakContext = rememberSlovakContext()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(
            LocalContext provides slovakContext,
            LocalConfiguration provides slovakContext.resources.configuration,
        ) {
            val pickerState = rememberDatePickerState(
                initialSelectedDateMillis = initialDate.toEpochDay() * MILLIS_PER_DAY,
                yearRange = DateRules.firstDate.year..DateRules.lastDate.year,
            )
            val selected = pickerState.selectedDateMillis?.let { LocalDate.ofEpochDay(it / MILLIS_PER_DAY) }
            Surface(
                // The calendar needs the full 360 dp to fit its seven day columns.
                modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    DatePicker(
                        state = pickerState,
                        // Keep the actions visible while the calendar scrolls at its full row height.
                        modifier = Modifier.weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        showModeToggle = false,
                        colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(
                            horizontal = RunoraDimensions.compactSpace,
                            vertical = RunoraDimensions.grid,
                        ),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.sizeIn(minHeight = RunoraDimensions.touchTarget),
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                        TextButton(
                            onClick = {
                                if (selected != null) onDateSelected(selected)
                                onDismiss()
                            },
                            enabled = selected != null,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.sizeIn(minHeight = RunoraDimensions.touchTarget),
                        ) {
                            Text(stringResource(R.string.confirm_date))
                        }
                    }
                }
            }
        }
    }
}

private const val MILLIS_PER_DAY = 86_400_000L
