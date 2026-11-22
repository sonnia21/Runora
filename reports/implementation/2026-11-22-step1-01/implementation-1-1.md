## Implementation Report

**Status:** partial

**Scope and base:** `DESIGN.md` §12, krok 1. BASE `9bbabb929d9c68e6e3b0b39be160419379d92420`.

**Steps done:** Na čistom východiskovom stave bez Android modulu som pridal oficiálny Gradle 8.13 wrapper, jeden modul `app`, pevné verzie zo §3.1, launcher manifest s pravidlami zálohovania, `RunoraApplication`, aplikačný `AppContainer` a prázdnu Compose `MainActivity`. Nastavil som KSP, export Room schém, JUnit, AndroidJUnitRunner a Compose testy. Test `StartupSmokeTest.launchesRunoraWithApplicationContainer` sa skompiloval do testovacieho APK. Room modely, repository, produktové obrazovky a widget zostávajú v ďalších krokoch. Produktové dokumenty, HEAD a Git index sa nezmenili.

**Files changed:** 21 nových súborov.

- `.gitattributes`, `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/wrapper/gradle-wrapper.jar`, `gradlew`, `gradlew.bat`
- `app/build.gradle.kts`, `app/schemas/.gitkeep`, `app/src/main/AndroidManifest.xml`
- V `app/src/main/java/com/runora/app/` sú `MainActivity.kt`, `RunoraApplication.kt` a `di/AppContainer.kt`.
- V `app/src/main/res/` sú `values/strings.xml`, `values/themes.xml`, `values-night/themes.xml`, `xml/backup_rules.xml` a `xml/data_extraction_rules.xml`.
- `app/src/androidTest/java/com/runora/app/StartupSmokeTest.kt`

**Deviations from the plan:** Žiadne. Verzie a rozsah zodpovedajú kroku 1. Zariadenia neboli dostupné.

**Tests and build:** Windows 11 amd64, Temurin Java a `javac` 17.0.21.1, Android SDK 36 r2, Build Tools 35.0.0, platform-tools 37.0.3. Nástroje sú v ignorovanom priečinku `.gradle/runora-step1-tooling/`. Gradle použil dočasné premenné prostredia bez `local.properties`.

| Príkaz | Exit kód a výsledok |
|---|---|
| `.\gradlew.bat --version` | 0, Gradle 8.13 a JDK 17.0.21.1. |
| `.\gradlew.bat :app:assembleDebug` | 0, `BUILD SUCCESSFUL in 3m 25s`, 36 úloh. Vznikol `app/build/outputs/apk/debug/app-debug.apk`. Gradle zabalil `libandroidx.graphics.path.so` bez odstránenia symbolov. |
| `.\gradlew.bat :app:testDebugUnitTest` | 0, `NO-SOURCE`. Úloha sa spustila, počet vykonaných JVM testov je 0. |
| `.\gradlew.bat :app:lintDebug` | 0, 0 chýb, 23 upozornení. Z toho 22 sa týka novších verzií nástrojov alebo knižníc a 1 chýbajúcej vlastnej ikony. Report je v `app/build/reports/lint-results-debug.html`. |
| `.\gradlew.bat :app:assembleDebugAndroidTest` | 0, `BUILD SUCCESSFUL in 22s`. Vznikol `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`. |
| `adb devices -l` | 0, prázdny zoznam zariadení. |
| `.\gradlew.bat :app:connectedDebugAndroidTest` | 1, `DeviceException: No connected devices!`. Na zariadení sa žiadny test nespustil. |
| `aapt.exe dump badging app/build/outputs/apk/debug/app-debug.apk` | 0, `com.runora.app`, minSdk 26, targetSdk 36, launcher `com.runora.app.MainActivity`. |
| `apksigner.bat verify --verbose app/build/outputs/apk/debug/app-debug.apk` | 0, podpis APK v2 je platný. |

**Acceptance evidence:** **AC-01 PASS** pre zostavenie z východiskového stavu bez predchádzajúcich build výstupov. Wrapper JAR má publikovaný SHA-256 `81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f`. **AC-02 / M-01 NOT_RUN** na API 26 aj API 36. **Statická podkontrola AC-27 PASS** pre zlúčený debug manifest. Neobsahuje oprávnenia INTERNET, kalendára, polohy ani POST_NOTIFICATIONS. Manifest má `allowBackup=false` a odkazuje na výslovné výnimky pre zálohovanie aj prenos. Reálne správanie obnovy je **NOT_RUN**. [Publikované kontrolné súčty Gradle](https://gradle.org/release-checksums/)

**Environment blockers:** ADB nenašiel pripojené zariadenie ani emulátor. Štart aplikácie a inštrumentovaný test na API 26 a API 36 ostávajú neoverené. Zostavenie, kompiláciu testov a lint bolo možné vykonať s lokálne sprístupnenými nástrojmi.

**Open questions:** Žiadne.
