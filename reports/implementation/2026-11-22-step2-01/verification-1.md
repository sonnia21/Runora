## Verification Report

**Verdict:** FAIL

**Root cause of FAIL:** implementation

**Scope and snapshot:** `DESIGN.md` §12 step 2, BASE `2ab9a36304e1ad17ed7473fee51100beedc6bf15`, candidate `step2-v1`. All 84 SHA-256 hashes matched before and after verification. All 40 new files matched the supplied inventory byte-for-byte.

**Own test run:**

- `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --rerun-tasks --offline` exited 1 inside the sandbox because Gradle could not connect to its daemon. The authorized retry exited 0. All 80 tasks executed. Both APKs built. JUnit XML recorded four tests, zero failures, errors or skips. Lint recorded zero errors and 23 warnings about dependency versions and the launcher icon.
- `adb.exe devices -l` exited 1 inside the sandbox. The authorized retry exited 0 with an empty device list. `.\gradlew.bat :app:connectedDebugAndroidTest --offline` exited 1 with `No connected devices!`. Zero Android tests executed.
- The SDK’s `platform-tools\sqlite3.exe ':memory:'` exited 0 against the candidate’s exported table and index definitions. Two workout inserts on one date left one workout. Deleting the workout reduced its exercise count to zero. Rolling back restored the exercise. The exercise foreign key reported `CASCADE`.
- `git diff --check 2ab9a36304e1ad17ed7473fee51100beedc6bf15` exited 0.

**Plan compliance:** The model and repository signatures, validation, date rules, clock, DAO queries, entity definitions, exported schema and dependency wiring match the scoped design. I found two discrepancies in required test coverage and fixture construction. The step 1 launcher and smoke test remain intact. The candidate contains no step 3 UI or navigation changes.

**Acceptance evidence:** **PASS** for the candidate debug build, instrumentation compilation, scoped AC-12 date calculations, AC-19 validation and parsing, and the JVM portion of AC-22. **PASS** for the separate host-SQLite schema checks. **FAIL** for the exercise-deletion coverage required by §11.2 and fixture reproducibility required by §11.5. **NOT_RUN** for Android Room and repository checks covering AC-04 through AC-10, AC-15, AC-17, AC-18, AC-20, AC-21 and the stored-row portion of AC-22, together with the API 26/36 startup checks.

**Findings:**

1. **P2 · Implementation · `app/src/androidTest/java/com/runora/app/ExerciseRepositoryTest.kt:46`.** The test rearranges the exercises to `[third, first, second]`, then deletes `second`, already at the end. Remaining positions are `[0, 1]` even if the repository’s renumbering loop is removed. Delete a first or middle exercise and assert the surviving IDs and positions immediately and after reopening. This exercises the gap-closing behavior required by §11.2.
2. **P3 · Implementation · `app/src/androidTest/java/com/runora/app/TestFixtures.kt:45`.** `seedPlannedDay` uses repository create operations that call `UUID.randomUUID()`. Repeated runs produce different IDs for every F-01 row and its F-02 references. DESIGN §11.5 explicitly requires fixture UUID constants centralized in `TestFixtures.kt`. Give fixture records fixed UUIDs while retaining production UUID generation and coverage of repository creates.
3. **Environment · `DESIGN.md:719`.** No Android device was connected, and the configured SDK contains no emulator or system images. The API 26/36 instrumentation results remain outstanding.

**Recommendation:** send back to implementer
