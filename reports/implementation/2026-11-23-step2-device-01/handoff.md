# Runora: dokončené overenie kroku 2

Krok 2 z [DESIGN.md §12](../../../DESIGN.md) má konečný nezávislý verdikt
**PASS**. [SPEC.md](../../../SPEC.md) bol doplňujúcim kontraktom. Krok 3
sa nezačal a produktové dokumenty sa nemenili.

## Čo sa dokončilo

Nadviazali sme na kandidáta step2-v2 nad BASE
`2ab9a36304e1ad17ed7473fee51100beedc6bf15`. Používateľ výslovne požadoval
vyriešiť prostredie, overiť API 26/API 36 a až po úspechu vytvoriť lokálny
commit celého kroku 2 vrátane reportov.

Pripravené sú oficiálne AOSP x86_64 obrazy API 26 rev. 1 a API 36 rev. 2,
Emulator 37.3.10 a dva lokálne AVD. WHPX funguje bez zmien Windows alebo BIOSu.
AVD majú 360 × 800 dp, 4 vCPU, 3 072 MiB RAM a systémový launcher
(AOSP Launcher na API 26, Quickstep na API 36). Všetky SDK/AVD/cache a pomocné
skripty zostávajú v ignorovanom `.gradle/`; nepatria do commitu.

Pripojený telefón sa nenašiel. Vaša súčinnosť pre tento krok nebola potrebná.
Po testovaní sú oba emulátory vypnuté.

## Nájdená chyba a oprava

Prvý skutočný beh API 26 odhalil `AbstractMethodError` v
`PersistenceTest.fileDatabaseSurvivesReopen`. Room 2.8.2 testoval serializačné
rozhranie 1.8.1, ale debug APK poskytoval serialization core 1.7.3.
Zjednotenie BOM na 1.8.1 iba pre debug variant opravilo kompatibilitu bez
odstránenia kontroly exportovanej schémy alebo zmeny testových assertions.

Úprava je v `app/build.gradle.kts`, `gradle/libs.versions.toml` a technickom
[README.md](../../../README.md), podľa pravidla pre preukázané kompatibilitné
úpravy z DESIGN §3.1. Produkčný rozsah ani predpísané hlavné verzie sa nemenili.
Pôvodný neúspešný test je zachovaný v
[api26-initial-failure.xml](evidence/implementer/api26-initial-failure.xml).

## Konečné nezávislé výsledky

Nový verifier v čerstvom kontexte vykonal vlastný rebuild, čistú inštaláciu,
offline otvorenie a testy na každom API. Nezapočítaval výsledky implementera
ako vlastné overenie.

| Kontrola | Výsledok |
| --- | --- |
| Vynútený offline build oboch APK, JVM testy a lint | Exit 0, všetkých 80 úloh vykonaných. |
| JVM testy | 4/4, bez zlyhaní, chýb alebo preskočení. |
| Lint | 0 chýb, 6 upozornení (ikona a verzie nástrojov/závislostí). |
| API 26 Android/Room | 23/23, 0 zlyhaní, chýb a preskočení. |
| API 36 Android/Room | 23/23, 0 zlyhaní, chýb a preskočení. |
| Offline otvorenie API 26 | PASS, MainActivity zobrazená/obnovená, živý proces, 681 ms. |
| Offline otvorenie API 36 | PASS, MainActivity zobrazená/obnovená, živý proces, 5 980 ms. |
| Integrita kandidáta po overení | Všetkých 77 SHA-256 a celý súborový inventár zhodné, HEAD/index stále BASE. |

Každá 23-testová sada zahŕňa 22 nových testov kroku 2 aj pôvodný startup smoke
test. Úspešne prešli Room CRUD, jedinečnosť tréningu pri súbehu, FK/kaskády,
rollback, poradie a prečíslovanie cvikov, validačné chyby, stale úlohy,
perzistencia po znovuotvorení, snapshoty a súhrny. Overená je prázdna Activity
aktuálneho kroku.

## Reporty a dôkazy

- [Implementation Report](implementation-1-1.md), pôvodné znenie.
- [Verification Report — PASS](verification-1.md), pôvodné znenie.
- [API 26 nezávislé JUnit XML](evidence/verifier/api26-junit.xml).
- [API 36 nezávislé JUnit XML](evidence/verifier/api36-junit.xml).
- [API 26 startup](evidence/verifier/api26-startup.png) a
  [API 36 startup](evidence/verifier/api36-startup.png).
- Ďalšie nezávislé startup/environment/connectivity dôkazy, JVM XML a lint XML
  sú v `evidence/verifier/`. Implementer má samostatné dôkazy v
  `evidence/implementer/`.
- [Manifest kandidáta](candidate-1-manifest.json), SHA-256
  `a567cfa1c3e199151e3b74dac521180d98432bded3b19be94f34a4884f00421c`,
  [diff](candidate-1.diff), [obsah nových súborov](candidate-1-new-files.json).
- [Round log](rounds.md): jedna implementačná fáza a jedno nové nezávislé
  overovacie kolo v tomto výslovne vyžiadanom behu.

Staršie reporty z 22. novembra sú historické výsledky pred dostupnosťou
zariadení; ich vtedajšie NOT_RUN/FAIL sa nemenia. Tento report ich dopĺňa
vykonanými výsledkami na oboch požadovaných API.

## Hranice prevzatia a commit

Pre rozsah kroku 2 nezostala povinná kontrola NOT_RUN. Celé vytvorenie plánu
cez UI z M-01, neskoršie obrazovky a widgety, protokoly M-02 až M-08 vrátane
fyzického telefónu a samostatný čistý checkout finálneho odovzdania zostávajú
NOT_RUN mimo tohto kroku. Toto nie je prevzatie celého MVP.

Používateľ schválil lokálny commit po PASS. Obsahom sú len zdroje kroku 2,
schéma, kompatibilitná oprava, README a reporty s vybranými dôkazmi. Žiadne
SDK/AVD, cache, APK, kľúče, lokálne nastavenia ani nesúvisiace súbory.
Nič sa neposiela na GitHub a na krok 3 sa nepokračuje.
