## Verification Report

**Verdict:** FAIL

**Root cause of FAIL:** implementation

**Scope and snapshot:** `DESIGN.md` §12, krok 4, aktivity a úlohy US-01 až US-06. Git blob návrhu `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, BASE `b4524bce99af4656a61e7948a5996453a62607d9`, kandidát `step4-v1`, overovacie kolo 1. Pri začatí aj ukončení sa všetkých 122 odtlačkov a inventár zhodovali s manifestom. Uložený diff zodpovedal živému diffu a všetkých 11 nových súborov zodpovedalo odovzdanému obsahu. HEAD zostal na BASE a index bol prázdny.

**Own test run:** Dôkazy sú v `.gradle/runora-step4-verifier-01/`. Príkazy som spúšťal z koreňa projektu s JDK 17 a lokálnym Android SDK.

| Vlastná kontrola | Exit | Výsledok a dôkaz |
|---|---:|---|
| `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' :app:assembleDebug :app:testDebugUnitTest --rerun :app:lintDebug --rerun :app:assembleDebugAndroidTest` | 0 | Debug APK a test APK, 11/11 JVM. Prvý sandboxový pokus skončil exit 1 pri spojení s lokálnym démonovým procesom. Opakovaný beh uspel. `build.log`, `build-local.log`, `jvm-results/`. |
| `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' --no-build-cache -I .gradle/runora-step4-verifier-01/fresh.init.gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest` | 0 | Zostavenie do prázdneho výstupného priečinka vykonalo všetkých 80 úloh. JVM 11/11, lint 0 chýb a 2 upozornenia. `build-fresh.log`, `fresh/app/test-results/testDebugUnitTest/`, `fresh/app/reports/lint-results-debug.xml`. |
| `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'` | 0 na oboch | API 26 **40/40**, API 36 **40/40**, bez zlyhaní a preskočení. Porovnanie podľa názvov potvrdilo všetkých pôvodných 8 JVM a 32 Android testov na každom API. `api26-connected.log`, `api36-connected.log`, `api26-results/`, `api36-results/`, `baseline-test-inventory.log`. |
| `& .gradle/runora-step4-verifier-01/manual-flows.ps1 -Api 26` a `& .gradle/runora-step4-verifier-01/manual-flows.ps1 -Api 36` | 0 na oboch | Offline štart, vytvorenie, úprava, presun a vymazanie oboch typov položiek, zmena stavu úlohy, zahodenie konceptu a rotácia pri 200 % písme. Skontroloval som vlastné snímky svetlého editora, tmavého dňa, otočeného editora a potvrdení. Každé API má 8 manuálnych dvojíc PNG/XML a vlastný log. |
| `& .gradle/runora-step4-verifier-01/run-coordinator-probe.ps1` a `& .gradle/runora-step4-verifier-01/run-editor-probe.ps1` | **1 pri oboch** | Dve porušenia kontraktu v každej sonde. Používajú skompilovaný koordinátor a produkčný `PlanEditorViewModel`, injektovaný repository s počítadlom potvrdených zápisov a skutočný `kotlinx.coroutines.withTimeout`. `coordinator-probe.log`, `editor-timeout-probe.log`. |
| `git diff --check` a `git diff --cached --exit-code` | 0 | Diff bez chýb a prázdny index. |

Obe AOSP zariadenia mali 720 × 1600 px pri 320 dpi, štyri vCPU a približne 3 GiB RAM. API 26 použilo obraz `OSR1.180418.004/4931640` s Launcher3, API 36 obraz `BE2A.250530.026.D1/13818094` s QuickstepLauncher. Skripty obnovili nastavenia písma, otočenia a témy. Po vypnutí oboch emulátorov bol zoznam ADB zariadení prázdny.

