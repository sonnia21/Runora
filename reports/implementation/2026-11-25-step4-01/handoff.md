# Krok 4 – Aktivity a úlohy

Krok 4 podľa [DESIGN §12](../../../DESIGN.md) má nezávislý **PASS** pre aktivity a úlohy US-01 až US-06. Denný plán používa skutočnú Room repository. Aktivitu aj úlohu možno vytvoriť, upraviť, presunúť a po potvrdení vymazať; úlohu aj splniť a znovu otvoriť. Editory validujú vstupy, ukladajú výslovne, zachovávajú koncept pri chybe a rekreácii a potvrdzujú zahodenie zmien. Zápisy úloh používajú TaskMutationCoordinator. Ochrany pokrývajú duplicitné uloženie, novšie splnenie a vymazaný záznam.

BASE: `b4524bce99af4656a61e7948a5996453a62607d9`. Finálny kandidát: `step4-v2`, 13 upravených a 11 nových súborov. Úplný diff, obsahy nových súborov a SHA-256 sú v `candidate-2.diff`, `candidate-2-new-files.json` a `candidate-2-manifest.json`. Produktové dokumenty, schéma Room v1 a verejné podpisy PlannerRepository zostali zachované.

Zmena zahŕňa editory a ich ViewModel, navigáciu, akcie denného plánu, koordinátor a injektovateľnú hranicu obnovy widgetov, DI, slovenské resources a regresné testy. Produkčný adaptér zatiaľ zodpovedá stavu bez widgetových inštancií; samotný widget patrí do kroku 7. Funkcie krokov 5–7 neboli pridané.

## Reporty a priebeh

- [Prvá implementácia](implementation-1-2.md), [prvé overenie FAIL](verification-1.md).
- [Oprava](implementation-2-1.md), [finálne nezávislé overenie PASS](verification-2.md).
- [Evidencia pokusov](rounds.md). Fáza1: prerušený pokus1 a dokončený pokus2; fáza2: opravný pokus1; overenia1 a2. Prerušenia limitom účtu pokračovali v tých istých kontextoch a kolách.

Prvý verifier reprodukoval stratu úspešného výsledku po lokálnom timeoute obnovy a následné duplicitné vytvorenie. Oprava odlišuje lokálny timeout od zrušenia volajúceho. Obidve pôvodné sondy aj regresie cez produkčný ViewModel nezávisle prešli. Doplnený bol tiež predpísaný test AC-03 s vytvorením na 20. november 2026 a izoláciou od susedných dní. Pôvodné reporty FAIL a diagnostika zostali zachované.

## Vlastné výsledky finálneho verifiera

| Kontrola | Výsledok |
|---|---|
| Offline build aplikácie a Android test APK | PASS |
| JVM testy | 15/15, nula chýb a preskočení |
| Android/Room/UI API 26 | 40/40, nula chýb a preskočení |
| Android/Room/UI API 36 | 40/40, nula chýb a preskočení |
| Pôvodné testy podľa mien | 8/8 JVM a 32/32 Android na každom API |
| Lint | 0 chýb, 2 existujúce upozornenia |
| Timeoutové sondy koordinátora a editora | PASS, jeden zápis, zachovaný úspech |
| Offline CRUD, splnenie, zahodenie zmien, rotácia | PASS na oboch API |
| Svetlá/tmavá téma, 200 % písmo, čas 24/23:59 | PASS, 18 vizuálne skontrolovaných stavov |

Kópie logov, XML a screenshotov sú v [evidence/verifier-round2](evidence/verifier-round2/). Napríklad [svetlý editor API 26](evidence/verifier-round2/api26-manual-activity-editor-light.png), [tmavý deň API 36 pri 200 % písme](evidence/verifier-round2/api36-manual-day-dark-font200.png) a [otočený editor API 36](evidence/verifier-round2/api36-manual-task-rotated-dark-font200.png). Záznamy obsahujú presné príkazy, verzie a identifikáciu AOSP obrazov. Nastavenia emulátorov boli obnovené a oba boli vypnuté.

## Odchýlky a nevykonané kontroly

Žiadna produktová odchýlka. Čas používa explicitný 24-hodinový vstup. Zámky generovaných výstupov a OneDrive ReparsePoint v cache si vyžiadali ignorované čisté výstupy a samostatnú offline cache; konfigurácia projektu sa tým nezmenila. Sandboxové zlyhania boli opakované s povoleným prístupom, pôvodné logy sú zachované.

**NOT_RUN:** živý TalkBack (na obrazoch chýba) a fyzický telefón (nepripojený). Úplné protokoly pre prehľady, widget, reštart telefónu a finálne prevzatie MVP zostávajú pre neskoršie kroky. PASS kroku 4 neznamená prevzatie celého MVP.

Používateľ povolil lokálny commit až po nezávislom PASS. Doň patria iba skontrolované zdrojové/testovacie súbory a tento reportový priečinok. Tajomstvá, local.properties, lokálne SDK/AVD/cache, APK ani podpisové súbory do commitu nepatria. Krok 5 sa nezačína a nič sa neposiela na vzdialený server.
