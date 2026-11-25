## Verification Report

**Verdict:** PASS

**Root cause of FAIL:** n/a

**Scope and snapshot:** DESIGN §12, krok 3, druhé a posledné overovacie kolo. BASE `15d3f5dfeb2bbe6804b85d0516a243cdeaf8ad62`, kandidát `step3-v2`, DESIGN blob `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, SPEC blob `f279845c3052a705a5830f0776eee7c2e3d9cd58`. Pred overením aj po ňom sa zhodovalo všetkých **111 ciest, veľkostí a SHA-256**, celý diff, všetkých 34 nových súborov aj 40 riadkov stavu kandidáta. HEAD zostal na BASE, index bol prázdny. [Vstupná kontrola](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/snapshot-before.log>) · [Záverečná kontrola](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/snapshot-after.log>)

**Own test run:**

Všetky nasledujúce výsledky pochádzajú z vlastného spustenia v `.gradle/runora-step3-verifier-02`. Prostredie používalo Temurin `17.0.21.1+2`, Gradle `8.13`, SDK 36, Build Tools `35.0.0` a Platform Tools `37.0.3`. Emulátory bežali postupne cez WHPX so 4 vCPU, 3072 MiB RAM a obrazovkou 720 × 1600 px pri 320 dpi. API 26 používalo Android 8.0.0 `OSR1.180418.004` s Launcher3. API 36 používalo Android 16 `BE2A.250530.026.D1` s Quickstep.

```powershell
$d = '.gradle/runora-step3-verifier-02'
. "$d/environment.ps1"

.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --rerun-tasks --offline --continue --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'

