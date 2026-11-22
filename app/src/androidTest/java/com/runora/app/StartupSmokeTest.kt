package com.runora.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupSmokeTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchesRunoraWithApplicationContainer() {
        compose.onRoot().assertExists()

        compose.activityRule.scenario.onActivity { activity ->
            val application = activity.application as RunoraApplication
            val launcher = activity.packageManager.getLaunchIntentForPackage(activity.packageName)

            assertEquals(MainActivity::class.java.name, launcher?.component?.className)
            assertEquals("Runora", application.getString(R.string.app_name))
            assertSame(application, application.container.applicationContext)
        }
    }
}
