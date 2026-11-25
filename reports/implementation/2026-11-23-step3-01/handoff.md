# Runora — krok 3: téma a spoločné komponenty

Konečný nezávislý verdikt je **PASS** pre krok 3 z
[DESIGN.md §12](../../../DESIGN.md), so [SPEC.md](../../../SPEC.md) ako
doplňujúcim kontraktom. Krok 4 sa nezačal. Toto nie je prevzatie celého MVP.

## Základ, prerušenie a povolená výnimka

BASE zostal počas celého priechodu
`15d3f5dfeb2bbe6804b85d0516a243cdeaf8ad62`. Pôvodný Git bol čistý.
Po prerušení implementera limitom služby používateľ výslovne povolil
pokračovať s existujúcimi necommitnutými zmenami a zachovať tento porovnávací
základ. Táto výnimka nahradila iba požiadavku na čistý pracovný strom pre
pokračovanie. Práca sa nezahodila, nezačala odznova a nevznikol predbežný
commit neoverených súborov. História pokusov a reportov zostala zachovaná.

Kandidát `step3-v2` obsahuje 40 zmenených aplikačných súborov (6 úprav a
34 nových). [Manifest](candidate-2-manifest.json) pokrýva 111 zdrojových,
konfiguračných a produktových súborov. SHA-256 manifestu je
`f7823658c44c963aa241ffe349af6f62b70fed640bc205efd2bca60c85eeab3a`.
Všetky kontrolné súčty aj inventár sa zhodovali pred a po poslednom overení.
HEAD a index zostali na BASE až do prípravy schváleného finálneho commitu.

## Implementovaný rozsah

- Systémová svetlá/tmavá téma podľa presných tokenov, typografie a rozmerov.
- Lokálne vektorové ikony, ornament a adaptívna launcher ikona.
- Spoločné komponenty dátumu, sekcií, formulára, potvrdenia, načítavania,
  prázdneho obsahu a chyby s opakovaním.
- Denný pohľad napojený na skutočnú Room repository, bez produkčného seedu.
- Základ navigácie Deň/Týždeň/Mesiac, nezávislé obdobia, zachovanie vybraného
  dňa/karty pri rekreácii a správne systémové Späť.
- Týždeň/Mesiac výslovne uvádzajú nedostupnosť plných prehľadov. Položky dňa
  sú iba na čítanie; editory, zápisové akcie a widget sa neimplementovali.

Databáza, repository, doména, schéma, wrapper, produktové dokumenty a pôvodné
testy zostali zhodné so základom.

## Opravy a odchýlky

Použitý je už pripnutý Material 3 Compose kalendár so slovenskou konfiguráciou.
Nahradil pôvodný natívny pokus po preukázanom páde a probléme lokalizácie.
Opravila sa obnova zvolenej karty, následný systémový Back a 12 dp tvar akcií.
Testové selektory rešpektujú rozdielnu interpunkciu dátumu medzi API verziami.

Prvý nezávislý verifier našiel odrezané dni kalendára na šírku. Opravný
implementer pridal zvislé posúvanie kalendára pri zachovanej prirodzenej výške
riadkov a viditeľných akciách. Nový regresný test vyvolá skutočnú rotáciu,
fyzickým gestom dosiahne prvý/posledný deň šesťriadkového mesiaca a overí
48 dp ciele, potvrdenie aj zrušenie. Negatívny beh na pôvodnej verzii zlyhal
na očakávanom mieste; na opravenej verzii prešiel.

Produktový rozsah ani pripnuté verzie sa nemenili. Žiadna nevyriešená chyba
v overenom rozsahu nezostala. Samostatné implementerove pomocné replay pokusy,
ktoré zlyhali na diagnostike alebo System UI, sa v jeho reporte nemenia na PASS.
Nový verifier vykonal tú istú produkčnú kontrolu samostatne a úspešne.

## Nezávislé výsledky

