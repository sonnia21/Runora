package com.runora.app.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import com.runora.app.R
import com.runora.app.ui.components.RunoraTextField
import com.runora.app.ui.theme.RunoraDimensions
import java.time.LocalTime

/** A 24-hour picker with empty inputs for an activity that has no chosen time yet. */
@Composable
internal fun RunoraTimePicker(
    initialTime: LocalTime?,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    var hour by rememberSaveable { mutableStateOf(initialTime?.hour?.twoDigits().orEmpty()) }
    var minute by rememberSaveable { mutableStateOf(initialTime?.minute?.twoDigits().orEmpty()) }
    val selectedHour = hour.clockPart(0..23)
    val selectedMinute = minute.clockPart(0..59)
    val numberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(RunoraDimensions.cardInset)) {
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(RunoraDimensions.compactSpace),
                ) {
                    Text(stringResource(R.string.time_picker_title), style = MaterialTheme.typography.titleLarge)
                    RunoraTextField(
                        value = hour,
                        onValueChange = { hour = it },
                        label = stringResource(R.string.time_picker_hour),
                        fieldError = if (hour.isNotEmpty() && selectedHour == null) {
                            stringResource(R.string.time_picker_invalid_hour)
                        } else null,
                        keyboardOptions = numberKeyboard,
                    )
                    RunoraTextField(
                        value = minute,
                        onValueChange = { minute = it },
                        label = stringResource(R.string.time_picker_minute),
                        fieldError = if (minute.isNotEmpty() && selectedMinute == null) {
                            stringResource(R.string.time_picker_invalid_minute)
                        } else null,
                        keyboardOptions = numberKeyboard,
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.sizeIn(minHeight = RunoraDimensions.touchTarget),
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                    TextButton(
                        onClick = {
                            if (selectedHour != null && selectedMinute != null) {
                                onConfirm(LocalTime.of(selectedHour, selectedMinute))
                            }
                        },
                        enabled = selectedHour != null && selectedMinute != null,
                        modifier = Modifier.sizeIn(minHeight = RunoraDimensions.touchTarget),
                    ) {
                        Text(stringResource(R.string.confirm_date))
                    }
                }
            }
        }
    }
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')

private fun String.clockPart(range: IntRange): Int? =
    takeIf { length in 1..2 && all { it in '0'..'9' } }?.toInt()?.takeIf { it in range }
