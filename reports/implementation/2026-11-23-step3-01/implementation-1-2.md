## Implementation Report

**Status:** complete

**Scope and base:** `DESIGN.md` §12, step 3, supplemented by `SPEC.md`. DESIGN blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`. BASE and current HEAD `15d3f5dfeb2bbe6804b85d0516a243cdeaf8ad62`. This report concludes implementation phase 1, attempt 2. Independent verification has not started.

**Steps done:** Implemented Runora’s system light and dark themes, typography and dimensions, local vector artwork and adaptive icon. Added shared date, section, form, confirmation, loading, empty and error components. The read-only day screen observes the real Room repository and shows activities, tasks, training and meals. The production database starts empty. Deň, Týždeň and Mesiac have working navigation. The latter two explicitly say the summaries are unavailable. The selected day and tab survive Activity recreation, and system Back returns to the selected day. Confirmed and preserved the wrapper, product documents, Room v1 schema, database, repository, domain logic and existing tests. Steps 4–8 remain outside this implementation. The index is unchanged and both emulators are stopped.

**Files changed:** 39 source, resource and test files.

- Modified `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/runora/app/MainActivity.kt`, `app/src/main/java/com/runora/app/di/AppContainer.kt`, `app/src/main/res/values/strings.xml`, `app/src/main/res/values/themes.xml` and `app/src/main/res/values-night/themes.xml`.
- Added under `app/src/main/java/com/runora/app/ui/`: `components/BrandHeader.kt`, `components/DateHeader.kt`, `components/FormControls.kt`, `components/SectionCard.kt`, `components/StateMessages.kt`, `day/DayScreen.kt`, `day/DayViewModel.kt`, `navigation/Routes.kt`, `navigation/RunoraNavHost.kt`, `theme/Color.kt`, `theme/RunoraTheme.kt`, `theme/Shape.kt` and `theme/Type.kt`.
- Added under `app/src/main/res/drawable/`: `ic_activity.xml`, `ic_day.xml`, `ic_meals.xml`, `ic_month.xml`, `ic_next.xml`, `ic_previous.xml`, `ic_tasks.xml`, `ic_week.xml`, `ic_workout.xml`, `runora_book.xml` and `runora_ornament.xml`. Added `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`.
- Added under `app/src/androidTest/java/com/runora/app/`: `CommonComponentsUiTest.kt`, `DayNavigationUiTest.kt`, `DayScreenUiTest.kt`, `StartupUiTest.kt`, `ThemeUiTest.kt` and `UiEvidence.kt`. Added `app/src/test/java/com/runora/app/ui/day/DayViewModelTest.kt` and `app/src/test/java/com/runora/app/ui/theme/ColorContrastTest.kt`.

**Deviations from the plan:** None from the approved product scope. The initial native picker failed on API 26 with `BadTokenException`. After the window fix, its date headline still appeared in English on an English-system emulator. The final implementation uses the project’s pinned Material 3 Compose picker, localizes it to Slovak and applies the Runora theme. The retry and dialog buttons explicitly use the 12 dp control shape. The calendar tests identify the clickable day by localized date and tolerate the observed difference in weekday punctuation between API 26 and API 36.

**Tests and build:** Windows PowerShell, Temurin JDK `17.0.21.1+2`, Gradle wrapper `8.13`, SDK platform `36`, build tools `35.0.0`, ADB `37.0.3`. Both AOSP x86_64 AVDs used WHPX, 4 vCPU, 3 GiB configured RAM and 720 × 1600 px at 320 dpi, equivalent to 360 × 800 dp. API 26 was Android 8.0.0 build `OSR1.180418.004/4931640` with `com.android.launcher3/.Launcher`. API 36 was Android 16 build `BE2A.250530.026.D1/13818094` with `com.android.launcher3/.uioverrides.QuickstepLauncher`.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --offline --continue --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true' '-Pandroid.testInstrumentationRunnerArguments.class=com.runora.app.CommonComponentsUiTest'
```

