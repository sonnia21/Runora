## Implementation Report

**Status:** complete

**Scope and base:** `DESIGN.md` §12, krok 4, US-01 až US-06 v rozsahu denného plánu, aktivít a úloh. Revízia návrhu `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, BASE `b4524bce99af4656a61e7948a5996453a62607d9`. Fáza 1, pokus 2.

**Steps done:** Overil som wrapper, Room schému a repository aj existujúcu navigáciu, tému a denný plán z krokov 1–3. Doplnil som vytvorenie, úpravu, presun a vymazanie aktivít a úloh, chronologické radenie aktivít a samostatné splnenie a znovuotvorenie úloh. Editory používajú spoločnú validáciu, výslovné uloženie, potvrdenie vymazania a zahodenia konceptu. Koncept prežije rekreáciu Activity aj chybu zápisu. Úspešný zápis vyvolá jednorazový návrat. Denný plán aj editory čítajú skutočné údaje z Room. Novší stav splnenia zostáva zachovaný pri uložení staršieho konceptu a vymazaný záznam sa neobnoví. `TaskMutationCoordinator` poskytuje všetkých päť mutácií úloh a po úspechu volá rozhranie obnovy widgetov s opakovaním pri dočasnej chybe.

**Files changed:** 13 upravených a 11 nových súborov.

- Produkcia pod `app/src/main/java/com/runora/app/` — `MainActivity.kt`, `coordination/TaskMutationCoordinator.kt`, `data/repository/RoomPlannerRepository.kt`, `di/AppContainer.kt`, `domain/DateRules.kt`, `ui/components/FormControls.kt`, `ui/day/{DayScreen,DayViewModel}.kt`, `ui/editor/{PlanEditorScreen,PlanEditorViewModel,RunoraTimePicker}.kt`, `ui/navigation/{Routes,RunoraNavHost}.kt`. Slovenské texty sú v `app/src/main/res/values/strings.xml`.
- Android testy pod `app/src/androidTest/java/com/runora/app/` — `{ActivityUiTest,DayNavigationUiTest,DayScreenUiTest,DeleteUiTest,EditorUiTest,PlanUiFixture,TaskUiTest}.kt`.
- JVM testy pod `app/src/test/java/com/runora/app/` — `coordination/TaskMutationCoordinatorTest.kt`, `ui/day/DayViewModelTest.kt`, `ui/editor/PlanEditorViewModelTest.kt`.

**Deviations from the plan:** Žiadna produktová odchýlka. Pre čas aktivity som použil 24-hodinový výber cez dve číselné polia, ktoré pri novej aktivite začínajú prázdne. Interné sledovanie záznamu podľa ID využíva existujúci mechanizmus invalidácie Room. Schéma, zápisy a podpisy `PlannerRepository` zostali zachované. Produkčný adaptér obnovy zodpovedá kroku 4 bez nainštalovaných widgetov. Dočasná chyba a naplánovanie opakovania sú overené cez injektované rozhranie. V `DayScreenUiTest` som pôvodné očakávanie neklikateľných aktivít a úloh nahradil očakávaním otvorenia editora. Nové testy overujú samostatné ciele riadka a checkboxu.

**Tests and build:** PowerShell, Temurin JDK `17.0.21.1+2`, Gradle Wrapper `8.13`, Android SDK 36, adb `37.0.3`. Dôkazy sú v `.gradle/runora-step4-implementer-02/`.

- `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest` — exit **0**. JVM **11/11** vrátane pôvodných 8, lint 0 chýb a 7 upozornení na konfiguráciu/verzie. Dôkazy `final-build.log`, `jvm-xml/`, `lint-results-debug.xml`.
- `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'` — exit **0** na oboch emulátoroch. API 26 **40/40**, API 36 **40/40**, vždy vrátane pôvodných 32, bez chýb a preskočení. Logy `api26-connected.log` a `api36-connected.log`. XML `api26-android-results/TEST-Runora_API_26(AVD) - 8.0.0-_app-.xml` a `api36-android-results/TEST-Runora_API_36(AVD) - 16-_app-.xml`. Snímky v `api26-android-screens/` a `api36-android-screens/`.
- `& '.gradle/runora-step4-implementer-02/manual-flows.ps1' -Api 26` a rovnaký príkaz s `-Api 36` — oba exit **0**. Nainštalovaný debug APK sa na oboch emulátoroch spustil offline s prázdnym plánom. Postupy pokryli vytvorenie, úpravu, presun a vymazanie oboch typov položiek, zrušenie vymazania aktivity, splnenie a znovuotvorenie úlohy, systémové Späť so zahodením konceptu a rotáciu s konceptom pri 200 % písme. Logy `api26-manual-driver.log`, `api36-manual-driver.log`. Dvojice PNG/XML majú prefix `api26-manual-` a `api36-manual-`. Dokladajú aj svetlý editor, tmavý deň, otočený editor a potvrdenie vymazania pri 200 % písme.
- API 26 — AOSP Android 8.0 `OSR1.180418.004/4931640`, Launcher3. API 36 — AOSP Android 16 `BE2A.250530.026.D1/13818094`, QuickstepLauncher. Oba x86_64, 720 × 1600 px pri 320 dpi, 360 × 800 dp, 4 vCPU a približne 3 GiB RAM. Dôkazy `api26-device.log`, `api36-device.log`, `api26-shutdown.log`, `api36-shutdown.log`. Nastavenia písma, otočenia a témy sa obnovili a oba emulátory sú vypnuté.
- `git diff --check` — exit **0**. Index je prázdny a HEAD zostal na BASE. Debug APK `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 `E87A80644458F5086C482865538CD4DF60F043D09D5FD581FA70161C9E748B3D`. Kontrolné súčty oboch APK sú v `apk-sha256.txt`.
- Diagnostické medzivýsledky sú zachované. Prvý build blokovala lokálna slučka Gradle, ďalší odhalil chýbajúci import. Presun zamknutého generovaného výstupu umožnil obnoviť beh JVM testov. Prvý beh API 26 mal 39/40, pretože nový test hľadal akciu zápisu na deaktivovanom poli. Finálny test priamo overuje zachovaný text a deaktivovaný stav. Prvé spustenie pomocného skriptu UI malo chybnú kontrolu už vypnutej siete. Pri API 36 bolo potrebné ukončiť čakajúci obalový PowerShell a spustiť Gradle priamo. Všetky finálne behy vyššie skončili úspešne.

**Acceptance evidence:**

- **PASS** — AC-01/02 a M-01. Debug APK a offline štart na oboch referenčných API. AC-03 v rozsahu denného plánu a vytvorenia obsahu budúceho dňa.
- **PASS** — AC-04/05. `ActivityRepositoryTest.crudMoveAndSort`, `ActivityUiTest.validatesTimeCreatesSortsEditsAndMovesWithoutCopy`, `TaskRepositoryTest.lifecycleKeepsIdentity`, `TaskUiTest.createCompleteReopenMoveDelete` a test samostatného blokovania checkboxov.
- **PASS** — AC-20/21 v rozsahu aktivít a úloh. `DeleteUiTest.cancelAndConfirmEachEntity`, `EditorUiTest.failedSaveKeepsDraft`, `EditorUiTest.staleDraftKeepsNewCompletionAndDeletedRecordStaysMissing` a regresné Room testy.
- **PASS** — AC-25. `EditorUiTest.recreateKeepsDraftAndNoDoubleSave`, `EditorUiTest.backRequiresDiscard` a skutočná rotácia na oboch API. AC-26 a M-07 v rozsahu kroku 4 pokrývajú chybu čítania, chybu uloženia s opakovaním a `TaskMutationCoordinatorTest.widgetFailureDoesNotUndoCommit`.
- **PASS** — svetlá a tmavá téma, sémantické stavy úloh a ovládateľnosť kontrolovaných postupov pri 200 % písme na oboch API. **NOT_RUN** — živý TalkBack časť AC-24/M-06, keďže na obrazoch chýba TalkBack. Overenie kompletných prehľadov, widgetov, fyzického zariadenia a plné prevzatie MVP patria do neskorších krokov.

**Environment blockers:** Žiadny blokér pre zostavenie, jednotkové testy alebo dvojicu emulátorov. Živá kontrola čítačkou obrazovky zostáva `NOT_RUN`.

**Open questions:** Žiadne.
