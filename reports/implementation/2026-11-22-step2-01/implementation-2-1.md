## Implementation Report

**Status:** partial

**Scope and base:** `DESIGN.md` §12 step 2, DESIGN blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, BASE `2ab9a36304e1ad17ed7473fee51100beedc6bf15`. Repair phase 2, attempt 1.

**Steps done:** The exercise test now deletes the first exercise after reordering and checks the surviving IDs and contiguous positions immediately and after reopening Room. Without renumbering, the immediate assertion would receive `[1, 2]` instead of `[0, 1]`. F‑01 and F‑02 now use 13 centralized UUID constants. The test fixture inserts rows in one Room transaction with ascending timestamps from the test clock. Separate CRUD tests still exercise repository creates, and production UUID generation remains in use. Checked the step 1 wrapper, manifest, launcher Activity, and smoke test against BASE. Both verifier implementation findings are addressed.

**Files changed:** Eight candidate files under `app/src/androidTest/java/com/runora/app/` were modified: `ExerciseRepositoryTest.kt`, `TestFixtures.kt`, `PersistenceTest.kt`, `RepositoryContractTest.kt`, `SummaryRepositoryTest.kt`, `TransactionTest.kt`, `WidgetActionTest.kt`, and `WorkoutRepositoryTest.kt`.

**Deviations from the plan:** none

**Tests and build:**

- `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --rerun-tasks --offline` initially exited 1 because the sandbox prevented connection to the local Gradle daemon. The authorized retry exited 0 with all 80 tasks executed. Both debug APKs built. All four JVM tests passed, with zero failures, errors, or skips. Lint reported zero errors and 23 warnings concerning dependency versions and the launcher icon. The build used Temurin JDK 17.0.21.1+2 and Android SDK platform 36.
- `adb.exe devices -l` exited 0 with an empty device list.
- `.\gradlew.bat :app:connectedDebugAndroidTest --offline` exited 1 with `No connected devices!`. Zero instrumented tests ran.
- `git diff --check 2ab9a36304e1ad17ed7473fee51100beedc6bf15` exited 0. A separate check found no trailing whitespace in the Android test sources. A PowerShell check parsed 13 distinct canonical fixture UUIDs and two distinct missing-record sentinel UUIDs.

**Acceptance evidence:** **PASS** for the debug build, instrumentation APK compilation, scoped AC‑12 date calculations, scoped AC‑19 parsing and validation, JVM portion of AC‑22, and static UUID checks under §11.5. **NOT_RUN** for the corrected exercise deletion test, F‑01/F‑02 on Room, device coverage of AC‑04 through AC‑10, AC‑15, AC‑17, AC‑18, AC‑20, AC‑21, the stored-row portion of AC‑22, and startup checks on API 26 and API 36.

**Environment blockers:** ADB detected no devices, and the local SDK contains neither an emulator nor system images.

**Open questions:** none
