# Krok 5 – Tréning a jedlá

Krok 5 podľa [DESIGN §12](../../../DESIGN.md) má nezávislý **PASS** pre US-07 až US-11. Denný plán teraz otvára editory tréningu, cvikov a jedál nad skutočnou repository. Tréning je najviac jeden na deň; konflikt umožní otvoriť existujúci. Hlavička sa uloží pred pridávaním cvikov. Cviky podporujú úpravu, potvrdené vymazanie a transakčné poradie, série/opakovania 1–999 a voliteľnú hmotnosť 0–999,99 kg s rozlíšením null a nuly. Dokončenie a opätovné otvorenie nemení rozpracovanú hlavičku. Vymazanie tréningu odstráni aj jeho cviky a zachová ostatné kategórie.

Jedlá podporujú viac položiek rovnakého typu, úpravu, potvrdené vymazanie a vyprázdnenie času aj poznámky. Tréning a jedlo majú po vytvorení nemenný dátum. Editory obsahujú validáciu so zameraním prvého chybného poľa, prázdne/chybové stavy, retry, ochranu pred opakovaným zápisom a potvrdenie zahodenia konceptu. Koncepty prežijú rekreáciu; vymazaný záznam sa neobnovuje uložením.

BASE: `a6c7e62ba28c5a9ad30640afa7de4c91bf0cc68e`. Finálny kandidát `step5-v2`: 13 upravených a 7 nových súborov. Úplný diff je v `candidate-2.diff`, nové obsahy v `candidate-2-new-files.json` a 129 odtlačkov v `candidate-2-manifest.json`. Produktové dokumenty, Room schéma v1 a verejné rozhranie PlannerRepository zostali zachované. Týždenný/mesačný prehľad a widget sa neimplementovali.

## Reporty

- [Implementácia](implementation-1-1.md), [prvé nezávislé overenie FAIL](verification-1.md).
- [Oprava](implementation-2-1.md), [finálne nezávislé overenie PASS](verification-2.md).
- [Evidencia priechodu](rounds.md): implementačná fáza1pokus1, opravná fáza2pokus1, overenia1 a2. Prerušenia limitom účtu pokračovali v tých istých kontextoch a kolách, bez resetu limitov.

Prvý verifier reprodukoval návrat z cviku s vymazaným rodičom cez ďalší nedostupný editor. Oprava zachovala potvrdenie rozpracovaných zmien a po výslovnom zahodení vracia používateľa priamo na zvolený deň. Dostupný cvik sa naďalej vracia do tréningu. Nesprávne očakávanie testu bolo nahradené regresiami pre chýbajúci tréning aj samostatne chýbajúci cvik, koncept aj čistý stav, rotáciu a zvolený deň. Produkčné APK overilo postup s dvoma úlohami Androidu na oboch API. Pôvodný FAIL a jeho dôkazy zostali zachované.

## Výsledky finálneho verifiera

| Kontrola | Výsledok |
|---|---|
| Build aplikácie a testovacieho APK | PASS na oboch API |
| JVM testy | 15/15, bez chýb a preskočení |
| Android/Room/UI API 26 | 54/54, bez chýb a preskočení |
| Android/Room/UI API 36 | 54/54, bez chýb a preskočení |
| Pôvodné testy podľa mien | Všetkých 15 JVM a 40 Android na každom API zachovaných |
| Lint | 0 chýb, 2 existujúce upozornenia |
| Skutočné APK: zdravý návrat a vymazaný rodič | PASS na oboch API |
| Svetlo/tma, 200 % písmo, validácia a dialógy | PASS pre rozsah kroku |
| Finálny snapshot, HEAD a index | Nezmenené počas overenia |

Presné príkazy a prostredie sú vo finálnom reporte. Skopírované logy, XML a screenshoty sú v [evidence/verifier-round2](evidence/verifier-round2/). Príklady: [tréning vo svetlej téme](evidence/verifier-round2/api26-manual-workout-light.png), [cvik pri 200 % písme](evidence/verifier-round2/api26-manual-exercise-dark-200.png), [jedlo pri 200 % písme](evidence/verifier-round2/api26-manual-meal-dark-200.png) a [priamy návrat na vybraný deň API 36](evidence/verifier-round2/api36-probe-direct-selected-day.png). Nastavenia emulátorov boli obnovené, oba vypnuté a ADB zoznamy prázdne.

## Odchýlky a otvorené kontroly

Žiadna produktová odchýlka. Sandboxové spojenie s Gradle/ADB vyžadovalo povolené opakovanie. Použil sa lokálny JDK17, offline cache a ignorované výstupy; lokálne cesty a nastavenia sa nestali projektovou konfiguráciou. Čiastkové skripty prerušené klávesnicou sú zaznamenané oddelene od konečných úspešných výsledkov.

**NOT_RUN:** TalkBack a fyzický telefón podľa pokynu používateľa. Úplné protokoly MVP vrátane prehľadov a widgetu zostávajú pre neskoršie kroky. PASS kroku 5 nie je finálne prevzatie celého MVP.

Používateľ výslovne povolil lokálny commit až po nezávislom PASS. Do commitu patria iba overené zdroje/testy a tento reportový priečinok. Tajomstvá, local.properties, lokálne SDK/AVD/cache, podpisové súbory a APK doň nepatria. Krok 6 sa nezačína, nič sa neposiela na GitHub.
