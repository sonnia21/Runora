# Runora – EPICS

## 1. Kontext a pravidlá

Všetky epiky patria k iniciatíve [INIT-01](INITIATIVE.md) a vychádzajú z [project.md](project.md), spresneného v [SPEC.md](SPEC.md) a [DESIGN.md](DESIGN.md). Detailné akceptačné kritériá sú v [USER_STORIES.md](USER_STORIES.md); matica konkrétnych testov je v DESIGN.md 10.1. Stav epikov je **pripravené na implementáciu**, všetky sú povinnou súčasťou MVP a zatiaľ nie sú označené ako vykonané.

## 2. EP-01 – Denný plán a časové aktivity

**Cieľ:** Používateľ si vyberie deň, naplánuje aktivity a vidí na jednom mieste úlohy, tréning aj jedlá.

**Rozsah:** Dnešok ako úvodná obrazovka, výber dátumu, chronologický zoznam aktivít, vytvorenie a úprava aktivity, potvrdené vymazanie a prázdny stav.

**Príbehy:** US-01 až US-03.

**Závislosti:** EP-07 pre ukladanie; EP-02 až EP-04 dodávajú obsah ďalších sekcií.

**Dokončenie:** Zvolený deň zobrazuje správny obsah a používateľ vie spravovať jeho aktivity bez duplicitného zadávania do prehľadov.

## 3. EP-02 – Denné úlohy

**Cieľ:** Používateľ vie, čo potrebuje urobiť a čo už splnil.

**Rozsah:** Vytvorenie, úprava a vymazanie úlohy, zmena dátumu, splnenie a opätovné otvorenie. Nesplnené úlohy sa automaticky nepresúvajú.

**Príbehy:** US-04 až US-06.

**Závislosti:** EP-01 pre denný pohľad, EP-07 pre údaje.

**Dokončenie:** Úlohy majú správny dátum a stav, ktorý používateľ môže meniť a ktorý sa zhoduje s prehľadmi a widgetom.

## 4. EP-03 – Gym plán

**Cieľ:** Používateľ si pripraví jednoduchý tréning na konkrétny deň.

**Rozsah:** Jeden voliteľný tréning na deň, názov a poznámka, usporiadané cviky so sériami, opakovaniami a voliteľnou plánovanou hmotnosťou, dokončenie tréningu a jeho vymazanie vrátane cvikov.

**Príbehy:** US-07 až US-09.

**Závislosti:** EP-01 a EP-07.

**Dokončenie:** Používateľ spravuje tréning aj cviky a vidí stav dokončenia pri správnom dni; nemožno vytvoriť druhý tréning na rovnaký deň.

**Mimo rozsahu:** Katalóg cvikov, videá, evidencia jednotlivých sérií a štatistiky výkonu.

## 5. EP-04 – Meal plán

**Cieľ:** Používateľ si dopredu rozvrhne jedlá na deň.

**Rozsah:** Názov jedla, typ, voliteľný čas a poznámka, viac jedál rovnakého typu, úprava a vymazanie.

**Príbehy:** US-10 a US-11.

**Závislosti:** EP-01 a EP-07.

**Dokončenie:** Používateľ spravuje viac jedál za deň a správne počty sa zobrazujú v prehľadoch.

**Mimo rozsahu:** Kalórie, makrá a evidencia skonzumovaného množstva.

## 6. EP-05 – Týždenný a mesačný prehľad

**Cieľ:** Používateľ sa orientuje v plánoch na dlhšie obdobie a rýchlo otvorí vybraný deň.

**Rozsah:** Týždeň pondelok–nedeľa so súhrnmi, mesačný kalendár so značkami kategórií, posun medzi obdobiami a otvorenie dňa.

**Príbehy:** US-12 až US-14.

**Závislosti:** EP-01 až EP-04 a EP-07.

**Dokončenie:** Oba prehľady zodpovedajú uloženým denným údajom vrátane zmien a správne fungujú cez hranice mesiacov a rokov.

## 7. EP-06 – Widget „Dnes“

**Cieľ:** Používateľ si pozrie dnešné úlohy a splní ich priamo z domovskej obrazovky.

**Rozsah:** Pridanie widgetu, dátum, počty úloh, dostupný zoznam nesplnených úloh, otvorenie aplikácie, splnenie úlohy, ručná a periodická obnova, prázdny stav a prispôsobenie veľkosti.

**Príbehy:** US-15 až US-18.

**Závislosti:** EP-02 a EP-07; EP-01 pre otvorenie dňa.

**Dokončenie:** Widget funguje offline nad rovnakými údajmi ako aplikácia, podporuje viac inštancií a pri obnove používa aktuálny dátum.

**Obmedzenie:** Presný čas obnovy na pozadí určuje Android; aktualizácia presne o polnoci sa negarantuje. Samostatné gym, meal a mesačné widgety sú mimo rozsahu.

## 8. EP-07 – Spoľahlivé údaje a spoločné pravidlá

**Cieľ:** Používateľ sa môže spoľahnúť na uloženie údajov a zrozumiteľné reakcie aplikácie.

**Rozsah:** Lokálne ukladanie, offline prevádzka, zachovanie dát po reštarte, validácia, potvrdenie vymazania, chybové stavy a jednotné správanie dátumov.

**Príbehy:** US-19 až US-21; spoločné kritériá platia aj pre ostatné príbehy.

**Závislosti:** Bez funkčných závislostí; realizuje sa od začiatku a overuje spolu s ostatnými epikmi.

**Dokončenie:** Údaje prežijú reštart, neplatné vstupy sa neuložia a zlyhanie zápisu sa nevydáva za úspech.

## 9. Navrhované poradie realizácie

1. Základ EP-07 a denný pohľad EP-01.
2. Úlohy EP-02.
3. Gym EP-03 a meal plán EP-04.
4. Prehľady EP-05.
5. Widget EP-06.
6. Spoločné overenie všetkých príbehov vrátane reštartu, chýb, dátumov a aktualizácie widgetov.

Poradie je návrh implementácie bez odhadu termínov alebo náročnosti.
