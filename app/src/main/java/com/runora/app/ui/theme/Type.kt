package com.runora.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun heading(size: Int, height: Int) = TextStyle(
    fontFamily = FontFamily.Serif,
    fontSize = size.sp,
    lineHeight = height.sp,
)

private fun body(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = height.sp,
)

internal val RunoraTypography = Typography(
    displayLarge = heading(30, 36),
    displayMedium = heading(30, 36),
    displaySmall = heading(30, 36),
    headlineLarge = heading(24, 30),
    headlineMedium = heading(24, 30),
    headlineSmall = heading(24, 30),
    titleLarge = heading(20, 26),
    titleMedium = body(16, 24, FontWeight.Medium),
    titleSmall = body(14, 20, FontWeight.Medium),
    bodyLarge = body(16, 24),
    bodyMedium = body(14, 20),
    bodySmall = body(12, 16),
    labelLarge = body(14, 20, FontWeight.Medium),
    labelMedium = body(12, 16, FontWeight.Medium),
    labelSmall = body(12, 16, FontWeight.Medium),
)
