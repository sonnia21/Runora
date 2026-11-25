package com.runora.app

import android.content.res.Configuration
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.runora.app.ui.theme.RunoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ThemeUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun systemLightDarkUsesRunora() {
        var mode by mutableIntStateOf(Configuration.UI_MODE_NIGHT_NO)
        lateinit var renderedColors: ColorScheme
        lateinit var renderedType: Typography
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or mode
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                RunoraTheme {
                    val colors = MaterialTheme.colorScheme
                    val type = MaterialTheme.typography
                    SideEffect {
                        renderedColors = colors
                        renderedType = type
                    }
                    Text("Štvrtok, jedlá a úlohy")
                }
            }
        }

        compose.runOnIdle {
            assertEquals(Color(0xFFF5EFDF), renderedColors.background)
            assertEquals(Color(0xFFFFF9ED), renderedColors.surface)
            assertEquals(Color(0xFF245C46), renderedColors.primary)
            assertEquals(Color(0xFF725521), renderedColors.secondary)
            assertEquals(FontFamily.Serif, renderedType.displayLarge.fontFamily)
            assertEquals(30.sp, renderedType.displayLarge.fontSize)
            assertEquals(36.sp, renderedType.displayLarge.lineHeight)
            assertEquals(FontFamily.Serif, renderedType.headlineMedium.fontFamily)
            assertEquals(24.sp, renderedType.headlineMedium.fontSize)
            assertEquals(20.sp, renderedType.titleLarge.fontSize)
            assertEquals(FontFamily.SansSerif, renderedType.bodyLarge.fontFamily)
            assertEquals(24.sp, renderedType.bodyLarge.lineHeight)
            mode = Configuration.UI_MODE_NIGHT_YES
        }
        compose.runOnIdle {
            assertEquals(Color(0xFF111C1A), renderedColors.background)
            assertEquals(Color(0xFF1B2A26), renderedColors.surface)
            assertEquals(Color(0xFFA6D7B6), renderedColors.primary)
            assertEquals(Color(0xFFD8BC78), renderedColors.secondary)
        }
    }
}
