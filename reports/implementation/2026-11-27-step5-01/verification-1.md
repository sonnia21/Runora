## Verification Report

**Verdict:** FAIL

**Root cause of FAIL:** implementation

**Scope and snapshot:** `DESIGN.md` §12, step 5, US-07–US-11. Design blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, BASE `a6c7e62ba28c5a9ad30640afa7de4c91bf0cc68e`, candidate `step5-v1`, verification round 1. Before and after verification, all 129 manifest hashes, all seven new files, the complete 1,392-line diff, HEAD and the Git index matched the frozen snapshot.

**Own test run:** I ran the following command separately with only the designated API 26 or API 36 emulator connected. Both runs exited 0.

```powershell
.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' -I .gradle/runora-step5-verifier-01/build.init.gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'
```

Evidence is under `.gradle/runora-step5-verifier-01/`.

- Debug APK and instrumentation APK built. All 15 JVM tests and all 52 Android tests per API passed with zero failures, errors or skips. `inventory.ps1` confirmed every baseline test by name. Lint reported zero errors and the two existing warnings `AppBundleLocaleChanges` and `ObsoleteSdkInt`. See `verified-inventory.log`, `jvm-results/`, `api26-results/`, `api36-results/`, `lint-results-debug.xml` and both `api*-final-connected.log` files.
- `& .gradle/runora-step5-verifier-01/manual.ps1 -Api 26` and the same command with `-Api 36` each completed with exit 0. Both AOSP x86_64 devices reported no active default network and ran at 720 × 1600 pixels, 320 dpi. I inspected 14 walkthrough screenshots per API and the captured validation, conflict and error states. The API 26 walkthrough required a keyboard-handling correction in the verification helper. I resumed the interrupted API 36 walkthrough with its own APK and test data.
- `& .gradle/runora-step5-verifier-01/probe-resume.ps1` exited 0 and reproduced finding 1 on API 36. See `api36-missing-parent.log` and the three `api36-probe-*.png` screenshots with matching UI hierarchies. `restore-and-stop36.ps1` exited 0. Both devices’ settings were restored and shutdown logs showed empty ADB inventories. `snapshot.ps1` and `git diff --check` passed.

**Plan compliance:** One missing behavior under DESIGN §6.6 affects return navigation after a record disappears. The remaining scoped flows use the real Room repository. The public repository contract, schema, prior test inventory and earlier step functionality were preserved. Week, month and widget implementation stayed outside the candidate.

**Acceptance evidence:**

- **PASS** — AC-06–AC-09, AC-19, AC-20 and scoped AC-25. Evidence covers concurrent workout creation and conflict recovery, header-first creation, immutable dates, exact exercise weights and integer limits, continuous transactional ordering, independent completion and header drafts, all three draft decisions, duplicate meal types and clearing optional fields. `WorkoutUiTest.deleteIncludesExercises` verified that other categories survive. `DeleteUiTest.cancelAndConfirmEachEntity` exercised all five entity types. Recreation, duplicate-write prevention, rollback and dirty Back checks passed.
- **PASS** — scoped read/write failure recovery and first-error focus. Both device hierarchies recorded focus on the required meal type. The APK walkthroughs verified offline launch, persistence across force-stop/relaunch, light and dark themes, 200% font and rotation.
- **FAIL** — DESIGN §6.6 return to the selected day from an unavailable exercise.
- **NOT_RUN** — live TalkBack and physical-phone checks as directed. Full-MVP overview, widget and acceptance protocols are deferred to their designated steps.

**Findings:**

1. **Medium · implementation.** `app/src/main/java/com/runora/app/ui/navigation/RunoraNavHost.kt:256` pops exactly one back-stack entry on editor exit. Open a workout, start an exercise draft, then delete its parent workout in another instance. Return to the draft, tap `Späť` and confirm `Zahodiť`. The app opens the deleted workout’s editor and displays `Táto položka už nie je dostupná.` a second time. A second Back action is required to reach the day. DESIGN.md:299 specifies return to the day for an unavailable record. `TrainingMealEditorUiTest.kt:202` currently asserts this incorrect intermediate screen, which explains why both device suites passed. The API 36 production-APK walkthrough independently demonstrated the full sequence. The repair should retain dirty-draft confirmation and return directly to the selected day once the user confirms.

**Recommendation:** send back to implementer
