## Verification Report

**Verdict:** PASS

**Root cause of FAIL:** n/a

**Scope and snapshot:** `DESIGN.md` §12, krok 5, US-07 až US-11. Revízia dokumentu `fe181906bcccc5d7c3b70a685e4a670faf1e4c61`, BASE `a6c7e62ba28c5a9ad30640afa7de4c91bf0cc68e`, kandidát `step5-v2`, kolo 2/2. Pred testami aj po vypnutí emulátorov sa zhodovali HEAD, čistý index, úplný diff, inventár, veľkosti a SHA-256 všetkých 129 súborov aj obsah siedmich nových súborov. `git diff --check` skončil s kódom 0.

**Own test run:** Nasledujúci príkaz som vykonal osobitne na API 26 a API 36. Obe spustenia skončili s kódom 0.

```powershell
.\gradlew.bat --offline --max-workers=2 '-Pkotlin.compiler.execution.strategy=in-process' -I .gradle/runora-step5-verifier-02/build.init.gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.runoraCaptureScreenshots=true'
```

- Debug APK aj testovacie APK sa zostavili. Pri prvom spustení sa vykonalo všetkých 81 Gradle úloh vrátane JVM testov. Vlastné XML potvrdilo **15/15 JVM, 54/54 Android na API 26 a 54/54 Android na API 36**, bez chýb, zlyhaní a preskočení. Porovnanie názvov potvrdilo všetkých 15 pôvodných JVM a 40 pôvodných Android testov. Lint zaznamenal nula chýb a dve upozornenia `AppBundleLocaleChanges` a `ObsoleteSdkInt`.
- `& .gradle/runora-step5-verifier-02/resume.ps1` skončil s kódom 0. Dokončil prechody v hlavnom APK cez `post.ps1 -Api 26` a `post.ps1 -Api 36`. Oba emulátory mali 720 × 1600 px, 320 dpi a žiadnu aktívnu predvolenú sieť. API 26 používalo Launcher3, API 36 Quickstep. Po kontrolách sa zhodovali pôvodné nastavenia písma, rotácie aj témy. Obe vypnutia skončili s kódom 0 a prázdnym zoznamom ADB. V záznamoch bolo nula ANR pre Runoru.
- Vlastné dôkazy sú v `.gradle/runora-step5-verifier-02/`, najmä `snapshot-before.log`, `snapshot-after.log`, `verified-*-inventory.log`, `jvm-results/`, `api26-results/`, `api36-results/`, `lint-results-debug.xml`, `api*-final-connected.log`, `api*-missing-parent.log` a `api*-probe-direct-selected-day.png`. Dva čiastkové pokusy o vizuálny prechod na API 26 prerušilo ovládanie klávesnice v overovacom skripte. Konečný izolovaný navigačný prechod prešiel na oboch API.

**Plan compliance:** full. Porovnanie s BASE potvrdilo zachovanie krokov 1–4, schémy Room v1 a verejného kontraktu `PlannerRepository`. Zmeny pokrývajú tréningy, cviky a jedlá v dennom pláne. Kroky 6 a 7 zostávajú mimo tohto priechodu.

**Acceptance evidence:**

- **PASS — AC-06 až AC-09.** Súbeh povolil jeden tréning na deň a konflikt ponúkol otvorenie existujúceho. Testy overili uloženie hlavičky pred prvým cvikom, nemenný dátum tréningu a jedla, CRUD cvikov, hranice posunu, súvislé poradie po opätovnom otvorení a rozlíšenie nezadanej hmotnosti od nuly. Zmena stavu a poradia zachovala rozpísanú hlavičku bez zápisu jej textu. Pred otvorením cviku fungovali všetky tri voľby pre rozpracovanú hlavičku. Jedlá rovnakého typu zachovali identitu, poradie a možnosť vymazať voliteľný čas aj poznámku.
- **PASS — AC-19, AC-20 a súbeh v rozsahu AC-21.** Spoločná validácia zamerala prvé chybné pole. Testy overili hranice 1–999, čiarku aj bodku, presnú hodnotu 999,99 kg a odmietnutie hodnôt mimo rozsahu či s tretím desatinným miestom. `DeleteUiTest.cancelAndConfirmEachEntity` pokryl všetkých päť entít. `WorkoutUiTest.deleteIncludesExercises` potvrdil odstránenie troch cvikov a zachovanie aktivít, úloh aj jedál. Prešiel rollback kaskády aj zmeny poradia.
- **PASS — §6.6, AC-25 a editorová časť AC-26.** V hlavnom APK oboch API sa dostupný cvik vrátil do tréningu. Po vymazaní tréningu v druhej úlohe Androidu prvá oznámila nedostupnosť cviku. „Pokračovať v úprave“ ponechalo editor otvorený. Až „Zahodiť“ ho vrátilo priamo na zvolenú **stredu 2. decembra 2026**. Samostatne vymazaný cvik so zachovaným tréningom pokryl automatizovaný test na oboch API. Prešli aj rekreácie všetkých troch editorov počas zápisu, kontrola jediného zápisu a navigácie, potvrdenie zahodenia, odlíšenie chyby čítania od prázdneho stavu a opakovanie neúspešného zápisu so zachovaným konceptom.
- **PASS — vizuálna časť AC-23 a AC-24 v rozsahu kroku.** Skontroloval som vlastné snímky dňa, tréningu, cviku a jedla vo svetlej a tmavej téme vrátane 200 % písma, validačných chýb a potvrdzovacích dialógov. **NOT_RUN — TalkBack a fyzický telefón.** Prevzatie celého MVP zostáva otvorené.

**Findings:** Žiadny nevyriešený implementačný ani návrhový nález v rozsahu kroku 5.

**Recommendation:** hand off to human
