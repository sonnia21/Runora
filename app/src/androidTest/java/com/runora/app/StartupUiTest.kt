package com.runora.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class StartupUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchesSlovakWithoutAccount() {
        compose.onNodeWithText("Runora").assertIsDisplayed()
        compose.onNodeWithText("Dnes").assertIsDisplayed()
        compose.onNodeWithText("Deň").assertIsDisplayed()
        compose.onNodeWithText("Týždeň").assertIsDisplayed()
        compose.onNodeWithText("Mesiac").assertIsDisplayed()
    }
}
