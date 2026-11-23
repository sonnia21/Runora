## Verification Report

**Verdict:** PASS

**Root cause of FAIL:** n/a

**Scope and snapshot:** `DESIGN.md` §12, krok 2, revízia návrhu `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`. BASE `2ab9a36304e1ad17ed7473fee51100beedc6bf15`, kandidát `step2-device-v1`. Pred overením aj po ňom súhlasili SHA-256 všetkých 77 súborov. Obsah všetkých 41 nových súborov, diff troch sledovaných súborov a stav pracovného stromu súhlasili s odovzdaným kandidátom. HEAD zostal na BASE, index bol čistý a `git diff --check` skončil s kódom 0.

**Own test run:**

| Nezávislá kontrola | Výsledok |
|---|---|
| `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --offline --rerun-tasks --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process'` | Exit 0 za 3 min 40 s. Vykonaných všetkých 80 úloh. Vznikli obe APK. Prešli 4 zo 4 JVM testov. Lint zaznamenal 0 chýb a 6 upozornení. |
| `.\gradlew.bat :app:dependencyInsight --configuration debugAndroidTestRuntimeClasspath --dependency kotlinx-serialization-core-jvm --single-path --offline` | Exit 0. Testovací runtime zvolil 1.8.1. Dve kontroly `javap` skončili s kódom 0 a potvrdili rozdiel v `typeParametersSerializers()` medzi abstraktnou metódou v 1.7.3 a predvolenou implementáciou v 1.8.1. |
| API 26, `.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process'` | Exit 0 za 33 s. JUnit zaznamenal 23 testov, 0 zlyhaní, 0 chýb a 0 preskočení za 6,538 s. |
| API 36, rovnaký príkaz, samostatne po vypnutí API 26 | Exit 0 za 36 s. JUnit zaznamenal rovnakých 23 testov, 0 zlyhaní, 0 chýb a 0 preskočení za 9,342 s. |

Na oboch AVD som pred inštaláciou overil neprítomnosť balíkov Runory, zapnutý režim lietadlo a `Active default network: none`. Nasledujúce príkazy skončili na oboch API s kódom 0.

```powershell
adb -s emulator-5554 install -t app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5554 shell am start -W -S -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n com.runora.app/.MainActivity
adb -s emulator-5554 shell dumpsys activity activities
adb -s emulator-5554 shell pidof com.runora.app
adb -s emulator-5554 shell screencap -p /data/local/tmp/runora-verifier-startup.png
```

| Prostredie a pozorovanie | API 26 | API 36 |
|---|---|---|
| AOSP x86_64 | Android 8.0.0, obraz rev. 1, `OSR1.180418.004/4931640` | Android 16, obraz rev. 2, ext. 17, `BE2A.250530.026.D1/13818094` |
| Systémový launcher | `com.android.launcher3/.Launcher` | `com.android.launcher3/.uioverrides.QuickstepLauncher` |
| Displej a CPU | 720 × 1600 px, 320 dpi, 360 × 800 dp, 4 vCPU | 720 × 1600 px, 320 dpi, 360 × 800 dp, 4 vCPU |
| RAM | 3 072 MiB, hosť `MemTotal` 3 075 828 kB | 3 072 MiB, hosť `MemTotal` 3 047 936 kB |
| Štart | `Status: ok`, zobrazená a obnovená `MainActivity`, 681 ms, PID 2823 | `Status: ok`, studený štart, zobrazená a obnovená `MainActivity`, 5 980 ms, PID 1900 |

Vizuálne som skontroloval oba screenshoty. Ukazujú prázdnu Activity predpísanú pre tento krok. Oba diagnostické záznamy štartu potvrdili zobrazenie Activity a oba crash buffery boli prázdne. Použitý bol Temurin 17.0.21.1+2, Gradle 8.13, Android SDK Platform 36, Build Tools 35.0.0 a Emulator 37.3.10.0 build 16970787 so SwiftShader. `emulator.exe -accel-check` skončil s kódom 0 a potvrdil WHPX 10.0.26200. Oba AVD som po teste vypol a overil ich odpojenie.

Nezávislé dôkazy sú v `.gradle/runora-step2-device-verifier-01/`.

- `api26-junit.xml`, `api36-junit.xml`, `api26-connected.log`, `api36-connected.log`
- `api26-startup.png`, `api36-startup.png`, `api26-startup.txt`, `api36-startup.txt`, `api26-startup-logcat.txt`, `api36-startup-logcat.txt`
- `api26-environment.txt`, `api36-environment.txt`, `api26-connectivity.txt`, `api36-connectivity.txt`, `api26-activity.txt`, `api36-activity.txt`, `api26-commands.log`, `api36-commands.log`
- `build-authorized.log`, `lint-results-debug.xml`, `TEST-com.runora.app.domain.AppClockTest.xml`, `TEST-com.runora.app.domain.DateRulesTest.xml`, `TEST-com.runora.app.domain.InputValidatorTest.xml`, `TEST-com.runora.app.domain.WeightParserTest.xml`
- `toolchain.txt`, `serialization.log`, `serialization-abi.txt`, `api26-apks.txt`, `api36-apks.txt`, `api26-shutdown.log`, `api36-shutdown.log`, `final-snapshot.txt`

Prvý build v sandboxe skončil s kódom 1 pri spojení s lokálnym démonovým procesom Gradle. Autorizované zopakovanie rovnakého offline príkazu uspelo. Pri príprave API 26 zlyhalo prvé odovzdanie argumentov pomocnej funkcii PowerShellu a `adb logcat -c` skončil s kódom 1. Po oprave príkazu som zopakoval čistú inštaláciu a ohraničil záznam štartu vlastnou značkou v logcate.

**Plan compliance:** full. Skontroloval som modely, normalizáciu a validáciu vstupov, hodiny, päť tabuliek exportovanej Room schémy v1, DAO, mapovanie, úplné rozhranie repository, transakcie a testy. Debug-only BOM je zdokumentovaná kompatibilitná úprava podľa §3.1. Test skutočne otvára databázu vytvorenú z exportovanej schémy a prešiel na oboch API. Zachovaný je vstupný bod a smoke test kroku 1. Kandidát neobsahuje implementáciu kroku 3.

**Acceptance evidence:** PASS pre zostavenie kandidáta a offline inštaláciu/štart z AC-01 a AC-02. PASS pre databázové časti AC-04 až AC-10 vrátane súbežného vytvorenia jediného tréningu, kaskády, prečíslovania cvikov a súhrnov F-01. PASS pre pravidlá dátumov a vstupov AC-12 a AC-19 a pre repository časti AC-15, AC-17, AC-18 a AC-20 až AC-22. Obe zariadenia potvrdili aj poradie validačných chýb, obnovu snapshotov, odlíšenie chyby čítania od prázdnych dát a rollback pri zlyhaní alebo zrušení transakcie.

Pre krok 2 nezostala žiadna povinná kontrola `NOT_RUN`. Samostatný čistý checkout finálneho odovzdania, vytvorenie položky cez UI podľa úplného M-01, neskoršie UI a widgetové postupy a finálne protokoly M-02 až M-08 vrátane fyzického telefónu zostávajú `NOT_RUN` mimo tohto kroku.

**Findings:** Žiadna nevyriešená chyba kroku 2. Lint eviduje jedno upozornenie na ikonu aplikácie a päť upozornení na verzie nástrojov alebo závislostí.

**Recommendation:** hand off to human
