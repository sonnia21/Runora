# Runora: krok 2 — pravidlá a databáza

Implementovaný je iba krok 2 z [DESIGN.md §12](../../../DESIGN.md), so
[SPEC.md](../../../SPEC.md) ako doplňujúcim kontraktom. Produktové dokumenty,
predpísané verzie a rozsah sa nezmenili. Krok 3 sa nezačal.

## Základ a stav Git

Na výslovné schválenie používateľa bol vytvorený lokálny commit kroku 1
`2ab9a36304e1ad17ed7473fee51100beedc6bf15` z 21 skontrolovaných projektových
súborov a ôsmich reportových artefaktov. Kontrola po commite potvrdila čistý
pracovný strom. Otvorenie na API 26/36 ostalo pravdivo NOT_RUN.

Tento commit je nemenným BASE celého priechodu kroku 2. Konečný kandidát je
`step2-v2`: 40 nových aplikačných súborov a upravený `AppContainer.kt`.
Krok 2 ani jeho reporty nie sú commitnuté. Index a HEAD zostali na BASE.
Nič sa neposlalo na remote ani nepublikovalo.

[Konečný manifest](candidate-2-manifest.json) má SHA-256
`dc23bed09278eae0733a7cf5a45c5972547645756705d0d9a3060bb6e31c0b01`.
Po poslednom overení sa zhodovali všetky kontrolné súčty 84 zachytených súborov
aj celý zoznam kandidáta. [Diff](candidate-2.diff), [stav](candidate-2-status.txt)
a [úplný obsah nových súborov](candidate-2-new-files.json) zachytávajú výsledok.

## Zmena a opravy

- Modely vstupov, výstupov a výsledkov podľa úplného kontraktu DESIGN §8.1.
- Spoločná validácia, Unicode limity, dátumy 2026–2100 a presný parser
  hmotnosti do 999,99 kg s uložením v stotinách.
- Testovateľné pravidlá dátumov a `AppClock` s aktuálnym systémovým pásmom.
- Päť Room tabuliek, DAO, indexy, UNIQUE dátum tréningu, FK a kaskáda cvikov,
  mapovanie a export schémy v1.
- Úplná repository, transakčné snapshoty a súhrny, oddelené zápisy textu a
  stavu, poradie cvikov, kontrola existencie a zdieľané pravidlá zápisov.
- Zapojenie databázy, repository a hodín do AppContainera; JVM a Android testy.

Prvý verifier našiel dve chyby v testoch. Opravný implementer posilnil test
prečíslovania po vymazaní cviku a zaviedol 13 pevných UUID pre fixture
F-01/F-02. Oprava zmenila iba osem súborov androidTest, produkčné UUID sa
naďalej generujú bežným spôsobom. Posledný verifier potvrdil súlad a nenašiel
ďalší implementačný alebo návrhový defekt. Odchýlky od plánu: žiadne.

## Reporty

- [Prvotný Implementation Report](implementation-1-1.md).
- [Verification Report 1](verification-1.md): FAIL / implementation, dva nálezy.
- [Implementation Report opravy](implementation-2-1.md).
- [Konečný Verification Report](verification-2.md): **FAIL / environment**,
  odporúčanie `resolve environment`; bez nájdenej implementačnej chyby.

Reporty sú uložené v pôvodnom znení. Konečný výsledok je implementovaný krok
s čiastočným overením; chýbajúce vykonanie Android testov nemožno označiť PASS.

## Kontroly

Implementer opravy aj posledný nezávislý verifier spustili:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --rerun-tasks --offline
```

Po povolenom opakovaní pri sandbox blokovaní lokálneho daemónu: exit 0,
všetkých 80 úloh vykonaných. Temurin JDK 17.0.21.1+2, SDK platforma 36,
Build Tools 35.0.0. Prostredie je procesové a nástroje sú v ignorovanom
`.gradle/runora-step1-tooling/`; systémové nastavenia sa nemenili.

| Kontrola | Konečný výsledok |
| --- | --- |
| Debug APK a testovacie APK | PASS, obe zostavené. |
| JVM testy | 4 vykonané, 0 zlyhaní, chýb alebo preskočení. |
| Lint | 0 chýb, 23 upozornení na pevné verzie alebo ikonu. |
| `git diff --check BASE` | PASS. |
| Doplnkové SQLite kontroly exportovanej schémy | PASS pre testované UNIQUE/FK, osamotené cviky, kaskádu a rollback; nenahrádzajú Room testy. |
| Fixture UUID | PASS, 13 pevných a dve sentinel UUID sú kanonické a odlišné. |
| `adb devices -l` | Exit 0, prázdny zoznam. |
| `:app:connectedDebugAndroidTest --offline` | Exit 1, `No connected devices!`; vykonaných 0 inštrumentovaných testov. |

Scoped AC-12, AC-19 a JVM časť AC-22 majú vykonaný dôkaz PASS. Samotný úspešný
build a kompilácia testov nepreukazujú správne behové správanie Room.

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.
Testovacie APK: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`.
JUnit XML: `app/build/test-results/testDebugUnitTest/`.
Lint: `app/build/reports/lint-results-debug.html`. Výstupy sú ignorované Gitom.

## Nevykonané kontroly

**NOT_RUN:** všetkých 22 nových Android testov a pôvodný startup smoke test.
Chýba Android zariadenie; SDK nemá emulator ani systémové obrazy. Zostáva
vykonať Room CRUD, radenie a prečíslovanie, súbeh tréningov, kaskádu a rollback,
failure precedence, invalidáciu snapshotov a súhrny, perzistenciu po znovuotvorení,
zastarané akcie úloh a zachovanie uložených dátumov pri zmene pásma.
Patria sem databázové časti AC-04–AC-10, AC-15, AC-17, AC-18, AC-20–AC-22.

Otvorenie aplikácie na API 26 aj API 36 tiež ostáva NOT_RUN. Na pokračovanie
overenia treba pripojiť testovací Android alebo pripraviť príslušné emulátory
a vykonať zariadenové testy na oboch požadovaných API. Úplné prevzatie MVP
sa týmto priechodom nepotvrdzuje.

## Krátky log

1. Implementer `gpt-6.2-sol / high`, nový kontext, fáza 1/pokus 1 → partial.
2. Verifier `gpt-6.2-astra / high`, nový kontext, kolo 1 → FAIL / implementation.
3. Nový implementer `gpt-6.2-sol / high`, fáza 2/pokus 1 → obe opravy, partial.
4. Nový verifier `gpt-6.2-astra / high`, kolo 2 → FAIL len pre prostredie.
5. Orchestrátor potvrdil nezmenený kandidát a ukončil priechod. Ďalšie opravné
   ani tretie overovacie kolo sa nespustilo. Podrobnosti: [rounds.md](rounds.md).
