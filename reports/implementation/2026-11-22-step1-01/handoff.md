# Runora: krok 1 — zostaviteľný základ

Implementovaný je iba krok 1 z [DESIGN.md §12](../../../DESIGN.md).
[SPEC.md](../../../SPEC.md) bol doplňujúci kontrakt. Produktové dokumenty
zostali nezmenené; pravidlá, databáza, produktové obrazovky a widget sa
neimplementovali.

BASE: `9bbabb929d9c68e6e3b0b39be160419379d92420`.
Kandidát: `step1-v1`, 21 nových projektových súborov.
Manifest: [candidate-1-manifest.json](candidate-1-manifest.json), SHA-256
`a8152651ff28bd05cca389d6b74ea049d86ab9c9592070874550f4b394479aff`.
Po overení sa zhodovali všetky kontrolné súčty aj zoznam súborov; HEAD a index
zostali na BASE. Zmeny nie sú commitnuté ani odoslané na remote.

## Zmena

Pribudol oficiálny Gradle 8.13 wrapper vrátane JAR, jeden modul `app`, verzie
podľa DESIGN §3.1, KSP/Compose/Room schema export konfigurácia, launcher
manifest, pravidlá záloh, `RunoraApplication`, `AppContainer`, prázdna
`MainActivity` a testovacia infraštruktúra so štartovacím Compose testom.
Zoznam a úplný obsah súborov: [inventár](candidate-1-new-files.json).
Odchýlky od rozsahu alebo predpísaných verzií: žiadne.

## Výsledok nezávislého overenia

**FAIL / environment — resolve environment.** Verifier nenašiel chybu kódu
v rozsahu kroku 1. Chýbajú zariadenia na potvrdenie otvorenia aplikácie.
Úplný nezmenený [Verification Report](verification-1.md) obsahuje vlastné
príkazy, exit kódy, dôkazy a nález. Krok 1 preto ešte nie je úplne overený.

| Kontrola | Výsledok implementera aj nezávislého verifiera |
| --- | --- |
| `:app:assembleDebug` | PASS; verifier zostavil čerstvú kópiu zdrojov bez predošlých build výstupov. |
| `:app:testDebugUnitTest` | Exit 0, NO-SOURCE; vykonaných 0 JVM testov. |
| `:app:lintDebug` | PASS, 0 chýb a 23 upozornení (22 o dostupných novších verziách, 1 o ikone). |
| `:app:assembleDebugAndroidTest` | PASS; štartovací test sa skompiloval do testovacieho APK. |
| `:app:connectedDebugAndroidTest` | NOT_RUN, exit 1 pre `No connected devices`; vykonaných 0 testov. |
| Identita, minSdk/targetSdk a launcher v APK | PASS: com.runora.app, 26/36, MainActivity. |
| Podpis debug APK | PASS, v2. |
| Statická časť AC-27 | PASS, bez zakázaných oprávnení v zlúčenom manifeste. |

AC-01 je overené. Spustenie Activity a štartovacia časť AC-02/M-01 na API 26
a API 36 sú NOT_RUN. Reálne správanie pravidiel zálohovania ostáva neoverené.
Výsledok tohto kroku neznamená prevzatie MVP ani PASS ostatných AC.

Debug APK: `app/build/outputs/apk/debug/app-debug.apk` v koreňovom projekte.
Testovacie APK: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`.
Lint: `app/build/reports/lint-results-debug.html`. Tieto výstupy sú ignorované Gitom.

## Prostredie a zostávajúce kontroly

Build prešiel na lokálne sprístupnenom Temurin 17.0.21.1+2, Android SDK 36 r2,
Build Tools 35.0.0 a platform-tools 37.0.3. Nástroje a cache sú iba v ignorovanom
`.gradle/runora-step1-tooling/`; systémová Java 8 sa nemenila. Pri ďalšom behu
treba opäť nastaviť príslušné premenné alebo použiť vlastné JDK/SDK.

Príklad prostredia pre opakovanie z koreňa projektu v PowerShelli:

```powershell
$runoraTooling = Join-Path (Get-Location) '.gradle/runora-step1-tooling'
$env:JAVA_HOME = Join-Path $runoraTooling 'jdk-17.0.21.1+2'
$env:ANDROID_HOME = Join-Path $runoraTooling 'android-sdk'
$env:GRADLE_USER_HOME = Join-Path $runoraTooling 'gradle-user-home'
$env:ANDROID_USER_HOME = Join-Path $runoraTooling 'android-user'
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:assembleDebugAndroidTest
```

Pripojiť zariadenie alebo pripraviť emulátory API 26 a API 36 podľa DESIGN §11.6.
Na každom API samostatne nainštalovať APK, overiť otvorenie prázdnej Activity
a vykonať `:app:connectedDebugAndroidTest`; zaznamenať obraz, zariadenie a dôkazy.
SDK zatiaľ neobsahuje emulator ani systémové obrazy; ADB vracia prázdny zoznam.

## Krátky log

1. Implementer: nový kontext, `gpt-6.2-sol / high`; fáza 1, pokus 1.
   [Implementation Report](implementation-1-1.md): partial pre chýbajúce zariadenia.
2. Verifier: nový nezávislý kontext, `gpt-6.2-astra / high`; kolo 1.
   Vlastné zostavenie a kontroly; FAIL len pre prostredie, žiadna chyba kódu.
3. Potvrdený nezmenený kandidát. Opravy: 0. Ďalšie overovacie kolo: nepoužité.
   Postup zastavený na vetve environment, krok 2 sa nezačal.

Podrobný [round log](rounds.md). Žiadne konverzácie ani súkromné uvažovanie
agentov sa do reportov neukladali. Toto je lokálne odovzdanie, nie vzdialený PR.
