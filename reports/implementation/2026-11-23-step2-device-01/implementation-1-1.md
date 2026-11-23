## Implementation Report

**Status:** complete

**Scope and base:** `DESIGN.md` §12, step 2. Design blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`. BASE `2ab9a36304e1ad17ed7473fee51100beedc6bf15`. Started from `step2-v2`.

**Steps done:** Confirmed the step 1 wrapper, launcher Activity, application container and startup smoke test. Installed official Android SDK emulator tooling and prepared both reference AVDs. The first API 26 run exposed a Room schema-test compatibility defect. Repaired it, rebuilt both APKs, and repeated offline startup and all 23 Android tests separately on API 26 and API 36. Both AVDs were shut down afterward. HEAD remained at BASE and the index remained clean.

**Files changed:** `app/build.gradle.kts` applies the Kotlinx Serialization BOM to the debug variant. `gradle/libs.versions.toml` declares BOM 1.8.1. New `README.md` records the technical reason for the adjustment. The other 82 paths in the supplied candidate manifest still match, including the Room schema, repository code, and all test assertions.

**Deviations from the plan:** The initial API 26 run completed 23 tests with one failure. `PersistenceTest.fileDatabaseSurvivesReopen` threw `AbstractMethodError` while Room loaded the exported schema. Room 2.8.2 uses serialization JSON 1.8.1, while Gradle resolved serialization core 1.7.3 from the tested debug APK. `dependencyInsight` confirmed that inheritance and `javap` confirmed that the method expected by Room is abstract in 1.7.3 and has a default implementation in 1.8.1. The debug-only BOM aligns the two versions and preserves the existing schema validation.

**Tests and build:**

- `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --rerun-tasks --offline` exited **0** on the original candidate with 80 tasks executed. The initial API 26 `.\gradlew.bat :app:connectedDebugAndroidTest --offline` exited **1**, with 22 passed and the schema test failed. The original output and XML are in `.gradle/runora-step2-device/baseline-api26/`.
- The first repaired build exited **1** when Windows locked the generated `classes.jar`. `.\gradlew.bat --stop` exited **0**. The first retry command exited **1** because PowerShell split the unquoted Kotlin property. Quoting the property resolved that invocation error.
- `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process'` exited **0** on the repaired candidate. Both APKs built, all four JVM tests passed, and final lint XML recorded zero errors and six warnings. The build took 1m56s, with 30 tasks executed and 50 up to date.
- `.\gradlew.bat :app:dependencyInsight --configuration debugAndroidTestRuntimeClasspath --dependency 'kotlinx-serialization-core-jvm' --single-path --offline` exited **0** and confirmed core 1.8.1 in the instrumentation classpath.
- `.\gradlew.bat :app:connectedDebugAndroidTest --offline` exited **0** on each API. Each JUnit XML records **23 passed, zero failures, zero errors, zero skipped**. The totals include the 22 step 2 tests and `StartupSmokeTest.launchesRunoraWithApplicationContainer`.
- On each API, `adb -s emulator-5554 install -r -t app/build/outputs/apk/debug/app-debug.apk` and `adb -s emulator-5554 shell am start -W -S -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n com.runora.app/.MainActivity` both exited **0**. Android reported airplane mode enabled and no active default network. `dumpsys activity activities`, `pidof com.runora.app`, and logcat confirmed the resumed, displayed MainActivity and live process.
- `git diff --check 2ab9a36304e1ad17ed7473fee51100beedc6bf15` and `git diff --cached --exit-code` both exited **0**.

| Runtime evidence | API 26 | API 36 |
| --- | --- | --- |
| Official AOSP image | `system-images;android-26;default;x86_64`, revision 1 | `system-images;android-36;default;x86_64`, revision 2, extension 17 |
| Guest build | Android 8.0.0, `OSR1.180418.004/4931640` | Android 16, `BE2A.250530.026.D1/13818094` |
| System launcher | `com.android.launcher3/.Launcher` | `com.android.launcher3/.uioverrides.QuickstepLauncher` |
| Display and CPU | 720×1600 px at 320 dpi, 360×800 dp, 4 vCPU | 720×1600 px at 320 dpi, 360×800 dp, 4 vCPU |
| RAM | 3,072 MiB configured, guest `MemTotal` 3,075,828 kB | 3,072 MiB configured, guest `MemTotal` 3,047,936 kB |
| Offline startup | `Status: ok`, displayed in 501 ms, PID 3750 | `Status: ok`, cold launch displayed in 4,903 ms, PID 2149 |
| Connected suite | 23/23, Gradle 32s, XML 5.841s | 23/23, Gradle 39s, XML 10.105s |

Both emulators used Android Emulator 37.3.10.0 build 16970787, WHPX 10.0.26200 CPU acceleration and SwiftShader graphics. `emulator.exe -accel-check` exited **0**. The emulator and both images matched the official catalog SHA-1 values. No host feature or BIOS change was required.

Reusable tooling is under `.gradle/runora-step1-tooling/` with JDK `jdk-17.0.21.1+2`, `android-sdk`, `gradle-user-home`, and `android-user`. The SDK has Platform 36, Build Tools 35.0.0 and Platform Tools 37.0.3. Emulator binaries are under `android-sdk/emulator/` and images under `android-sdk/system-images/`. `ANDROID_AVD_HOME` is `.gradle/runora-step2-device/avd/`. From the repository root, the local PowerShell helpers in `.gradle/runora-step2-device/` are `start-avd.ps1`, `check-avd.ps1`, and `stop-avd.ps1`, each accepting `-Api 26` or `-Api 36`. The launch arguments are `-avd Runora_API_<api> -port 5554 -accel on -gpu swiftshader -no-window -no-audio -no-boot-anim -no-snapshot -verbose`.

Final evidence relative to `.gradle/runora-step2-device/`:

- API 26 JUnit XML at `api26-android-results/TEST-Runora_API_26(AVD) - 8.0.0-_app-.xml`. Startup in `api26-check.log`, `api26-startup-logcat.txt`, and `api26-startup.png`.
- API 36 JUnit XML at `api36-android-results/TEST-Runora_API_36(AVD) - 16-_app-.xml`. Startup in `api36-check.log`, `api36-startup-logcat.txt`, and `api36-startup.png`.
- Gradle and dependency evidence in `build.log`, `serialization-after.log`, `api26-connected.log`, and `api36-connected.log`. The API 26 crash buffer contains permission errors from earlier `svc wifi disable` setup commands. The app launched after those commands, with airplane mode enabled and no active default network.

**Acceptance evidence:** **PASS** for the scoped build and installation, offline startup on both APIs, AC-12 and AC-19 unit coverage, and the Room/repository portions of AC-04–AC-10, AC-15, AC-17, AC-18 and AC-20–AC-22. Repository failure precedence and reactive snapshot refresh also passed on both APIs. **NOT_RUN** for complete M-01 plan creation, final UI and widget protocols, and physical-device checks outside step 2.

**Environment blockers:** none for step 2.

**Open questions:** none.
