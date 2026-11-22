# Runora – MVP Android aplikácie

Tento dokument určuje základný rozsah. Záväzné spresnenia sú v [SPEC.md](SPEC.md), implementačné rozhodnutia D-01 až D-16 a testovacia matica v [DESIGN.md](DESIGN.md). Názov je Runora, dátumy položiek 2026-01-01 až 2100-12-31 a hmotnosť cviku null alebo 0–999,99 kg.

## 1. Problém 

Ľudia, ktorí si plánujú povinnosti, tréningy a jedlá v oddelených nástrojoch, nemajú na jednom mieste prehľad o svojom dni a nadväzujúcich plánoch na týždeň a mesiac.

## 2. Cieľoví používatelia

Primárnou cieľovou skupinou sú jednotlivci s Android telefónom, najmä študenti a pracujúci ľudia, ktorí si chcú jednoducho organizovať každodenné povinnosti, pohyb a stravovanie. Aplikácia je určená na vlastné plánovanie; používateľ si obsah zadáva sám.


## 3. Funkčný rozsah MVP

### Denný plán

- Úvodná obrazovka zobrazí dnešok a umožní vybrať ľubovoľný dátum.
- Používateľ pridá, upraví a vymaže časovú aktivitu s názvom, dátumom, časom začiatku a voliteľnou poznámkou.
- Aktivity sa zobrazujú chronologicky; úlohy, tréning a jedlá majú na tom istom dni vlastné sekcie.
- Denný plán predstavuje spoločný pohľad na údaje, takže ich používateľ nezadáva druhýkrát.

### Denný to-do list

- Každá úloha má názov, dátum, voliteľnú poznámku a stav „nesplnená/splnená“.
- Úlohu možno vytvoriť, upraviť, vymazať, označiť za splnenú a znovu otvoriť.
- Nesplnená úloha zostáva na pôvodnom dni; používateľ ju môže ručne presunúť zmenou dátumu.

### Gym plán na deň

- Na deň možno vytvoriť jeden tréning s názvom a voliteľnou poznámkou.
- Tréning obsahuje usporiadaný zoznam ručne zadaných cvikov: názov, počet sérií, počet opakovaní a voliteľnú plánovanú hmotnosť v kg.
- Cviky možno pridávať, upravovať a mazať; celý tréning možno označiť za dokončený.
- Deň bez tréningu nevyžaduje žiadny záznam.



### Meal plán na deň

- Používateľ ručne pridáva jedlá s názvom, typom (raňajky, obed, večera alebo snack) a voliteľnou poznámkou či časom.
- Jedál môže byť za deň viac vrátane viacerých snackov; možno ich upraviť a vymazať.
- Ide o plán toho, čo chce používateľ jesť; výpočet kalórií ani sledovanie skonzumovaného množstva nie sú súčasťou MVP.

### Týždenný prehľad

- Zobrazí sedem dní od pondelka do nedele a umožní posun medzi týždňami.
- Pri každom dni zobrazí počet aktivít, počet splnených a všetkých úloh, názov tréningu so stavom a počet naplánovaných jedál.
- Výber dňa otvorí jeho detail, kde možno plán priamo upravovať.

### Mesačný prehľad

- Zobrazí kalendár vybraného mesiaca s možnosťou prechádzať medzi mesiacmi.
- Dni s obsahom rozlíši značkami pre aktivity, úlohy, tréning a jedlá.
- Výber dátumu otvorí denný plán; prehľad používa tie isté údaje ako denná a týždenná obrazovka.

### Widget na domovskej obrazovke
- Zobrazí dátum, počet splnených a všetkých dnešných úloh a zoznam nesplnených úloh podľa dostupného priestoru.
- Klepnutie na úlohu otvorí jej detail v aplikácii; klepnutie na hlavičku otvorí dnešný plán.
- Úlohu možno označiť za splnenú priamo vo widgete; zmena sa uloží do spoločnej databázy a prejaví v aplikácii aj ostatných inštanciách widgetu.
- Po zmene údajov sa vyžiada aktualizácia widgetu. Obsah sa obnovuje aj periodicky a ručne tlačidlom obnovenia; pri zmene dňa sa vždy načítajú údaje pre aktuálny dátum. Presný okamih aktualizácie na pozadí závisí od Androidu, preto sa negarantuje prechod presne o polnoci.
- Prázdny deň zobrazí správu „Na dnes nemáš žiadne úlohy“ a odkaz na denný plán.
- Widget funguje offline a prispôsobí množstvo obsahu dostupnej veľkosti.
- Samostatné gym, meal a mesačné widgety a pokročilé prispôsobenie sa odkladajú, aby prvá verzia zostala zvládnuteľná.

### Spoločné pravidlá

