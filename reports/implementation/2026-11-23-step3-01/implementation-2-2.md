## Implementation Report

**Status:** complete

**Scope and base:** DESIGN §12 step 3, phase 2 attempt 2. BASE `15d3f5dfeb2bbe6804b85d0516a243cdeaf8ad62`, DESIGN blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, SPEC blob `f279845c3052a705a5830f0776eee7c2e3d9cd58`.

**Steps done:** Made the shared date picker vertically scrollable at its natural row height while keeping **Zrušiť** and **Potvrdiť** visible below it. Added a regression that opens November 2026 in portrait, triggers real Android rotation, verifies Activity recreation, and selects both endpoint dates with touch input. It checks the visible 48 × 48 dp targets, cancellation, and confirmation. The wrapper, Room schema, and repository prerequisites were checked against BASE. Both full device suites included all 23 BASE Android tests by name. HEAD is at BASE, the index is empty, and source writes are finished.

**Files changed:**

- [DateHeader.kt](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/app/src/main/java/com/runora/app/ui/components/DateHeader.kt:169)
- [DatePickerRotationUiTest.kt](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/app/src/androidTest/java/com/runora/app/DatePickerRotationUiTest.kt:39)

**Deviations from the plan:** None. The final regression uses physical swipe gestures. The first test driver used Compose `performScrollTo`, which operated on the inner horizontal month list and failed to reach the last row.

**Tests and build:** Temurin `17.0.21.1+2`, Gradle `8.13`, SDK 36, build tools `35.0.0`, platform tools `37.0.3`. The AOSP x86_64 AVDs used WHPX, 4 vCPUs, 3072 MiB, and 720 × 1600 px at 320 dpi. Portrait was 360 × 800 dp and landscape was 800 × 360 dp. API 26 was Android `8.0.0/OSR1.180418.004` with Launcher3. API 36 was Android `16/BE2A.250530.026.D1` with Quickstep. [Evidence directory](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-repair-02)

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --offline --continue --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true' '-Pandroid.testInstrumentationRunnerArguments.class=com.runora.app.CommonComponentsUiTest,com.runora.app.DatePickerRotationUiTest'
```

| Check | Result | Evidence in the directory |
|---|---|---|
| Final debug APK, JVM suite, lint, test APK | Exit `0`. JVM **8/8**, lint **0 errors and 7 warnings**. | `final-build-unit-lint-apks.log`, `final-jvm-results/`, `final-lint.xml` |
| Unfiltered API 26 and API 36 | Exit `0` each. **32/32** each, including all 23 BASE tests. Zero failures, errors, or skips. | `api26-final-retry-*`, `api36-final-*`, `suite-summary.txt` |
| Actual `font_scale=2.0` on both APIs | Filtered command exit `0` each. **2/2** each for rotation and common form/confirmation. | `api26-font200-*`, `api36-font200-*` |
| API 26 before the fix | Targeted command with only `DatePickerRotationUiTest` exited `1` as expected. November 1 was invisible after rotation. | `api26-before-fix-*` |
| API 26 first run after the layout repair | Exit `1`, **31/32**. The initial scroll test driver did not reach November 30. The physical-swipe regression passed the final runs above. | `api26-final-connected.log`, `api26-final-android-results/` |

The packaged production APK installed on both devices matched SHA-256 `E066B7F00065EC4BE525816516B39432765440EB081451C73777E27228F589F0`. The test APK was `3A569A572E884DC6E9100A7C3342AA9D9CF4AE0AAA538BCA5CF7350B1A40F6AC`. Badging confirmed minSdk 26, targetSdk 36, and the launcher Activity. The packaged permissions omit `INTERNET`. [APK hashes](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-repair-02/final-apk-hashes.json)

**Acceptance evidence:**

- **PASS — scoped AC-03/12/24.** The final regression selected November 1 and 30 after real rotation at 100% and 200% on both APIs. ADB touch-input replay against the installed production APK passed at 200% on API 26 and at both font scales on API 36. Each endpoint measured 96 × 96 px. Cancellation kept the original date, and confirmation changed it to November 30. The ADB replay used `adb install -r -t`, system rotation controls, `adb shell input swipe`, `input tap`, `uiautomator dump`, and `screencap`. [API 26 regression at 100%](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-repair-02/api26-final-retry-fixture-date-picker-landscape-last.png) · [API 26 production at 200%](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-repair-02/api26-landscape-font20-last-selected.png) · [API 36 production at 100%](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-repair-02/api36-landscape-font100-last-selected.png) · [API 36 production at 200%](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-repair-02/api36-landscape-font200-last-selected.png)
- **PASS — scoped AC-01/02/03/23/26 and M-01/06/07.** Inspected fresh light/dark Day, Month, and calendar captures, plus large-font Day, calendar, form, and confirmation captures on both APIs. Both devices reported no active default network and zero records in all five production tables. Room-backed day rendering and loading/error/retry tests passed. Actual Activity recreation preserved Month and Back returned to the selected Day. Evidence includes `api{26,36}-visual.log`, `api{26,36}-recreation.log`, and the corresponding PNG/XML files.
- **NOT_RUN — extra standalone production ADB replay at API 26 and 100%.** Initial helper attempts hit a button XPath mismatch, APK removal after Gradle instrumentation, and portrait rotation that did not apply. The last replay encountered a **System UI isn't responding** dialog following a delayed emulator boot. The API 26 automated rotation regression at 100% and the production replay at 200% both passed. The helper failures are preserved in `api26-landscape-font100*.log`, `api26-rotation-rechecked-run.log`, and `api26-rotation-recovered-run.log`. [System UI evidence](C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-repair-02/api26-landscape-font100-rechecked-portrait.xml)
- **NOT_RUN — live TalkBack.** Neither AOSP image supplied TalkBack. Full editor, summary, widget, physical-device, and whole-MVP protocols belong to later steps.

**Environment blockers:** The initial sandboxed ADB invocation exited `1` at the local daemon connection. Authorized local execution restored ADB and Gradle access. The extra API 26 replay and live TalkBack limitations are recorded above. Device font, night mode, and rotation settings were restored, both AVDs were shut down, and final `adb devices -l` listed no devices.

**Open questions:** none.
