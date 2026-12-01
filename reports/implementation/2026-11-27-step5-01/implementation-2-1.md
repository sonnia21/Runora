## Implementation Report

**Status:** complete

**Scope and base:** `DESIGN.md` §12, krok 5, US-07–US-11. Oprava nálezu z prvého overenia kandidáta `step5-v1` podľa §6.6. Revízia návrhu `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, BASE `a6c7e62ba28c5a9ad30640afa7de4c91bf0cc68e`.

**Steps done:** Návrat z nedostupného cviku teraz zobrazí priamo zvolený deň. Pri upravenom koncepte možnosť „Pokračovať v úprave“ zachová koncept a až „Zahodiť“ ukončí editor. Návrat z dostupného cviku stále vedie do tréningu. Regresné testy pokrývajú vymazaný tréning, samostatne vymazaný cvik, odchod s úpravami aj bez nich a zachovanie zvoleného dňa po obnovení obrazovky. Predpoklady krokov 1–4 som overil v zdrojovom kóde aj existujúcimi testami.

**Files changed:**

- `app/src/main/java/com/runora/app/ui/editor/PlanEditorViewModel.kt`
- `app/src/main/java/com/runora/app/ui/navigation/RunoraNavHost.kt`
- `app/src/androidTest/java/com/runora/app/TrainingMealEditorUiTest.kt`

Porovnanie všetkých 129 hashov vstupného kandidáta potvrdilo presne tieto tri zmeny. `git diff --check` skončil s kódom 0, HEAD zostal na BASE a Git index je čistý. Zápisy sú ukončené.

**Deviations from the plan:** Žiadne.

**Tests and build:** Nasledujúci príkaz som spustil samostatne na API 26 a API 36. Obe spustenia skončili s kódom 0.

```powershell
.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' -I .gradle/runora-step5-repair-01/build.init.gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'
```

- Debug APK aj testovacie APK sa zostavili. Prešlo 15 JVM testov a 54 Android testov na každom API, bez zlyhaní, chýb a preskočení. `inventory.ps1` potvrdil všetkých 40 pôvodných a všetkých 12 testov pridaných v `step5-v1`. Lint mal nula chýb a dve existujúce upozornenia `AppBundleLocaleChanges` a `ObsoleteSdkInt`.
- Testoval som na AOSP x86_64 API 26 s Launcher3 a API 36 s Quickstep. Oba emulátory mali rozlíšenie 720 × 1600 pri 320 dpi a žiadne aktívne predvolené sieťové pripojenie. Pôvodné nastavenia písma, rotácie a témy boli po kontrolách obnovené. Obe vypnutia skončili s kódom 0 a prázdnym zoznamom ADB zariadení.
- Aktuálne dôkazy sú v `.gradle/runora-step5-repair-01/`, najmä `api26-final-connected.log`, `api36-final-connected.log`, `verified-inventory.log`, `lint-results-debug.xml`, `api26-results/`, `api36-results/` a `jvm-results/`.

**Acceptance evidence:**

- **PASS — §6.6 a AC-25 v rozsahu opravy.** Na oboch API prešiel cielený prechod v hlavnom debug APK. Bežné „Späť“ vrátilo dostupný cvik do tréningu. Po vymazaní tréningu v druhej inštancii sa prvá vrátila k nedostupnému cviku. „Pokračovať v úprave“ zachovalo koncept a ďalšie „Zahodiť“ otvorilo priamo zvolenú stredu 2. decembra 2026. Aplikačné úlohy boli 355/356 na API 26 a 416/417 na API 36. Dôkazy sú v `api26-missing-parent.log`, `api36-missing-parent.log` a dvojiciach `api*-probe-direct-selected-day.png` a `.xml`.
- **PASS — AC-06–AC-09, AC-19, AC-20 a chybové stavy v rozsahu kroku.** Aktuálne device testy pokrývajú tréningy, cviky, jedlá, potvrdenia, limity, rollback a opakovanie po chybe. `walk.ps1 -Api 26` skončil s kódom 0. Nový prechod v APK overil tréningy, cviky a jedlá, zachovanie údajov po vynútenom ukončení a opätovnom spustení, svetlú a tmavú tému, písmo 200 % a zachovanie konceptu pri rotácii. Skontroloval som 14 nových snímok v `api26-contactsheet.png`. Na API 36 som po oprave vykonal celú automatizovanú sadu a cielený prechod v APK.
- **NOT_RUN — TalkBack a fyzický telefón.** Prevzatie celého MVP zostáva mimo rozsahu tohto kroku.

**Environment blockers:** Žiadne pre kontroly opravy. Fyzický telefón nebol pripojený.

**Open questions:** Žiadne.
