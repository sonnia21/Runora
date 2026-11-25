package com.runora.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.runora.app.ui.components.RunoraConfirmationDialog
import com.runora.app.ui.components.RunoraTextField
import com.runora.app.ui.components.SectionCard
import com.runora.app.ui.theme.RunoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CommonComponentsUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun formAndConfirmationReflowAt200PercentAndKeepTheirActions() {
        val restoration = StateRestorationTester(compose)
        var confirmations = 0
        val error = "Zadaj názov."
        restoration.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                RunoraTheme {
                    var draft by rememberSaveable { mutableStateOf("") }
                    var confirming by rememberSaveable { mutableStateOf(false) }
                    Surface {
                        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                            SectionCard("Formulár", R.drawable.ic_tasks) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    RunoraTextField(
                                        value = draft,
                                        onValueChange = { draft = it },
                                        label = "Názov",
                                        fieldError = if (draft.isEmpty()) error else null,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    )
                                    Button(
                                        onClick = { confirming = true },
                                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                                    ) {
                                        Text("Zahodiť zmeny")
                                    }
                                }
                            }
                        }
                    }
                    if (confirming) {
                        RunoraConfirmationDialog(
                            title = "Zahodiť zmeny?",
                            message = "Rozpracované zmeny sa zahodia.",
                            confirmLabel = "Zahodiť",
                            dismissLabel = "Pokračovať v úprave",
                            onConfirm = { confirmations++; confirming = false },
                            onDismiss = { confirming = false },
                            destructive = true,
                        )
                    }
                }
            }
        }

        val field = compose.onNode(hasSetTextAction())
        compose.onNodeWithText(error).assertIsDisplayed()
        field.assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, error))
        captureUiEvidence("fixture-form-font200")
        field.performTextInput("Čítanie")
        field.performImeAction()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Čítanie").assertIsDisplayed()

        compose.onNodeWithText("Zahodiť zmeny").performScrollTo().assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithText("Pokračovať v úprave").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        compose.onNodeWithText("Zahodiť").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        captureUiEvidence("fixture-confirmation-font200")
        compose.onNodeWithText("Pokračovať v úprave").performClick()
        compose.onNodeWithText("Čítanie").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, confirmations) }

        compose.onNodeWithText("Zahodiť zmeny").performClick()
        compose.onNodeWithText("Zahodiť").performClick()
        compose.runOnIdle { assertEquals(1, confirmations) }
    }
}