- Final combined build, JVM tests and lint exited `0`. JVM tests passed **8/8**, including all four existing tests. Lint reported **0 errors and 7 warnings** covering pinned versions, the adaptive icon’s API qualifier and the picker’s locale configuration under App Bundle splitting.
- Ran the unfiltered connected command separately on API 26 and API 36. Both exited `0` with **31/31 passing**, including all 23 existing Android tests. Both XML reports show zero failures, errors and skips. The filtered command on API 36 with actual system `font_scale=2.0` also exited `0` with **1/1 passing**.
- The first attempt’s default-sandbox Gradle run exited `1` because it could not reach the daemon over loopback. The escalated offline retry passed. That attempt’s first API 26 connected run exited `1` with three new-test failures and was interrupted by the service usage limit before handoff. In attempt 2, the requested filtered rerun of `DayNavigationUiTest#emptyStartAndFutureDay`, `DayNavigationUiTest#datePickerCancelKeepsDayAndLeapDateRequiresConfirmation` and `DayScreenUiTest#observedRoomDayRendersAllCategoriesAndNextDayRemainsEmpty` exited `0`, with **3/3 passing**. Subsequent manual QA found that system Back reopened the restored month. The final implementation records tab changes from the Navigation Compose destination listener. Both final suites exercise Espresso Back, and both manual checks passed. The first API 36 connected run exited `1` with two date-selector failures. The final cross-API reruns passed using the same production APK.
- Debug APK `app/build/outputs/apk/debug/app-debug.apk` has SHA-256 `DC9A3CA822CB33D21BFFC42F57B8B966B051FB6E92E7B361BCD9E29E05600CCC`. It stayed byte-identical across the final test-only selector correction. `git diff --check` and the cached-diff check exited `0`. The protected-path BASE comparison also exited `0`.

Evidence is under `.gradle/runora-step3-implementer-01/`.

- Final build and XML: `attempt2-cross-api-build-unit-lint.log`, `attempt2-cross-api-lint.xml`, `attempt2-cross-api-jvm-results/`, `api26-attempt2-cross-api-connected.log`, `api26-attempt2-cross-api-android-results/`, `api36-attempt2-cross-api-connected.log`, `api36-attempt2-cross-api-android-results/` and `api36-attempt2-cross-api-font200-android-results/`.
- Production visual evidence: `api26-attempt2-final-visual.log` and `api36-attempt2-cross-api-visual.log`. Use the corresponding `api26-attempt2-final-` and `api36-attempt2-cross-api-` prefixes with `day-light.png`, `day-dark.png`, `date-picker-light.png`, `date-picker-dark.png`, `day-dark-font200.png` and `date-picker-dark-font200.png`. `api26-attempt2-final-day-dark-font200-scrolled.png` shows the lower sections. The corresponding API 36 scroll capture duplicated the top view.
- Fixture evidence: `api26-attempt2-cross-api-fixture-*.png` and `api36-attempt2-cross-api-fixture-*.png` show instrumented content, loading, error, month navigation, form, confirmation and picker states. `api36-attempt2-cross-api-font200-fixture-form-font200.png` and `api36-attempt2-cross-api-font200-fixture-confirmation-font200.png` use actual system font scale 2.0.
- Restoration, preservation and earlier failures: `api26-attempt2-final-recreation.log`, `api36-attempt2-cross-api-recreation.log` and matching hierarchy XML. `prerequisites.json` records matching BASE/current blobs. The earlier evidence remains in `first-build.log`, `api26-date-initial-crash.log`, `lint-initial.xml`, `api26-run1-connected.log`, `api26-run1-android-results/`, `api26-attempt2-recreation.log`, `api36-attempt2-final-connected.log` and `api36-attempt2-final-android-results/`. `attempt2-cross-api-apk-hashes.json` records both final APK hashes.

**Acceptance evidence:**

- **PASS, scoped AC-01/02/03 and M-01.** Built and launched the debug APK on both devices. Confirmed `Active default network: none`, Slovak startup, an empty production day after `pm clear com.runora.app`, and absence of `INTERNET` in the packaged manifest. Instrumented Room data rendered in all four categories and remained restricted to the selected day.
- **PASS, scoped AC-03/12.** Verified previous and next day, Dnes, date bounds, leap-day confirmation and cancellation, independent week/month anchors, Activity recreation and system Back. Manual checks changed `settings put system font_scale 1.15`, then confirmed that Month survived recreation and Back returned to the selected 24 November.
- **PASS, AC-23 and scoped AC-24/M-06.** `ThemeUiTest.systemLightDarkUsesRunora` and `ColorContrastTest.requiredPairsMeetThreshold` passed. Inspected production screenshots taken after `adb shell cmd uimode night no` and `adb shell cmd uimode night yes`, with UI modes `0x11` and `0x21` confirmed on both devices. Inspected date picker and day layout at `font_scale 2.0`, plus the actual 200% form and confirmation fixture on API 36. The screenshot tests and accessibility hierarchies verified scoped control labels and error semantics.
- **PASS, scoped AC-26/M-07.** `DayViewModelTest.readFailureIsNotEmpty` and the instrumented read failure test showed an error distinct from empty. Retry made a new repository subscription and rendered the successful result.
- **NOT_RUN.** Live TalkBack checks had no installed TalkBack service on the AOSP images. Full monthly summaries, production editor workflows and widget protocols belong to later steps.

**Environment blockers:** None for the requested step 3 build, instrumentation or visual checks. Live TalkBack was unavailable.

**Open questions:** None.