- Záznamy sa ukladajú po potvrdení a zostanú zachované po zatvorení aplikácie či reštarte telefónu.
- Názvy nesmú byť prázdne; série a opakovania sú kladné celé čísla a hmotnosť nesmie byť záporná.
- Vymazanie tréningu vymaže aj jeho cviky; vymazanie údajov vyžaduje potvrdenie používateľa.
- Dátumy predstavujú kalendárne dni a časy miestny plán bez automatického prepočtu pri zmene časového pásma.
- Prázdny deň zobrazí výzvu na pridanie obsahu a chyba uloženia sa oznámi používateľovi.

## 4. Non-goals – čo nebude v MVP a prečo

| Mimo rozsahu | Prečo sa odkladá |
| --- | --- |
| Účty, cloudová synchronizácia, export a obnova zálohy | Vyžadujú riešenie identity, prenosu a konfliktov dát; základnú hodnotu možno overiť lokálne. Bez vlastnej zálohy sa negarantuje obnova po odinštalovaní či strate telefónu. |
| Zdieľané plány, chat a spolupráca | MVP overuje osobné plánovanie, nie koordináciu viacerých ľudí. |
| AI generovanie tréningov a jedál | Ručné zadávanie overí potrebu plánovača bez nákladov a zložitosti generovania. |
| Databáza potravín, kalórie, makrá, recepty a nákupné zoznamy | Rozširujú produkt na samostatnú výživovú aplikáciu a vyžadujú ďalšie údaje. |
| Katalóg cvikov, videá, tréningové štatistiky a evidencia jednotlivých sérií | Prvá verzia potrebuje naplánovať tréning; podrobná analýza výkonu je ďalšia etapa. |
| Opakované udalosti, šablóny a automatické presúvanie úloh | Prinášajú pravidlá a výnimky, ktoré nie sú nutné pre ručné plánovanie dátumov. |
| Pripomienky a notifikácie | Odkladajú sa do overenia základného používania; vyžadujú plánovanie upozornení a príslušné oprávnenia. Widget „Dnes“ je súčasťou MVP. |
| Google Calendar, Health Connect, hodinky a iné integrácie | Zvyšujú počet závislostí a rozsah testovania bez nutnosti pre prvú verziu. |
| iOS, web, platby, reklamy a gamifikácia | Neslúžia prvému overeniu hlavnej hodnoty na Androide. |

## 5. Technologický stack

Nasledujúce technológie sú návrhom realizácie, nie dodatočnými používateľskými požiadavkami.

| Oblasť | Technológia | Účel |
| --- | --- | --- |
| Jazyk a platforma | Kotlin, natívny Android | Jedna aplikácia pre zvolenú platformu. |
| Používateľské rozhranie | Jetpack Compose, Material 3 | Denné obrazovky, formuláre a kalendárne prehľady; Compose odporúča oficiálna dokumentácia Androidu [1]. |
| Stav a architektúra | ViewModel, Kotlin Coroutines a Flow, repository vrstva | Oddelenie zobrazenia od dát, asynchrónne operácie a aktualizácia prehľadov [1]. |
| Lokálne dáta | Room nad SQLite | Uloženie plánov a vzťahov medzi tréningom a cvikmi; Room poskytuje aj podporu migrácií databázy [2]. |
| Malé nastavenia | Preferences DataStore | Napríklad zvolený vzhľad; hlavné záznamy patria do Room, nie do DataStore [3]. |
| Widget | Jetpack Glance, Android AppWidget, WorkManager | Widget „Dnes“, interakcie a periodická obnova; Glance používa vlastné komponenty pre widgety [4]. |
| Navigácia | AndroidX Navigation pre Compose | Prechod medzi dňom, týždňom, mesiacom a formulármi. |
| Dátumy a časy | java.time (LocalDate, LocalTime) | Výber dátumu, hranice týždňov a mesiacov. |
| Vývoj a zostavenie | Android Studio, Android SDK, Gradle s Kotlin DSL, Git | Vývoj, zostavenie a správa verzií. |
| Overovanie | JUnit, Room testy, Compose UI testy, emulátor a fyzický telefón | Kontrola dátumov, ukladania a hlavných používateľských postupov. |

Začať s jedným aplikačným modulom a jednoduchým odovzdávaním závislostí cez konštruktory. Backend, server, Firebase ani sieťová knižnica nie sú pre tento rozsah potrebné. Pri založení projektu zvoliť vzájomne kompatibilné stabilné verzie nástrojov a knižníc a uložiť ich do konfigurácie projektu.

Základné údaje: denná aktivita, úloha, tréning, cvik patriaci tréningu a jedlo. Každý záznam má stabilný identifikátor a priradenie k dátumu, priamo alebo cez tréning. Týždenný a mesačný prehľad sa počítajú z týchto dát; samostatné kópie plánov sa neukladajú.



