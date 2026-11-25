package com.runora.app

import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

internal fun captureUiEvidence(name: String) {
    val arguments = InstrumentationRegistry.getArguments()
    if (arguments.getString("runoraCaptureScreenshots") != "true") return
    val directory = File(checkNotNull(arguments.getString("additionalTestOutputDir")))
    check(directory.isDirectory || directory.mkdirs())
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    instrumentation.waitForIdleSync()
    val screenshot = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
    File(directory, "$name.png").outputStream().use { output ->
        check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, output))
    }
    screenshot.recycle()
}
