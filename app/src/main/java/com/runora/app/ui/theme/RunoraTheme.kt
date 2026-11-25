package com.runora.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
internal fun RunoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) RunoraDarkColors else RunoraLightColors,
        typography = RunoraTypography,
        shapes = RunoraShapes,
        content = content,
    )
}
