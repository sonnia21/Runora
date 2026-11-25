package com.runora.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorContrastTest {
    @Test
    fun requiredPairsMeetThreshold() {
        for ((theme, colors) in listOf("Light" to RunoraLightColors, "Dark" to RunoraDarkColors)) {
            val textPairs = mapOf(
                "background text" to (colors.onBackground to colors.background),
                "body" to (colors.onSurface to colors.surface),
                "supporting text on card" to (colors.onSurfaceVariant to colors.surface),
                "supporting text on page" to (colors.onSurfaceVariant to colors.background),
                "supporting text on variant" to (colors.onSurfaceVariant to colors.surfaceVariant),
                "primary text on card" to (colors.primary to colors.surface),
                "primary heading on page" to (colors.primary to colors.background),
                "primary button" to (colors.onPrimary to colors.primary),
                "primary container" to (colors.onPrimaryContainer to colors.primaryContainer),
                "secondary" to (colors.onSecondary to colors.secondary),
                "secondary container" to (colors.onSecondaryContainer to colors.secondaryContainer),
                "tertiary" to (colors.onTertiary to colors.tertiary),
                "tertiary container" to (colors.onTertiaryContainer to colors.tertiaryContainer),
                "field error" to (colors.error to colors.surface),
                "error" to (colors.onError to colors.error),
                "error container" to (colors.onErrorContainer to colors.errorContainer),
                "inverse surface" to (colors.inverseOnSurface to colors.inverseSurface),
                "inverse primary" to (colors.inversePrimary to colors.inverseSurface),
                "surface container" to (colors.onSurface to colors.surfaceContainerHigh),
            )
            textPairs.forEach { (name, pair) -> assertContrast("$theme $name", pair, 4.5) }

            val nonTextPairs = mapOf(
                "outline on card" to (colors.outline to colors.surface),
                "outline on page" to (colors.outline to colors.background),
                "outline on variant" to (colors.outline to colors.surfaceVariant),
                "selected icon" to (colors.onPrimaryContainer to colors.primaryContainer),
                "navigation icons" to (colors.onSurfaceVariant to colors.surface),
            )
            nonTextPairs.forEach { (name, pair) -> assertContrast("$theme $name", pair, 3.0) }
        }
    }

    private fun assertContrast(label: String, pair: Pair<Color, Color>, threshold: Double) {
        val first = pair.first.luminance()
        val second = pair.second.luminance()
        val ratio = (maxOf(first, second) + 0.05) / (minOf(first, second) + 0.05)
        assertTrue("$label contrast is $ratio, required $threshold", ratio >= threshold)
    }
}
