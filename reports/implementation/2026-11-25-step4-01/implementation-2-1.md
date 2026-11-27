## Implementation Report

**Status:** partial

**Scope and base:** Oprava kroku 4 podľa `DESIGN.md` §12, revízia `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`. Rozsah zahŕňa aktivity a úlohy US-01 až US-06. BASE `b4524bce99af4656a61e7948a5996453a62607d9`, vstupný kandidát `step4-v1`.

**Steps done:** Opravené obe implementačné zistenia. Lokálny časový limit obnovy widgetu po commite vyvolá požiadavku na retry. Časový limit plánovania retry zachová potvrdený výsledok zápisu. Editor dokončí uloženie a ďalšie stlačenie nevytvorí kópiu. Zrušenie volajúcim sa propaguje. `DayNavigationUiTest.emptyStartAndFutureDay` teraz vytvorí úlohu cez editor, potvrdí jej uloženie v Room na 20. 11. 2026 a overí jej neprítomnosť 19. aj 21. novembra. Predpoklady krokov 1–3 potvrdili build, kontrola schémy a podpisov repository a pôvodné testy podľa názvov. Všetky zápisy do workspace sú ukončené.

**Files changed:**

- `app/src/main/java/com/runora/app/coordination/TaskMutationCoordinator.kt`
- `app/src/test/java/com/runora/app/coordination/TaskMutationCoordinatorTest.kt`
- `app/src/test/java/com/runora/app/ui/editor/PlanEditorViewModelTest.kt`
- `app/src/androidTest/java/com/runora/app/DayNavigationUiTest.kt`

**Deviations from the plan:** Bez produktovej odchýlky. Po zlyhaní lokálneho spojenia v sandboxe som použil povolený prístup k Gradlu a ADB. Windows potom dvakrát zablokoval starý priečinok výsledkov JVM testov. Init skript presmeroval generované výstupy do čistého ignorovaného priečinka.

**Tests and build:** Dôkazy sú v `.gradle/runora-step4-repair-01/`. Prostredie používalo PowerShell, Temurin JDK 17.0.21.1, Android SDK 36 a Build Tools 35.0.0.

| Príkaz | Exit | Výsledok |
|---|---:|---|
| `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest` | 1 pri troch pokusoch | Sandbox nepovolil spojenie s Gradle démonom. Dva lokálne behy zastavil zámok výsledkov JVM testov. Debug APK vznikol. `build-sandbox.log`, `build-local.log`, `build-retry.log`. |
| `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' --no-build-cache -I .gradle/runora-step4-repair-01/fresh.init.gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest` | 0 | Čistý build vykonal 80 úloh a vytvoril obe APK. JVM **15/15**, lint 0 chýb a 2 existujúce upozornenia `AppBundleLocaleChanges` a `ObsoleteSdkInt`. `build-fresh.log`, `jvm-results/`, `fresh/app/reports/lint-results-debug.xml`. |
| `.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' -I .gradle/runora-step4-repair-01/fresh.init.gradle :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'` | 0 na oboch | **40/40** na API 26 a **40/40** na API 36. Žiadne zlyhania ani preskočenia. `api26-connected.log`, `api36-connected.log`, príslušné `*-results/` a `*-screens/`. |
| `& .gradle/runora-step4-repair-01/check-test-inventory.ps1` | 0 | Výsledky obsahujú všetkých pôvodných 8 JVM a 32 Android testov na každom API. `baseline-test-inventory.log`. |
| `& .gradle/runora-step4-repair-01/run-coordinator-probe.ps1` a `& .gradle/runora-step4-repair-01/run-editor-probe.ps1` | 0 pri oboch | Obe pôvodné sondy proti čerstvo zostaveným triedam. Pri oboch lokálnych timeoutoch jeden commit, jedna obnova, jedna požiadavka na retry a ukončenie editora po prvom stlačení. Pri zrušení zápisu nula commitov a obnov. `coordinator-probe.log`, `editor-timeout-probe.log`. |
| `& .gradle/runora-step4-repair-01/manual-flows.ps1 -Api 26` a `& .gradle/runora-step4-repair-01/manual-flows.ps1 -Api 36` | 0 na oboch | Skutočný offline štart a vytvorenie, úprava, presun a vymazanie oboch druhov položiek. Overené splnenie, znovuotvorenie, zahodenie konceptu a rotácia. Na každom API osem dvojíc PNG/XML. Vizuálne skontrolovaný svetlý editor, tmavý deň, otočený editor a potvrdenia pri 200 %. `api26-manual.log`, `api36-manual.log`. |
| `git diff --check` a `git diff --cached --exit-code` | 0 pri oboch | Prázdny index, HEAD na BASE. Porovnanie s manifestom identifikovalo presne štyri uvedené súbory. `repair-snapshot-check.log`. |

Oba obrazy AOSP x86_64 používali 720 × 1600 px pri 320 dpi, štyri vCPU a približne 3 GiB RAM. API 26 používalo `OSR1.180418.004/4931640` s Launcher3. API 36 používalo `BE2A.250530.026.D1/13818094` s QuickstepLauncherom. Nastavenia písma, rotácie a témy sa obnovili. `adb emu kill` skončil na oboch s exit 0. Pomocný skript skončil s exit 1, pretože jeho kontrola ešte videla transport ADB. Následné `adb devices -l` skončili s exit 0 a prázdnym zoznamom. `api26-shutdown-confirmed.log`, `api36-shutdown-confirmed.log`.

**Acceptance evidence:**

- **PASS** — AC-01/02 a M-01 v rozsahu kroku 4. Zostavenie a offline štart v slovenčine na oboch API.
- **PASS** — AC-03. `DayNavigationUiTest.emptyStartAndFutureDay` prešiel na oboch API. Úloha bola uložená na 20. november, zobrazila sa aj po návrate z navigácie a chýbala na susedných dňoch.
- **PASS** — AC-04/05, AC-20/21 a AC-25 v rozsahu aktivít a úloh. Overené radenie a zachovanie identity, zmena splnenia, blokovanie zápisu podľa ID, potvrdenia, zachovanie konceptu pri chybe a rotácii, jednorazové uloženie a ochrana pred obnovením vymazanej položky.
- **PASS** — AC-26/M-07 pre chybu čítania, zachovanie konceptu pri chybe zápisu aj obidva skutočné lokálne `withTimeout` po úspešnom zápise. Regresné testy produkčného ViewModelu potvrdili jednorazové dokončenie a jeden zápis.
- **PASS** — AC-23/24 a M-06 pre kontrolované vizuálne a sémantické vlastnosti dňa a editorov vrátane písma 200 %. **NOT_RUN** — hlasové overenie TalkBack na oboch API a kontrola na fyzickom telefóne.

**Environment blockers:** Na referenčných obrazoch nebol dostupný TalkBack. API 36 malo Accessibility Menu. Fyzický telefón nebol pripojený.

**Open questions:** none
