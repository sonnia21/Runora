## Implementation Report

**Status:** partial

**Scope and base:** `DESIGN.md` at `2ab9a36304e1ad17ed7473fee51100beedc6bf15`, §12 step 2. HEAD remains at BASE.

**Steps done:** Confirmed the step 1 wrapper, Android configuration, application, container, and smoke test in source. Implemented all §8.1 models and repository operations, shared validation, local date rules, and the dynamic system clock. Added the five Room v1 tables and generated schema, transactional snapshots and aggregates, separate detail and completion writes, workout uniqueness, exercise ordering, and cascade handling. Wired the repository and clock into `AppContainer`. Added JVM and Room tests, including deterministic F-01/F-02 fixtures and injected transaction rollback. Device execution remains outstanding.

**Files changed:** 41 application files. Updated `di/AppContainer.kt`. Added three `model/` files, four `domain/` files, `data/local/RunoraDatabase.kt`, five entity files, six DAO and projection files, `data/local/mappers/PlannerMappers.kt`, both `data/repository/` files, and `app/schemas/com.runora.app.data.local.RunoraDatabase/1.json`. Added four JVM test files and 13 Android test and fixture files. No staging or commits.

**Deviations from the plan:** None.

**Tests and build:**

- Windows PowerShell with process-scoped `JAVA_HOME`, `ANDROID_HOME`, `GRADLE_USER_HOME`, and `ANDROID_USER_HOME` under `.gradle/runora-step1-tooling`. `java -version` and `javac -version` exited 0 with Temurin 17.0.21.1. SDK platform 36 and build-tools 35.0.0 were present.
- `.\gradlew.bat :app:assembleDebug` initially exited 1 when the sandbox prevented a daemon connection. The authorized retry exited 0 and exported the Room v1 schema.
- `.\gradlew.bat :app:testDebugUnitTest :app:lintDebug` exited 0. JUnit XML records four tests, zero failures, zero errors, and zero skips.
- `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest` exited 0 with all test sources present. Lint reported zero errors and 23 warnings for pinned dependency versions or the launcher icon. The debug APK declares minSdk 26 and targetSdk 36. The test APK contains the Room v1 schema and compiles 22 new instrumentation methods.
- `adb devices -l` initially failed to start the daemon inside the sandbox. The authorized retry exited 0 with an empty device list. `.\gradlew.bat :app:connectedDebugAndroidTest` exited 1 with `No connected devices!`. No instrumentation executed.
- `git diff --check` passed. Inspection of the exported schema confirmed the date indices, unique workout date index, and exercise foreign key with `ON DELETE CASCADE`.

**Acceptance evidence:** PASS for the current candidate debug build, the scoped AC-12 date-rule unit test, the AC-19 input and weight unit tests, and the AC-22 clock unit test. NOT_RUN for Android startup, Room CRUD and ordering, concurrent workout creation, cascade and rollback, snapshot invalidation and summaries, file persistence, stale task actions, and stored-date preservation on Android. These tests compiled into the instrumentation APK.

**Environment blockers:** No Android device or emulator was connected. Required API 26 and API 36 checks remain NOT_RUN.

**Open questions:** None.