.\gradlew.bat :app:connectedDebugAndroidTest --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true' '-Pandroid.testInstrumentationRunnerArguments.class=com.runora.app.CommonComponentsUiTest,com.runora.app.DatePickerRotationUiTest'
```

| Kontrola | Vlastný výsledok |
|---|---|
| Nútený build, JVM, lint a test APK | Exit `0`, vykonaných 80 úloh. JVM **8/8**, lint **0 chýb a 7 upozornení**. [Build](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/build-final.log>) · [JVM](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/jvm-summary.log>) · [Lint XML](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/lint.xml>) |
| API 26, úplná a filtrovaná sada | Oba príkazy exit `0`. **32/32** pri 100 %, **2/2** pri skutočnom systémovom `font_scale=2.0`, bez chýb a preskočení. V úplnej sade prešlo všetkých 23 metód z BASE podľa mena. [Výpis testov a presné cesty k obom XML](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-tests-summary.log>) |
| API 36, úplná a filtrovaná sada | Oba príkazy exit `0`. **32/32** pri 100 %, **2/2** pri skutočnom systémovom `font_scale=2.0`, bez chýb a preskočení. V úplnej sade prešlo všetkých 23 metód z BASE podľa mena. [Výpis testov a presné cesty k obom XML](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-tests-summary.log>) |
| Produkčný APK a test APK | SHA-256 čerstvého produkčného APK `6687ec2d39f630157abf8753c0d6ac4063cabdc0edf82b90d4cbac97d8da3a04`, test APK `afaac29a019aa310c215e0ecd939ae058f731340ac9ed681df776a9b96152ba2`. `adb shell sha256sum` pre nainštalovaný produkčný `base.apk` vrátil na oboch zariadeniach prvú hodnotu. AAPT potvrdil `com.runora.app`, SDK 26–36, launcher `MainActivity` a absenciu oprávnenia `INTERNET`. [Hashy](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/apk-hashes.txt>) · [AAPT](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/apk-badging.txt>) |

Samostatné produkčné kontroly použili tieto vstupné príkazy. Skripty obsahujú presné volania `adb install`, `pm clear`, `am start`, `settings`, `input tap`, `input swipe`, `uiautomator dump`, `screencap` a SQLite. Dáta Runory boli vyčistené výlučne na vyhradených AVD.

```powershell
& "$d/start-avd.ps1" -Api 26
& "$d/check-device.ps1" -Api 26
& "$d/new-device.ps1" -Api 36
```

Obidva priechody skončili exit `0`. Počiatočný sandboxový pokus o Gradle aj ADB skončil exit `1` pri lokálnom daemone. Autorizované lokálne spustenie umožnilo vykonať všetky uvedené kontroly offline. Obidve AVD obnovili svoje pôvodné nastavenia písma, nočného režimu a rotácie. Po vypnutí bol zoznam `adb devices -l` prázdny. [API 26](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-run.log>) · [API 36](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-run.log>) · [Záverečný stav ADB](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/devices-final.log>)

**Plan compliance:** full. Skontroloval som celý kandidát vrátane 34 nových súborov. Produkčný deň odoberá `RoomPlannerRepository.observeDay` cez `AppContainer` a `DayViewModel`. Navigácia obsahuje deň, týždeň a mesiac. Týždenná a mesačná záložka uvádzajú svoje obdobie a dostupnosť. Zobrazené položky dňa sú iba na čítanie. Produktové dokumenty, wrapper, schéma Room, dátová a doménová vrstva a pôvodné testy sa zhodujú s BASE. Rozsah neobsahuje editory, zápisové akcie, úplné prehľady ani widget.

**Acceptance evidence:**

- **PASS — rozsah AC-01/02/03 a M-01.** Na oboch API sa čerstvá inštalácia otvorila po slovensky s hlásením „Tento deň ešte nemá plán.“ pri `Active default network: none`. Priamy dotaz na `activities`, `tasks`, `workouts`, `meals` a `exercises` v produkčnej databáze vrátil na oboch AVD päť núl. Samostatný inštrumentovaný test s reálnou Room databázou overil zobrazenie všetkých štyroch kategórií po vložení fixture a prázdny susedný deň. [Produkčný záznam API 26](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-visual.log>) · [Produkčný záznam API 36](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-visual.log>)
- **PASS — navigácia, rekreácia a Back.** Na oboch AVD som v produkčnej aplikácii zmenil deň na 26. november 2026 a otvoril Mesiac. Po zmene systémovej konfigurácie zostal otvorený Mesiac. Back vrátil 26. november. Na API 36 záznam systému navyše zachytáva zničenie a opätovné vytvorenie `MainActivity`. [API 26](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-recreation.log>) · [API 36](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-recreation.log>) · [Životný cyklus](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-main-lifecycle.log>)
- **PASS — zdieľaný kalendár, rozsah AC-03/12/24.** V každom zo štyroch produkčných priechodov som otvoril šesťriadkový november 2026 na výšku a otočil otvorený dialóg na šírku. Dotyk vybral 1. november. **Zrušiť** zachovalo pôvodný 25. november. Pri ďalšom otvorení dva zvislé swipy sprístupnili 30. november. Dotyk ho vybral a **Potvrdiť** otvorilo jeho denný plán. Každý krajný deň mal viditeľnú plochu **96 × 96 px = 48 × 48 dp**. Zrušiť/Potvrdiť merali 122 × 96 a 148 × 96 px pri 100 %, respektíve 184 × 107 a 232 × 107 px pri 200 %. Implementerov údaj **NOT_RUN** pre jeho dodatočný produkčný pokus na API 26 pri 100 % ostáva historicky správny. Tento nezávislý priechod tej istej kontroly skončil **PASS**. [Rozmery API 26](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-targets.log>) · [Rozmery API 36](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-targets.log>) · [Štyri snímky API 26](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-contact-landscape.jpg>) · [Štyri snímky API 36](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-contact-landscape.jpg>)
- **PASS — AC-23 a kontrolované časti AC-24/M-06.** Vizuálne som skontroloval deň, mesačnú záložku a kalendár v oboch systémových témach, posúvanie dňa pri 200 %, ornament, písma a lokálne ikony. Produkčné PNG na oboch API obsahujú presné farby pozadia a kariet `#F5EFDF`/`#FFF9ED` a `#111C1A`/`#1B2A26`. Spoločný formulár pri 200 % ukázal čitateľnú chybu poľa a potvrdenie s oboma dostupnými akciami. [Portrét API 26](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-contact-portrait.jpg>) · [Portrét API 36](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-contact-portrait.jpg>) · [Fixture API 26](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api26-contact-fixtures.jpg>) · [Fixture API 36](<C:/Users/sonap/OneDrive/Documents/ChatGPT/appka/.gradle/runora-step3-verifier-02/api36-contact-fixtures.jpg>)
- **PASS — denná časť AC-26/M-07.** Vlastné JVM a Android testy rozlíšili načítavanie, chybu, prázdny deň a naplnený deň. Akcia „Skúsiť znova“ vytvorila nové predplatné a po úspešnom čítaní nahradila chybu výsledkom. Snímky oboch fixture sád zobrazujú text chyby a tlačidlo opakovania.
- **NOT_RUN — živý TalkBack.** Testovacie AOSP obrazy nemali službu TalkBack. Celkové M-06, fyzický widgetový protokol a prevzatie celého MVP ostávajú otvorené pre príslušné ďalšie kroky.

Pre zabalenie dôkazov sú originálne PNG a XML v `.gradle/runora-step3-verifier-02/`. Pre každé `N` rovné `26` a `36` sú portrétové súbory `apiN-final-day-light.png`, `apiN-final-day-dark.png`, `apiN-final-month-light.png`, `apiN-final-month-dark.png`, `apiN-final-date-picker-light.png` a `apiN-final-date-picker-dark.png`. Pre každé `P` rovné `100` a `200` sú obe produkčné krajné voľby v `apiN-landscape-fontP-first-selected.png` a `apiN-landscape-fontP-last-selected.png`. Príslušné XML majú rovnaké meno s príponou `.xml`. XML po návrate do dňa majú koncovky `-cancelled.xml` a `-confirmed.xml`.

**Findings:** Žiadny nevyriešený defekt v overovanom rozsahu. Sedem upozornení lintu a neprítomnosť TalkBack sú zaznamenané vyššie.

**Recommendation:** hand off to human
