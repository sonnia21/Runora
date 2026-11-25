## Verification Report

**Verdict:** FAIL

**Root cause of FAIL:** implementation

**Scope and snapshot:** `DESIGN.md` §12 step 3, design blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, supplemented by `SPEC.md`. Round 1 verified candidate `step3-v1` against BASE `15d3f5dfeb2bbe6804b85d0516a243cdeaf8ad62`. The user authorized continuing the existing uncommitted work against this BASE. Before and after verification, all 110 manifest hashes and lengths, all 33 new-file contents, the six-file tracked diff, status, HEAD and index matched. I made no source or index changes.

**Own test run:** Evidence is in [the independent verifier directory](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-01>). Commands ran from the project root with Temurin `17.0.21.1+2`, Gradle `8.13`, SDK 36, build tools `35.0.0` and platform tools `37.0.3`.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --rerun-tasks --offline --continue --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true' '-Pandroid.testInstrumentationRunnerArguments.class=com.runora.app.CommonComponentsUiTest'
```

| Check | Independent result |
|---|---|
| Forced build, JVM tests, lint, instrumentation APK | Exit `0`, all 80 tasks executed, JVM **8/8**, lint **0 errors, 7 warnings**. Initial sandbox attempt exited `1` on the local daemon connection. The authorized offline retry completed. See `build-forced.log`, `jvm/`, `lint.xml`. |
| API 26 and API 36 unfiltered suites | Exit `0` on each, **31/31 each**, zero errors, failures or skips. Matched all 23 previous Android tests by name on both devices. See `api26-android-results/TEST-Runora_API_26(AVD) - 8.0.0-_app-.xml` and `api36-android-results/TEST-Runora_API_36(AVD) - 16-_app-.xml`. |
| Actual system `font_scale=2.0`, filtered form and confirmation | Exit `0`, **1/1 on each API**. See `api26-largefont-android-results/`, `api36-largefont-android-results/` and `api{26,36}-largefont-fixture-*.png`. |
| Packaged and installed artifacts | Production debug APK SHA-256 `EEDA8AC02EC39A6DEFA235BFF78C0FE77F2300A3B548D87E08E31B67D3B72426`, independently matched on both installed devices. Test APK SHA-256 `A2540DD6FEF5905631DBF1DF46D8BBC2159BBDB582E3AB3305EEADEAD33F6B52`. Packaged manifest confirms minSdk 26, target 36, launcher `MainActivity` and absence of `INTERNET`. |
| Device configuration | AOSP x86_64, WHPX, 4 vCPU, 3072 MiB configured, 720 × 1600 px at 320 dpi, equivalent to 360 × 800 dp. API 26 ran Android 8.0.0 `OSR1.180418.004/4931640`, launcher `com.android.launcher3/.Launcher`. API 36 ran Android 16 `BE2A.250530.026.D1/13818094`, launcher `com.android.launcher3/.uioverrides.QuickstepLauncher`. |

The production checks used `adb install -r -t app/build/outputs/apk/debug/app-debug.apk`, `adb shell pm clear com.runora.app`, `adb shell cmd uimode night no` and `yes`, and `adb shell settings put system font_scale` with `1.0`, `1.15` and `2.0`. Both AVDs reported `Active default network: none`. Direct SQLite counts returned zero for activities, tasks, workouts, meals and exercises on both. An initial API 26 helper invocation stopped at unsupported `svc wifi disable`. The rerun checked actual connectivity and completed. Both devices were returned to font `1.0`, their original night and rotation settings, and shut down.

**Plan compliance:** All six modifications and 33 additions were reviewed. The production day observes `RoomPlannerRepository` and exposes read-only rows. Week and Month retain independent periods and explicitly describe unavailable summaries. Existing database, schema, domain, repository, wrapper, product documents and previous tests match BASE. The candidate stays within step 3. One functional defect remains in the common date picker.

**Acceptance evidence:**

- **PASS — scoped AC-01/02/03, M-01.** Clean offline Slovak startup, empty production day, and real Room invalidation rendering all four populated categories. The adjacent day remained empty. `DayNavigationUiTest.emptyStartAndFutureDay` and `DayScreenUiTest.observedRoomDayRendersAllCategoriesAndNextDayRemainsEmpty` passed on both APIs.
- **PASS — scoped AC-03/12 in portrait.** Previous/next, Dnes, range clamping, disabled boundary arrows, leap-day confirmation and cancellation, and independent week/month periods passed. `DayNavigationUiTest.datePickerCancelKeepsDayAndLeapDateRequiresConfirmation` passed on both APIs. A real Activity recreation retained Month, then Android Back returned to the previously selected 24 November. See `api{26,36}-restore.log` and matching `*-month-after-recreate.xml` and `*-day-after-recreate-and-back.xml`.
- **PASS — AC-23 and portrait portion of AC-24/M-06.** Inspected fresh light/dark Day, Month, calendar, 200% scrolled-day, form and confirmation captures. Both devices reported modes `0x11` and `0x21`. Sampled background/card pixels matched `#F5EFDF/#FFF9ED` and `#111C1A/#1B2A26`. Portrait calendar cells measured 48 × 48 dp. See `api{26,36}-{day,month,date-picker}-{light,dark}.{png,xml}`, `*-day-dark-font200-scrolled.{png,xml}`, `*-date-picker-dark-font200.{png,xml}` and `*-fixture-*.png`.
- **FAIL — common date picker after rotation.** Valid dates become unreachable in landscape on both reference devices at default font size. See finding 1.
- **PASS — scoped AC-26/M-07.** Loading, read failure, error semantics, retry, a second repository subscription and subsequent successful empty state were independently verified on both APIs and in the JVM suite.
- **NOT_RUN — live TalkBack.** Neither AOSP image provided TalkBack. Full editor, summary, widget, physical-device and whole-MVP protocols belong to later steps.

**Findings:**

1. **High · implementation.** The shared picker constrains its calendar to the height remaining above the action row without providing vertical scrolling. I opened November 2026, rotated the reference AVD to 800 × 360 dp at 100% font, and swiped upward in the calendar. Only the rows for 9–15 and 16–22 were fully visible. November 1 and 30 were absent from the accessibility hierarchy, and several remaining day targets measured only 4 dp high. On **both** APIs the screenshot after the swipe was byte-identical to the one before it. This prevents selecting valid dates while the phone remains in landscape. The reproduction is in `rotate.ps1`; it uses `adb shell settings put system accelerometer_rotation 0`, `adb shell settings put system user_rotation 1` and `adb shell input swipe 800 490 800 230 600`. A repair should allow the first and last rows of a six-row month to be reached and selected after rotation, with confirm and cancel accessible. [DateHeader.kt, line 166](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/app/src/main/java/com/runora/app/ui/components/DateHeader.kt:166>) · [API 26 screenshot](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-01/api26-rotate-after-swipe.png>) · [API 36 screenshot](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-01/api36-rotate-after-swipe.png>) · [API 36 hierarchy](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-01/api36-rotate-after-swipe.xml>)

**Recommendation:** send back to implementer
