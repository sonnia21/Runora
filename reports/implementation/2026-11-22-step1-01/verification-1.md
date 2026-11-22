## Verification Report

**Verdict:** FAIL

**Root cause of FAIL:** environment

**Scope and snapshot:** `DESIGN.md` §12, krok 1, BASE `9bbabb929d9c68e6e3b0b39be160419379d92420`, kandidát `step1-v1`. Porovnal som všetkých 36 súborov s SHA-256 manifestom a obsah všetkých 21 nových súborov s inventárom. Rozsah a kontrolné súčty zostali počas overenia zhodné. Git index zodpovedá BASE.

**Own test run:** Príkazy som spustil v čistej kópii kandidáta `.gradle/verify-s1-r1`, s existujúcou cache závislostí a bez predošlých výstupov projektu. Prostredie používalo Temurin 17.0.21.1+2, Android SDK 36 r2, Build Tools 35.0.0 a platform-tools 37.0.3. Sandbox pri prvom pokuse zablokoval spojenie s lokálnymi daemónmi Gradle a ADB. Po povolenom opakovaní na hostiteľovi som získal tieto výsledky.

| Príkaz | Exit | Výsledok |
|---|---:|---|
| `.\gradlew.bat :app:assembleDebug` | 0 | 1 min 23 s, vykonaných všetkých 36 úloh, vytvorené debug APK. |
| `.\gradlew.bat :app:testDebugUnitTest` | 0 | `NO-SOURCE`, vykonaných 0 JVM testov. |
| `.\gradlew.bat :app:lintDebug` | 0 | 0 chýb, 23 upozornení. Z nich je 22 o dostupných verziách a jedno o ikone aplikácie. |
| `.\gradlew.bat :app:assembleDebugAndroidTest` | 0 | Vytvorené testovacie APK vrátane `StartupSmokeTest.launchesRunoraWithApplicationContainer`. |
| `adb.exe devices -l` | 0 | Prázdny zoznam zariadení. |
| `.\gradlew.bat :app:connectedDebugAndroidTest` | 1 | `DeviceException: No connected devices!`, vykonaných 0 testov. |
| `aapt.exe dump badging app/build/outputs/apk/debug/app-debug.apk` | 0 | `com.runora.app`, názov `Runora`, minSdk 26, targetSdk 36, launcher `com.runora.app.MainActivity`. |
| `apksigner.bat verify --verbose app/build/outputs/apk/debug/app-debug.apk` | 0 | Platný podpis APK schémy v2. |

**Plan compliance:** full. Zdrojový kód zodpovedá kroku 1 vrátane úplného wrappera, verzií podľa §3.1, manifestu, pravidiel zálohovania, aplikačného kontajnera, prázdnej Compose Activity a testovacej infraštruktúry. Nenašiel som implementáciu ďalších krokov ani chybu zdrojového kódu v posudzovanom rozsahu.

**Acceptance evidence:** AC-01 **PASS**. Nezávislé zostavenie z čistej kópie vytvorilo platné podpísané APK. Otvorenie aplikácie podľa §12 a štartovacia časť AC-02/M-01 sú **NOT_RUN** na API 26 aj API 36. Statická časť AC-27 pre tento krok **PASS**. Zlúčený manifest nemá oprávnenia INTERNET, kalendára, polohy ani notifikácií. Má `allowBackup=false` a oba odkazy na pravidlá vylučujúce databázu zo zálohy a prenosu.

**Findings:**

1. **Blokujúce, environment, `DESIGN.md:760`.** ADB nenašiel pripojené zariadenie. Použitý SDK neobsahuje emulátor ani systémové obrazy a v používateľskom umiestnení nie je AVD. Povinný výstup kroku 1, otvorenie Runory, preto zostáva neoverený na oboch referenčných API.

**Recommendation:** resolve environment