**Plan compliance:** Rozsah produkčných zmien zodpovedá kroku 4. Schéma Room, verejné podpisy `PlannerRepository` a testy predchádzajúcich krokov ostali zachované. Editory používajú skutočné údaje a oddelené operácie pre obsah a stav úlohy. Injektovateľná obnova je primeraným rozhraním pre krok 4. Nedostatky sú v spracovaní lokálneho timeoutu po commite a v predpísanom teste AC-03. Funkcie krokov 5 až 7 nepribudli.

**Acceptance evidence:**

- **PASS** — zostavenie kandidáta a offline štart na oboch API. AC-04/05 v rozsahu aktivít a úloh vrátane poradia, identity po presune, samostatného checkboxu a blokovania zápisu iba pre dotknuté ID.
- **PASS** — AC-20/21 v rozsahu kroku 4. Zrušenie vymazania zachovalo údaje. Chyba databázového zápisu zachovala koncept. Uloženie textu zachovalo novšie splnenie a vymazaný záznam sa neobnovil.
- **PASS** — AC-25 pri rekreácii, čakajúcom zápise a odchode cez Späť. Skontrolované časti AC-23/24 a M-06 zahŕňajú témy, viditeľný stav úlohy, rotáciu a dostupnosť hlavných akcií pri 200 % písme.
- **AC-03** — budúci deň, vytvorenie úlohy a presuny fungovali v CRUD testoch. **FAIL** pre úplnosť konkrétneho dôkazu vyžadovaného v §10.1, nález 2.
- **AC-26/M-07** — **PASS** pre chybu čítania, zachovanie konceptu pri chybe zápisu, bežnú výnimku pri obnove a výsledok `RETRY_REQUIRED`. **FAIL** pre lokálny timeout obnovy alebo plánovania opakovania po potvrdení zápisu, nález 1. Zrušenie samotného zápisu pred potvrdením v sonde správne spôsobilo nula potvrdení a nula obnôv.
- **NOT_RUN** — živý TalkBack na oboch obrazoch. Úplné prehľady, launcherový widget, finálna kontrola na fyzickom telefóne a prevzatie celého MVP patria do neskorších krokov.

**Findings:**

1. **P1 · implementation · Po potvrdenom vytvorení úlohy môže zostať aktívne Uložiť a druhé stlačenie zopakuje vytvorenie.** `app/src/main/java/com/runora/app/coordination/TaskMutationCoordinator.kt:57` propaguje lokálny `TimeoutCancellationException` z `refreshAll()` aj pri aktívnom volajúcom. Koordinátor nevráti už potvrdený `Success` a nevyžiada retry. Rovnaká strata výsledku nastane pri timeoute v `scheduleRetry()` na riadku 45. `app/src/main/java/com/runora/app/ui/editor/PlanEditorViewModel.kt:267` následne odblokuje formulár. Sonda cez skutočný editor po prvom stlačení zmerala `commits=1, finished=false, isSaving=false, writeError=false`. Po druhom stlačení bolo `commits=2`. Bežná výnimka pri obnove v kontrolnom scenári skončila jedným potvrdením, jedným retry a zatvorením editora. Výsledok porušuje `DESIGN.md:570`. Oprava má rozlíšiť lokálny timeout následnej obnovy od skutočného zrušenia operácie volajúcim.
2. **P3 · implementation, pokrytie testom · Predpísaný test AC-03 vynecháva vytvorenie a kontrolu izolácie dňa.** `app/src/androidTest/java/com/runora/app/DayNavigationUiTest.kt:52` otvorí prázdny 20. november a pokračuje navigáciou. `DESIGN.md:654` tomuto testu priraďuje aj vytvorenie položky na 20. novembra 2026 a overenie, že sa zobrazí iba tam. Metóda by zostala zelená aj pri chybe vytvorenia na vybraný deň. Súvisiace CRUD testy poskytujú čiastkové pokrytie.
3. **Environment · Živá čítačka obrazovky nebola dostupná.** Na API 26 sa nenašiel balík TalkBack. API 36 poskytovalo službu Accessibility Menu. Hlasové hlásenie názvov, stavov a chýb ostáva `NOT_RUN`.

**Recommendation:** send back to implementer
