package com.runora.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

internal object RunoraDimensions {
    val grid = 4.dp
    val compactSpace = 8.dp
    val sectionGap = 12.dp
    val pageInset = 16.dp
    val cardInset = 16.dp
    val border = 1.dp
    val touchTarget = 48.dp
    val icon = 24.dp
    const val transitionMillis = 180
}

private val control = RoundedCornerShape(12.dp)
private val card = RoundedCornerShape(20.dp)

internal val RunoraShapes = Shapes(
    extraSmall = control,
    small = control,
    medium = control,
    large = card,
    extraLarge = card,
)