| Kontrola | Výsledok |
| --- | --- |
| Nútený build aplikácie, test APK, JVM a lint | Exit 0, vykonaných všetkých 80 úloh. |
| JVM | 8/8, bez zlyhaní, chýb alebo preskočení. |
| Lint | 0 chýb, 7 upozornení. |
| API 26 Android | 32/32, všetkých 23 pôvodných metód zachovaných. |
| API 36 Android | 32/32, všetkých 23 pôvodných metód zachovaných. |
| Skutočné systémové písmo 200 % | 2/2 na každom API, rotácia a formulár/potvrdenie. |
| Produkčný offline štart | PASS na oboch API; všetkých päť tabuliek prázdnych. |
| Vzhľad | PASS, skontrolované obe systémové témy a vybrané 200 % stavy. |
| Kalendár na šírku | PASS na oboch API pri 100 % aj 200 %, reálne dotyky vybrali 1. a 30. november; potvrdenie/zrušenie dostupné. |
| Rekreácia a Back | PASS na oboch API; vybraný deň a Mesiac sa zachovali, Back otvorilo správny deň. |

AVD boli AOSP x86_64 API 26/36, 360 × 800 dp na výšku (800 × 360 dp na šírku),
4 vCPU, 3 GiB RAM a WHPX. Nastavenia písma, témy a rotácie sa obnovili a oba
emulátory sú vypnuté. SDK/AVD/cache/pomocné skripty ostávajú v ignorovanom
`.gradle/`. APK sa neukladajú do Git commitu.

## Reporty a screenshoty

- [Implementačný report po pokračovaní](implementation-1-2.md).
- [Prvé overenie — FAIL](verification-1.md).
- [Report opravy](implementation-2-2.md).
- [Konečné nezávislé overenie — PASS](verification-2.md).
- [Round log](rounds.md), vrátane prerušenia, výnimky a zachovaných limitov.
- [Diff](candidate-2.diff) a [úplný obsah nových súborov](candidate-2-new-files.json).

Finálne nezávislé dôkazy sú v `evidence/verifier-round2/`:

- [Svetlý deň API 26](evidence/verifier-round2/api26-final-day-light.png),
  [tmavý deň API 26](evidence/verifier-round2/api26-final-day-dark.png).
- [Svetlý deň API 36](evidence/verifier-round2/api36-final-day-light.png),
  [tmavý deň API 36](evidence/verifier-round2/api36-final-day-dark.png).
- Kalendár/Mesiac v oboch témach a krajné výbery na šírku pri 100/200 %,
  vrátane XML s rozmermi cieľov a záznamov meraní.
- `api26-final-junit.xml`, `api36-final-junit.xml`, obe `font200` XML,
  JVM XML a lint XML.

Predchádzajúce dôkazy implementera a prvého verifiera sú zachované oddelene.

## NOT_RUN a hranice dokončenia

Živý TalkBack zostáva **NOT_RUN**, pretože AOSP obrazy nemali jeho službu.
Sémantika a dosiahnuteľnosť kontrolovaných prvkov boli overené testami a
hierarchiou, ale nenahrádzajú živý TalkBack. Plné editorské, prehľadové,
widgetové, fyzické a celkové MVP protokoly patria ďalším krokom a zostávajú
otvorené. Nedokončené funkcie sa v aplikácii neprezentujú ako hotové.

## Log a lokálny commit

Pôvodné počítadlá sa neresetovali: fáza 1/pokus 1 bola prerušená limitom,
pokus 2 dokončený; fáza 2/pokus 1 bol prerušený dispatch bez výsledku,
pokus 2 opravil nález. Overovacie kolo 1 skončilo FAIL, kolo 2 PASS.
Nevzniklo tretie overovacie kolo ani predbežný commit neoverenej práce.

Používateľ schválil lokálny commit po PASS. Jeho obsahom sú len zdroje kroku 3
a reporty s vybranými dôkazmi, bez tajomstiev, SDK/AVD, APK, cache a lokálnych
nastavení. Nič sa neposiela na GitHub a krok 4 sa nezačína.
