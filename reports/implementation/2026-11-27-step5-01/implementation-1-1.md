## Implementation Report

**Status:** complete

**Scope and base:** `DESIGN.md` §12, step 5, US-07–US-11. Design blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, BASE `a6c7e62ba28c5a9ad30640afa7de4c91bf0cc68e`.

**Steps done:** Confirmed prerequisites in the wrapper, Room v1, daily plan, and activity and task editors. Connected workout, exercise, and meal editors to the daily plan and real Room repository. Workouts enforce one per day, open the existing workout on conflict, and require saving the header before adding exercises. Completion and reorder persist independently of the header draft. Opening an exercise from a dirty workout prompts the user to save, discard, or continue editing. Exercise CRUD supports exact hundredths of a kilogram, distinct absent and zero weights, and transactional order. Meal CRUD requires an explicit type, supports duplicate types, and allows clearing the optional time and note. All three editors preserve drafts through recreation, guard against duplicate writes, and handle loading, errors, missing records, and confirmed deletion. Week and month overviews and the widget are later steps.

**Files changed:** Production files under `app/src/main/java/com/runora/app/` include `data/repository/RoomPlannerRepository.kt`, `di/AppContainer.kt`, `domain/InputValidator.kt`, `ui/components/{DateHeader,MealLabels}.kt`, `ui/day/DayScreen.kt`, `ui/editor/{EditorDraft,PlanEditorScreen,PlanEditorViewModel,WorkoutAndMealControls}.kt`, and `ui/navigation/{Routes,RunoraNavHost}.kt`. Slovak resources are in `app/src/main/res/values/strings.xml`. Instrumented tests under `app/src/androidTest/java/com/runora/app/` include `DayScreenUiTest.kt`, `DeleteUiTest.kt`, `PlanUiFixture.kt`, and the new `ExerciseUiTest.kt`, `MealUiTest.kt`, `TrainingMealEditorUiTest.kt`, and `WorkoutUiTest.kt`.

**Deviations from the plan:** None. The existing `DayScreenUiTest` now asserts that workout and meal rows open their editors and retains the original content, order, and date assertions. The first API 36 suite found that a missing meal type showed an error without moving focus in touch mode. The picker focus correction passed the targeted test and both final suites. An earlier API 26 walkthrough stopped when system Back dismissed the keyboard reopened by rotation. The walkthrough script now uses the editor’s Späť action for the discard check, and the final walkthrough completed on both APIs.

**Tests and build:** On Windows PowerShell, with Temurin 17.0.21.1, Android SDK Platform 36 rev. 2, Build Tools 35.0.0, and the offline Gradle cache, ran the following on each emulator:

```powershell
.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' -I .gradle/runora-step5-implementer-01/build.init.gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'
```

Both invocations exited 0. XML confirms 15 JVM tests and 52 instrumented tests per API, with zero failures or skips and every baseline test present. Lint reported zero errors and the existing `AppBundleLocaleChanges` and `ObsoleteSdkInt` warnings. `git diff --check` exited 0. All 20 candidate source hashes matched before and after the final suites.

The manual command `& .gradle/runora-step5-implementer-01/manual.ps1 -Api 26` and the same command with `-Api 36` each exited 0. The AOSP x86_64 emulators used 720 × 1600 pixels at 320 dpi, 360 × 800 dp, four vCPUs, and approximately 3 GiB RAM. API 26 used Launcher3 and API 36 used Quickstep. Both reported `Active default network: none`. Display settings were restored and both emulators were shut down. API 26 received an explicit font restoration to 1.0 after the final walkthrough discovered that the earlier run’s 2.0 setting had persisted.

Final evidence is under `.gradle/runora-step5-implementer-01/` in `api26-final-connected.log`, `api36-final-connected.log`, `api26-final-exits.log`, `api36-final-exits.log`, `final-test-inventory.log`, `jvm-results/TEST-*.xml`, `api26-results/TEST-*.xml`, `api36-results/TEST-*.xml`, `lint-results-debug.xml`, and the `api{26,36}-manual.log`, PNGs, and UI hierarchies. Each final walkthrough captured 13 PNGs. `api36-initial-*`, `api36-meal-focus-probe.*`, `api26-pre-focus-*`, and `api26-manual-resume.log` are diagnostic evidence from earlier runs. `api26-settings-recovery-*` records the final display restoration and shutdown.

**Acceptance evidence:** PASS for step 5 coverage of AC-06–AC-09, AC-19, AC-20, AC-25, and editor read and write recovery under AC-26. The suites include `WorkoutUiTest.deleteIncludesExercises`, `DeleteUiTest.cancelAndConfirmEachEntity`, exercise limits and focus, persisted ordering and rollback, stale workout completion, draft decisions, duplicate meal types, and missing-record handling. Both actual APK walkthroughs passed offline startup, workout and meal workflows, persistence after force-stop and relaunch, and the scoped light, dark, 360 dp, 200% font, and rotation checks. Both UI hierarchies recorded focus on the missing meal type selector. No Runora ANR appeared in either emulator’s checked event log. TalkBack and the physical-phone protocol are NOT_RUN as requested. Full MVP acceptance remains outside this step.

**Environment blockers:** None remaining for the requested checks. The initial default-sandbox Gradle attempt exited 1 on its local daemon connection. The approved local retry and both final device runs completed.

**Open questions:** None.
