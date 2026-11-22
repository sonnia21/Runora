# Runora – DESIGN pre LLM implementáciu

## 1. Zadanie pre implementujúce LLM

Vytvor kompletnú natívnu Android aplikáciu **Runora**: používateľské rozhranie, lokálnu databázu, všetky používateľské postupy, funkčný widget, automatizované testy a postup zostavenia. Výsledkom má byť spustiteľný projekt, nie iba obrazovky s dátami v pamäti.

Tento dokument je záväzný implementačný kontrakt pre MVP. [SPEC.md](SPEC.md) opisuje správanie, [USER_STORIES.md](USER_STORIES.md) príbehy a [project.md](project.md) základný rozsah. [EPICS.md](EPICS.md) a [INITIATIVE.md](INITIATIVE.md) vysvetľujú členenie a cieľ. Poradie autority: novší výslovný pokyn používateľa → rozhodnutia D-01 až D-16 v tomto dokumente → SPEC.md pre správanie a DESIGN.md pre technickú realizáciu → používateľské príbehy → pôvodný všeobecný opis. Dokumenty sa musia udržiavať zosúladené.

**MUSÍ** označuje podmienku prevzatia. **MAL BY** označuje odporúčanie, od ktorého sa možno odchýliť iba so zapísaným dôvodom. Neoznačené implementačné pravidlá tohto dokumentu majú význam MUSÍ. Prevádzkové obmedzenie Androidu sa nesmie premeniť na sľub, ktorý platforma nevie splniť.

### 1.1. Potvrdené rozhodnutia

- Názov aplikácie: **Runora**.
- Implementovať celú aplikáciu vrátane testov a widgetu.
- Moderný dizajn s atmosférou fantasy knihy.
- Povolené dátumy položiek: **1. 1. 2026 – 31. 12. 2100 vrátane**.
- Hmotnosť cviku: nezadaná alebo **0–999,99 kg vrátane**, najviac dve desatinné miesta.

### 1.2. Implementačný základ a hranice

Použi jednoduchý natívny stack a fantasy denník rozpracované nižšie. Po požiadavke na dopracovanie dokumentov na implementačnú úroveň sú nižšie uvedené voľby uzavretým základom MVP. Nežiadaj LLM, aby si znovu vyberalo medzi alternatívami. Ide o prijaté rozhodnutia dokumentu; neznamená to, že používateľ osobitne navrhol každú technickú hodnotu. Neoverenou hypotézou zostáva užitočnosť produktu pre cieľovú skupinu, nie správanie implementácie.

- Kód a identifikátory píš po anglicky, používateľské texty po slovensky do resources.
- Nepouži backend, registráciu, synchronizáciu ani analytické odosielanie obsahu.
- Fantasy je výtvarný jazyk. Nepridávaj XP, odmeny, levely ani herné úlohy.
- Nevynechaj widget, prázdne/chybové stavy, potvrdenia ani testy.
- Produkčné údaje sú na začiatku prázdne. Ukážkové dáta patria iba do náhľadov a testov.
- Po každom kroku over zostavenie a relevantné správanie. Nevykonané testy nikdy nevydávaj za úspešné.

### 1.3. Register uzavretých rozhodnutí

| ID | Otázka | Záväzné rozhodnutie |
| --- | --- | --- |
| D-01 | Identita a platforma | Runora, com.runora.app pre lokálne MVP, Android od API 26, jeden app modul a jedna Activity. |
| D-02 | Používatelia a dáta | Jedna osoba, jeden telefón, bez registrácie; Room je jediný zdroj plánov, plná offline funkčnosť. |
| D-03 | Čo tvorí týždeň/mesiac | Odvodené pohľady na dátované položky, bez samostatných cieľov a kópií plánov. |
| D-04 | Rozsah dátumov | 2026-01-01 až 2100-12-31 vrátane; čas v miestnych minútach, žiadny UTC prepočet plánu. |
| D-05 | Limity vstupov | Názov 1–120 Unicode code points po trim, poznámka do 2000, série/opakovania 1–999, hmotnosť null alebo 0–999,99 kg. |
| D-06 | Dokončenie | Úlohu aj tréning možno splniť a znovu otvoriť; explicitné nastavenie stavu, nie slepý toggle. |
| D-07 | Tréning | Najviac jeden/deň, cviky s meniteľným poradím; vymazanie tréningu odstráni cviky transakčne. Dátum tréningu sa po vytvorení nemení. |
| D-08 | Ukladanie | Polia formulára až po Uložiť, potvrdenie zahodenia draftu a každého vymazania. Stav a poradie sú samostatné okamžité akcie. |
| D-09 | Navigácia | Deň/Týždeň/Mesiac; prvé obdobie podľa zvoleného dňa, návrat zachová prehľad. Jedlá sa upravujú v pôvodnom dni. |
| D-10 | Radenie | Presne podľa sekcie 7.2; žiadny automatický presun nesplnených úloh. |
| D-11 | Téma | Systémové svetlo/tma, pevné smaragdovo-pergamenové tokeny, knižné nadpisy, lokálna grafika, bez dynamických farieb a gamifikácie. |
| D-12 | Widget | Iba Dnes s úlohami, veľkosti 180×180 a 300×240 dp, najviac 1/3 úlohy podľa veľkosti, explicitné splnenie. |
| D-13 | Obnova widgetu | Po zmene úlohy, ručne a jeden periodický job po 30 minútach; bez presnej polnočnej garancie. |
| D-14 | Testovacie prostredie | Povinné emulátory API 26 a API 36, 360×800 dp, launcher AOSP/Quickstep podľa systému; navyše jeden fyzický Android telefón pre widget. |
| D-15 | Zálohy a distribúcia | Bez vlastnej obnovy/cloudovej zálohy dát; odovzdáva sa zdroj, testy, README a debug APK, nie publikovanie v obchode. |
| D-16 | Implementačné rozhranie | Úplné repository kontrakty v sekcii 8.1; žiadne HTTP API. AC-01 až AC-28 sa overujú cez maticu v sekcii 10.1. |

Termín, rozpočet, počet účastníkov pilotu a zariadenia budúcich reálnych používateľov nie sú blokujúce implementačné rozhodnutia a tento dokument ich nevymýšľa. Ak chýba dostupné testovacie zariadenie, implementácia pokračuje, príslušné prevzatie zostáva nevykonané.

## 2. Čo je Runora a ako sa používa

Runora je osobný plánovač pre človeka s Android telefónom. Spája časové aktivity, denné úlohy, jeden tréning na deň a jedlá do jedného plánu. Umožňuje plánovať budúce dni, prezerať týždeň/mesiac a splniť dnešné úlohy cez widget na ploche.

Jedna osoba používa aplikáciu na jednom telefóne bez registrácie a bez internetu. Údaje sú lokálne; zdieľanie, synchronizácia ani garantovaná obnova pri strate telefónu neexistujú.

Typický postup: otvoriť dnešok → pridať aktivitu a úlohu → naplánovať tréning a jedlá → pozrieť týždeň → priebežne označovať úlohy za splnené. Údaje sa zadávajú iba raz; všetky obrazovky a widget čítajú spoločnú databázu.

## 3. Technológie a ich úloha

| Technológia | Vysvetlenie | Použitie v Runore |
| --- | --- | --- |
| Kotlin | Jazyk pre natívny Android. | Aplikačný kód a pravidlá. |
| Jetpack Compose | UI funkcie vykresľované podľa aktuálneho stavu. | Obrazovky, formuláre a kalendár. |
| Material 3 | Hotové UI komponenty a pravidlá. | Vstupy, tlačidlá, dialógy a navigácia s témou Runora. |
| ViewModel a StateFlow | Správa stavu nezávislá od prekreslenia obrazovky. | Vybraný deň, údaje, formuláre a priebeh zápisu. |
| Coroutines a Flow | Asynchrónne operácie a prúdy údajov. | Databáza bez blokovania UI a obnovované prehľady. |
| Room nad SQLite | Typovaná lokálna relačná databáza. | Trvalé položky, transakcie a väzba tréning–cviky. |
| KSP | Generovanie kódu pri zostavení. | Implementácie Room DAO z anotácií. |
| Navigation Compose | Riadenie obrazoviek a zásobníka návratu. | Deň/týždeň/mesiac, editory a otvorenie z widgetu. |
| Glance AppWidget | UI pre widget hostovaný launcherom. | Widget Dnes; má komponenty odlišné od Compose UI. |
| WorkManager | Odložená/periodická práca riadená Androidom. | Obnova widgetov a opakovanie dočasnej chyby. |
| java.time | Kalendárne dátumy a miestne časy. | Deň, týždeň, mesiac a dnešok bez posunu uložených plánov. |
| JUnit, AndroidX Test, Compose Test | Testovanie pravidiel a rozhrania. | Jednotkové, databázové, integračné a UI testy. |
| Gradle Kotlin DSL | Konfigurácia zostavenia. | Reprodukovateľný build, testy a debug APK. |

Oddelenie UI, ViewModel a repository vychádza z [odporúčaní Androidu](https://developer.android.com/topic/architecture/recommendations). Odlišnosti widgetových komponentov opisuje [vytvorenie Glance widgetu](https://developer.android.com/develop/ui/compose/glance/create-app-widget).

### 3.1. Východiskové verzie a kompatibilita

Použi tento pevný konzervatívny základ zo stabilných vydaní. Nie je to tvrdenie o najnovších verziách ani o už vykonanom zostavení. Spoločnú kompatibilitu musí implementujúce LLM potvrdiť buildom v prvom kroku. Nepoužívaj dynamické verzie ani alpha/beta. Overenie zostavením je povinná kontrola, nie otvorený výber technologického stacku.

| Položka | Verzia / nastavenie |
| --- | --- |
| JDK a Java/Kotlin JVM target | 17 |
| Gradle wrapper | 8.13 |
| Android Gradle Plugin | 8.11.1 |
| Kotlin Android a Compose compiler plugin | 2.2.21, rovnaká verzia |
| KSP plugin | 2.2.21-2.0.4 |
| minSdk | 26, Android 8.0 |
| compileSdk / targetSdk | 36 / 36; základ pre MVP, nie prísľub aktuálnych podmienok publikovania |
| Compose BOM | 2025.08.00, rovnaký v implementation aj androidTestImplementation |
| Core KTX | 1.16.0 |
| Activity Compose | 1.10.1 |
| Lifecycle runtime-compose, viewmodel-compose, viewmodel-savedstate | 2.9.4 |
| Navigation Compose | 2.9.5 |
| Room runtime, ktx, compiler, testing a Room Gradle plugin | 2.8.2 |
| Coroutines Android a Coroutines Test | 1.10.2 |
| Glance appwidget a glance-material3 | 1.1.1 |
| WorkManager runtime-ktx a work-testing | 2.10.3 |
| JUnit | 4.13.2 |
| AndroidX Test runner / core-ktx | 1.7.0 / 1.7.0 |
| AndroidX Test ext:junit-ktx / Espresso core | 1.3.0 / 3.7.0 |

BOM riadi `ui`, `foundation`, `material3`, `ui-tooling-preview`, `ui-test-junit4`, `ui-tooling` a `ui-test-manifest`. BOM neriadi Kotlin, Compose compiler, Room, Navigation ani Glance. Pri Kotlin 2.x použi plugin `org.jetbrains.kotlin.plugin.compose`, nie staré `kotlinCompilerExtensionVersion` [dokumentácia compiler pluginu](https://developer.android.com/jetpack/androidx/releases/compose-kotlin).

Verzie ulož do `gradle/libs.versions.toml`. Repozitáre: `google()`, `mavenCentral()`, pre pluginy aj `gradlePluginPortal()`. Pri preukázanej nekompatibilite oprav iba nevyhnutný kompatibilný súbor verzií, zapíš dôvod do README a zopakuj zostavenie; nezvyšuj minSdk bez súhlasu používateľa. DataStore nezavádzaj bez skutočne ukladaného nastavenia: vzhľad sleduje systém a obrazovka nastavení nie je potrebná.

## 4. Projekt, súbory a konfigurácia

Vytvor jeden modul `app` v koreňovom priečinku vedľa dokumentov. Dokumenty zachovaj. Technický lokálny identifikátor je `com.runora.app` (nie rezervovaná identita v obchode), názov projektu a `app_name` sú Runora. Použi jednu Activity.

```text
settings.gradle.kts
build.gradle.kts
gradle.properties
gradle/libs.versions.toml
gradle/wrapper/gradle-wrapper.properties
gradle/wrapper/gradle-wrapper.jar
gradlew
gradlew.bat
README.md
app/
  build.gradle.kts
  schemas/                            # export Room schémy v1
  src/main/
    AndroidManifest.xml
    java/com/runora/app/
      RunoraApplication.kt
      MainActivity.kt
      di/AppContainer.kt
      coordination/TaskMutationCoordinator.kt # task zápis a následná obnova widgetov
      model/                          # modely, DaySnapshot, DaySummary
      domain/                         # InputValidator, DateRules, WeightParser, AppClock
      data/local/                     # RunoraDatabase, entity/, dao/, mappers/
      data/repository/                # PlannerRepository, RoomPlannerRepository
      ui/navigation/                  # RunoraNavHost, Routes, NavigationState
      ui/theme/                       # Color, Type, Shape, RunoraTheme
      ui/components/                  # DateHeader, SectionCard, empty/error, dialógy
      ui/day/                         # DayScreen, DayViewModel
      ui/week/                        # WeekScreen, WeekViewModel
      ui/month/                       # MonthScreen, MonthViewModel
      ui/editor/                      # päť editorov a ich ViewModels
      ui/info/                        # InfoScreen
      widget/                         # TodayWidget, TodayWidgetReceiver, WidgetActions,
                                      # WidgetUpdater, WidgetRefreshWorker, WidgetScheduler
    res/values/                       # strings, farby widgetu, systémová téma
    res/values-night/                 # tmavé resources
    res/drawable/                     # ornament, ikony, preview widgetu
    res/mipmap-anydpi-v26/            # adaptívna launcher ikona
    res/xml/                         # today_widget_info, backup_rules, data_extraction_rules
  src/test/java/com/runora/app/       # pravidlá, fake repository, ViewModel testy
  src/androidTest/java/com/runora/app/ # Room, Compose, widgetové/work testy
```

Zapni Compose a KSP, nastav `AndroidJUnitRunner` a export Room schém do `app/schemas`. Dodať skutočný Gradle wrapper vrátane JAR, nie textový placeholder. `local.properties`, lokálne SDK cesty a podpisové kľúče neukladaj do verzovaného projektu.

Manifest: RunoraApplication, exportovaná launcher MainActivity, widget receiver a metadáta `APPWIDGET_UPDATE`. Widget receiver explicitne neexportovať; kliknutia smerujú explicitným Intentom do vlastnej Activity. Nepridávaj oprávnenia INTERNET, kalendár, poloha ani notifikácie.

Vypni zálohu aplikačných dát a nastav pravidlá bez zahrnutia databázy do cloudovej zálohy a prenosu zariadenia pre podporované API; reálne správanie over. Vlastný export/obnova neexistujú. Databáza je v súkromnom úložisku aplikácie, bez vlastného šifrovania; lokálne uloženie nevydávaj za vlastné šifrovanie. Obsah plánov neloguj.

## 5. Vizuálny systém: moderný fantasy denník

### 5.1. Atmosféra

Runora pripomína osobný zápisník z fantasy knihy: pergamen, atrament, smaragd a tlmené zlato. Zachovaj moderné, čisté formuláre. Názvy funkcií sú Aktivity, Úlohy, Tréning, Jedlá; nepremenúvaj ich na herné mechaniky.

Tému určuje systém. Vypni dynamické farby podľa tapety. Nepoužívaj hlučnú textúru pod textom, gotické písmo v odsekoch, herný HUD ani celoplošné ilustrácie. Fonty, ornamenty a ikony sú lokálne; žiadne sťahovanie za behu.

### 5.2. Farebné tokeny

| Token | Svetlá téma | Tmavá téma | Účel |
| --- | --- | --- | --- |
| background | #F5EFDF | #111C1A | Pergamen / nočný atrament. |
| surface | #FFF9ED | #1B2A26 | Karty a formuláre. |
| surfaceVariant | #EAE2CE | #2A3B34 | Odlíšené plochy. |
| onSurface | #232C27 | #F1EAD8 | Hlavný text. |
| onSurfaceVariant | #4E5C52 | #C1CDBF | Vedľajší text. |
| primary | #245C46 | #A6D7B6 | Hlavné akcie. |
| onPrimary | #FFFFFF | #103527 | Text primárnych akcií. |
| secondary | #725521 | #D8BC78 | Zlaté akcenty a ornament. |
| onSecondary | #FFFFFF | #352807 | Text na sekundárnej ploche. |
| outline | #777F70 | #8C9B8C | Hranice vstupov a ikon. |
| error | #B3261E | #FFB4AB | Chyba/deštruktívna akcia. |

Ostatné Material role odvoď explicitne v `Color.kt` s čitateľnými pármi; nenechávaj predvolenú fialovú tému. Zlato slúži najmä ako dekorácia. Over kontrast aspoň 4,5:1 pre bežný text, 3:1 pre veľký text a významové ikony/hranice; nevyhovujúci pár oprav a zdokumentuj.

### 5.3. Typografia, rozmery a grafika

- Runora a hlavné nadpisy: systémový lokálny `FontFamily.Serif`; zvyšok `FontFamily.SansSerif`. Over slovenskú diakritiku.
- Veľkosť/výška riadku: značka 30/36 sp, názov obrazovky 24/30, sekcia 20/26, telo 16/24, pomocný text 14/20, štítok 12/16.
- Základná mriežka 4 dp; bočný okraj 16 dp, medzi kartami 12 dp, vnútorný okraj 16 dp.
- Karty: polomer 20 dp, jemný 1 dp okraj, minimálny tieň. Vstupy/tlačidlá: polomer 12 dp. Dotykové ciele aspoň 48 × 48 dp.
- Ornament pod značkou: tenká linka s kosoštvorcom, dekorácia bez accessibility popisu.
- Ikona: zlatá otvorená kniha s kosoštvorcovou hviezdou na smaragdovom podklade; lokálna vektorová a adaptívna verzia.
- Ikony kategórií: hodiny, zoznam, činka, príbor. Navigácia: slnko, riadky kalendára, kalendár.
- Prechody 150–200 ms, žiadna nekonečná dekoratívna animácia. Ovládanie nesmie závisieť od animácie.

## 6. Navigácia, obrazovky a správanie

### 6.1. Navigačný kontrakt

Spodná navigácia: Deň, Týždeň, Mesiac. V editoroch a Informáciách je skrytá. Oddelene uchovávaj `selectedDate`, `visibleWeekStart` a `visibleMonth`, aby návrat z detailu nemenil prehľad.

Navigation Compose používa primitívne argumenty, nie databázové objekty. Interné trasy:

```text
day/{epochDay}
week/{weekStartEpochDay}
month/{year}/{month}
activity/new/{epochDay}      activity/edit/{id}
task/new/{epochDay}          task/edit/{id}
workout/new/{epochDay}       workout/edit/{id}
exercise/new/{workoutId}     exercise/edit/{id}
meal/new/{epochDay}          meal/edit/{id}
info
```

Validuj argumenty pred dotazom. Nový bežný štart otvorí dnešok; obnovenie relácie môže obnoviť zásobník. Widgetový cieľ má prednosť a spracuje sa aj v `onNewIntent`. Po spracovaní spotrebuj jednorazový cieľ, aby rotácia neopakovala navigáciu. Späť z widgetového detailu vedie na dnešok, nie na prázdnu aplikáciu.

Prvý vstup do týždňa/mesiaca použije obdobie zvoleného dňa. Výber dňa aktualizuje selectedDate. Návrat do prehľadu zachová pôvodné obdobie. Dnes vráti aktuálny pohľad na súčasný deň/obdobie.

Ak je systémový deň mimo intervalu 2026–2100, aplikácia zobrazí vysvetlenie a najbližší platný deň; widget zobrazí informáciu o nepodporovanom dátume bez splnenia úloh. Položky mimo intervalu nevytváraj.

### 6.2. Denný plán

```text
Runora                              ⋮
       ───────── ◇ ─────────
‹       Štvrtok 19. 11. 2026        ›
                 Dnes
┌ Aktivity                       + ┐
│ 09:00  Práca na projekte         │
└─────────────────────────────────┘
┌ Úlohy                   1 z 2  + ┐
│ ☐ Pripraviť prezentáciu         │
│ ☑ Nakúpiť                       │
└─────────────────────────────────┘
┌ Tréning                         ┐
│ Horná časť tela · Nedokončený    │
└─────────────────────────────────┘
┌ Jedlá                          +┐
│ Obed · Ryža so zeleninou        │
└─────────────────────────────────┘
       Deň    Týždeň    Mesiac
```

Schéma má iba náhľadové údaje. Obsah je zvisle posúvateľný a rešpektuje systémové okraje. Každá sekcia má ikonu, nadpis a pomenovanú akciu pridania. Pri existujúcom tréningu ponúkni jeho otvorenie, nie druhý tréning.

Aktivita ukazuje čas/názov, úloha checkbox/názov, jedlo typ/názov a zadaný čas, tréning názov/stav. Kliknutie na názov otvorí editor. Checkbox úlohy nastaví stav bez otvorenia editora; počas zápisu je pre dané ID neaktívny. Splnenie je oznámené aj sémanticky, nie iba farbou alebo prečiarknutím.

### 6.3. Editory a potvrdenia

Všetky editory: hlavička, návrat, polia, Uložiť; pri existujúcej položke samostatné Vymazať. Uložiť je počas zápisu neaktívne. Zavri editor až po potvrdení zápisu databázou. Pri chybe ponechaj vstup a umožni opakovanie. Draft sa zachová pri rotácii, nie je garantovaný po reštarte telefónu.

| Editor | Polia a pravidlá |
| --- | --- |
| Aktivita | Názov*, dátum*, čas začiatku*, poznámka. Všetky polia editovateľné. |
| Úloha | Názov*, dátum*, poznámka. Pri úprave samostatná akcia Splniť/Znovu otvoriť; uloženie textu stav neprepíše. |
| Tréning | Názov*, dátum dňa na čítanie, poznámka. Najskôr uložiť hlavičku, potom spravovať cviky. |
| Cvik | Názov*, série*, opakovania*, voliteľná hmotnosť v kg. Dátum zdedený z tréningu. |
| Jedlo | Názov*, typ*, voliteľný čas/poznámka; dátum dňa na čítanie. |

Hviezdička znamená povinné pole. Nezadávaj falošný predvolený obsah; nová aktivita potrebuje výber času. Použi kalendárny a 24-hodinový časový picker. Prázdne voliteľné polia sú null. Hmotnosť prijíma čiarku alebo bodku, nie oddeľovače tisícov, exponent, NaN ani nekonečno.

Validácia ukáže chybu pri konkrétnom poli aj slovne a zameria prvé chybné pole. Pri odchode zo zmeneného draftu dialóg: Pokračovať v úprave/Zahodiť. Pri každom vymazaní Zrušiť/Vymazať. Tréningový dialóg: „Vymazať tréning aj všetky jeho cviky?“.

### 6.4. Tréning a cviky

Uložený tréning ukazuje stav, hlavičku a usporiadaný zoznam cvikov. Prázdny tréning je platný. Cvik napríklad: „3 série × 10 opakovaní · 25,5 kg“. Pri null hmotnosti ju neuvádzaj. Jedna hodnota opakovaní/hmotnosti platí pre všetky plánované série.

Poradie meň akciami Posunúť vyššie/nižšie; neplatný posun na začiatku/konci je zakázaný. Zmenu ulož v transakcii. Pred otvorením cviku pri neuloženej úprave hlavičky tréningu vyžaduj uloženie alebo výslovné zahodenie; neukladaj potichu. Dokončenie/znovuotvorenie tréningu je samostatná akcia. Presun tréningu na iný dátum sa nepridáva.

### 6.5. Týždeň a mesiac

Týždeň: sedem kariet pondelok–nedeľa. Každá má dátum, počet aktivít, splnené/všetky úlohy, názov/stav tréningu alebo Bez tréningu a počet jedál. Prázdny deň má nuly; celá karta otvára deň.

Mesiac: sedem stĺpcov Po–Ne, potrebné riadky, mesiac/rok a šípky. Dátum má značky kategórií A/Ú/T/J s legendou; farba nie je jediný nositeľ významu. Dnešok má obrys, vybraný deň vyplnené pozadie. Pri zhode zachovaj obidve informácie v sémantike.

Bunka má slovný opis napríklad „19. november, 2 úlohy, 1 splnená, tréning naplánovaný“. Značky nie sú samostatné dotykové ciele. Zachovaj dotykové ciele 48 dp; na úzkom displeji umožni horizontálne posunutie kalendára, ak sa inak nezmestí, bez prekrývania buniek. Súhrny nie sú editovateľné, dni mimo rozsahu sú neaktívne.

### 6.6. Widget, informácie a povinné stavy

Widget používa rovnakú paletu, jednoduchší ornament a systémové čitateľné písmo. Hlavička: Runora, dátum, Obnoviť; potom počty, nesplnené úlohy a Otvoriť plán. Názov a splnenie úlohy sú oddelené ciele.

Informácie sú z ponuky hlavičky: názov/verzia, offline fungovanie, lokálne uloženie a veta „Po odinštalovaní aplikácie alebo strate telefónu nemusí byť možné údaje obnoviť.“.

| Stav | Text a reakcia |
| --- | --- |
| Načítavanie | Indikátor bez falošných nulových súhrnov. |
| Prázdny deň | „Tento deň ešte nemá plán.“ + pridanie v sekciách. |
| Prázdna sekcia | „Zatiaľ žiadne úlohy/aktivity/jedlá.“; „Na tento deň nemáš tréning.“ |
| Nula úloh vo widgete | „Na dnes nemáš žiadne úlohy.“ |
| Všetky splnené | „Všetky dnešné úlohy sú hotové.“ + správne počty. |
| Chyba čítania | „Údaje sa nepodarilo načítať.“ + Skúsiť znova. |
| Chyba zápisu | „Zmenu sa nepodarilo uložiť.“ + zachovaný draft/stav. |
| Nedostupný záznam | „Táto položka už nie je dostupná.“ + návrat na deň. |
| Druhý tréning | „Na tento deň už tréning existuje.“ + Otvoriť tréning. |

Texty sú v `strings.xml` s množnými číslami podľa potreby. Pri zväčšenom písme neschovávaj hlavné akcie a nepoužívaj pevné výšky textových kariet.

## 7. Dátový model a pravidlá

### 7.1. Schéma

Databáza `runora.db`, verzia 1, export schémy zapnutý. Každá entita má `id: String` (UUID primárny kľúč) a `createdAt: Long` (UTC milisekundy iba na stabilné radenie). Plánované dátumy/časy nie sú UTC udalosti.

| Tabuľka / model | Ostatné stĺpce | Integrita |
| --- | --- | --- |
| activities / ActivityItem | dateEpochDay: Long, startMinute: Int, title: String, note: String? | Index dátumu, čas 0–1439. |
| tasks / TaskItem | dateEpochDay: Long, title: String, note: String?, isCompleted: Boolean | Index dátumu, nový stav false. |
| workouts / Workout | dateEpochDay: Long, title: String, note: String?, isCompleted: Boolean | UNIQUE dátum, nový stav false. |
| exercises / Exercise | workoutId: String, title: String, sets: Int, reps: Int, weightHundredthsKg: Int?, position: Int | FK Workout s ON DELETE CASCADE, index workoutId, pozícia od 0. |
| meals / Meal | dateEpochDay: Long, title: String, type: String, minute: Int?, note: String? | Index dátumu, stabilné kódy BREAKFAST/LUNCH/DINNER/SNACK. |

Hmotnosť ukladaj v celých stotinách kg, interval 0–99 999. Napríklad 25,50 kg → 2550, 999,99 kg → 99999; null sa líši od 0. Parsuj cez BigDecimal a presný celočíselný prevod, nie Float/Double ani zaokrúhlenie tretieho desatinného miesta.

Cvik dedí dátum z tréningu. Nevytváraj tabuľky dňa, týždňa ani mesiaca. Entity a prezentačné modely oddeľ mappermi. Výstupné doménové typy sú záväzne definované v sekcii 8.1.2; Room používa stĺpce z tabuľky vyššie.

```mermaid
erDiagram
    WORKOUT ||--o{ EXERCISE : obsahuje
    ACTIVITY {
        string id PK
        long dateEpochDay
    }
    TASK {
        string id PK
        long dateEpochDay
        boolean isCompleted
    }
    WORKOUT {
        string id PK
        long dateEpochDay UK
    }
    EXERCISE {
        string id PK
        string workoutId FK
        int position
    }
    MEAL {
        string id PK
        long dateEpochDay
    }
```

Room entity deklarácie MUSIA mať `@PrimaryKey` pre id, `@Index("dateEpochDay")` pre dátované tabuľky, `@Index(value = ["dateEpochDay"], unique = true)` pre workouts a `ForeignKey(... onDelete = CASCADE)` plus index workoutId pre exercises. Iné povinné stĺpce sú NOT NULL; nullable sú výhradne polia s otáznikom. Databázový UNIQUE a FK sú posledná ochrana pri súbehu; nesmú byť nahradené iba kontrolou na obrazovke. Hodnotové limity vynucuje spoločný validator pred každým zápisom repository.

### 7.2. Validácia a zoradenie

Spoločný InputValidator používa UI aj repository:

- Názov po trim: 1–120 Unicode code points; poznámka najviac 2 000. UI aj úložisko počítajú znaky rovnako aj pri emoji.
- Dátum: 2026-01-01 až 2100-12-31 vrátane.
- Čas: 0–1439 minút; null iba tam, kde je voliteľný.
- Série a opakovania: celé čísla 1–999.
- Hmotnosť: null alebo 0–999,99 kg, najviac dve desatinné miesta. Odmietni záporné čísla, 1000 aj 999,999.
- Neplatný vstup odmietni s chybou; netransformuj ho potichu na nulu či najbližšiu hranicu.

Poradie: aktivity startMinute/createdAt/id; úlohy nesplnené pred splnenými, potom createdAt/id; cviky position/id; jedlá podľa typu raňajky/obed/večera/snack, v skupine zadaný čas pred null, potom čas/createdAt/id.

### 7.3. Čas, súhrny a konzistencia

AppClock poskytuje `today(): LocalDate` a `nowMillis(): Long`. Produkcia používa aktuálne systémové pásmo pri každom vyhodnotení, testy nastaviteľný clock. Nezachyť pásmo napevno pri štarte procesu.

Uložený LocalDate/LocalTime sa po zmene pásma neposúva. Týždeň začína pondelkom. Dotazy používajú začiatok vrátane/koniec bez neho; 2101-01-01 môže byť interná horná hranica dotazu, nikdy vytvoriteľná položka.

Súhrny kategórií agreguj oddelene alebo korelovanými poddotazmi; join aktivít × úloh × jedál nesmie násobiť výsledky. Čítaj konzistentný snapshot v Room transakcii. Sleduj invalidáciu tabuliek a po nej načítaj nový transakčný snapshot; samotné combine štyroch nezávislých query Flow negarantuje spoločný snímok. Prázdne dni doplní prezentačná vrstva.

### 7.4. Zápisy, súbeh a trvácnosť

- Nové záznamy insertuj, existujúce upravuj UPDATE podľa ID a kontroluj počet riadkov. Nepouži upsert, ktorý vzkriesi vymazanú položku.
- UNIQUE tréningu vynúti databáza aj formulár; konflikt prelož na používateľskú správu.
- Textové polia a stav zapisuj oddelene. Uloženie staršieho editora nesmie zrušiť novší stav splnenia z widgetu.
- Stav nastavuj explicitne na true/false, nie slepým toggle. Pri súbežných zápisoch rovnakého poľa vyhrá posledný úspešný zápis.
- Poradie cvikov uprav transakčne a udrž súvislé pozície 0 až n−1. Kaskádové vymazanie tréningu je jedna transakcia.
- Databáza nesmie pracovať na hlavnom vlákne. Úspech hlás až po potvrdení zápisu.
- Nepouži `fallbackToDestructiveMigration`. Ďalšia verzia schémy vyžaduje migráciu a test; v prvej verzii testuj schému v1 a otvorenie existujúcej DB, nevymýšľaj migráciu v0→v1.

## 8. Architektúra, repository a UI stav

```mermaid
flowchart LR
    UI[Compose obrazovky] --> VM[ViewModel]
    VM --> R[PlannerRepository]
    R --> DB[(Room databáza)]
    A[Glance akcie] --> R
    W[WidgetUpdater a worker] --> R
    VM --> U[WidgetUpdater po zmene úloh]
    A --> U
    U --> G[Widgety]
```

Room je autoritatívny zdroj. UI nevolá DAO. Repository zabezpečuje pravidlá a zápisy, ViewModel stav a koordináciu, WidgetUpdater číta repository. Repository nevolá WidgetUpdater: žiadna kruhová závislosť.

AppContainer vlastní jednu DB, repository, clock, WidgetUpdater a továrne ViewModel. Závislosti odovzdávaj konštruktormi; Hilt nepridávaj. Repository rozhranie nesmie vyžadovať Android Context.

### 8.1. Kontrakty operácií

Ide o lokálne aplikačné rozhranie, ktoré nahrádza HTTP API zo vzoru webovej aplikácie. UI aj widget používajú rovnaké rozhranie. Nasledujúce podpisy, polia a výsledky implementuj celé; komentár „doplň CRUD podľa potreby“ nie je súčasť kontraktu.

#### 8.1.1. Vstupy a význam aktualizácie

```kotlin
data class ActivityInput(
    val title: String, val date: LocalDate, val startTime: LocalTime, val note: String?
)
data class TaskInput(val title: String, val date: LocalDate, val note: String?)
data class WorkoutCreateInput(val title: String, val date: LocalDate, val note: String?)
data class WorkoutDetailsInput(val title: String, val note: String?)
data class ExerciseInput(
    val title: String, val sets: Int, val reps: Int, val weightHundredthsKg: Int?
)
data class MealCreateInput(
    val title: String, val date: LocalDate, val type: MealType,
    val time: LocalTime?, val note: String?
)
data class MealDetailsInput(
    val title: String, val type: MealType, val time: LocalTime?, val note: String?
)
enum class MealType { BREAKFAST, LUNCH, DINNER, SNACK }
enum class MoveDirection { UP, DOWN }
```

Input neobsahuje ID, createdAt, poradie ani stav splnenia. Tie vytvára/mení iba zodpovedná repository operácia. Všetky vlastnosti Input sa posielajú pri každom update; nejde o patch. Null pri voliteľnom poli znamená vymazať hodnotu, nie ponechať pôvodnú. WorkoutDetailsInput a MealDetailsInput zámerne nemajú dátum. ExerciseInput nemení rodiča ani poradie.

Text normalizuj: názov trim, poznámka trim a prázdna poznámka → null, vnútorné medzery/nové riadky poznámky zachovaj. Počítaj Unicode code points po normalizácii. LocalTime musí mať sekundy aj nanosekundy nula; nenulovú hodnotu odmietni ako INVALID_FORMAT, nezahoď ju potichu.

UI prevádza text série/opakovania na celé čísla a hmotnosť cez WeightParser na Int stotín kg ešte pred vytvorením Input. Chyby parsovania používajú rovnaké field kódy ako repository. Repository znova overuje rozsahy typovaných hodnôt; UI validácia ju nenahrádza.

#### 8.1.2. Výstupy čítania

```kotlin
data class ActivityItem(
    val id: String, val title: String, val date: LocalDate,
    val startTime: LocalTime, val note: String?, val createdAt: Long
)
data class TaskItem(
    val id: String, val title: String, val date: LocalDate,
    val note: String?, val isCompleted: Boolean, val createdAt: Long
)
data class Workout(
    val id: String, val title: String, val date: LocalDate,
    val note: String?, val isCompleted: Boolean, val createdAt: Long
)
data class Exercise(
    val id: String, val workoutId: String, val title: String,
    val sets: Int, val reps: Int, val weightHundredthsKg: Int?,
    val position: Int, val createdAt: Long
)
data class Meal(
    val id: String, val title: String, val date: LocalDate, val type: MealType,
    val time: LocalTime?, val note: String?, val createdAt: Long
)
data class WorkoutWithExercises(val workout: Workout, val exercises: List<Exercise>)
data class DaySnapshot(
    val date: LocalDate, val activities: List<ActivityItem>, val tasks: List<TaskItem>,
    val workout: WorkoutWithExercises?, val meals: List<Meal>
)
data class WorkoutSummary(val id: String, val title: String, val isCompleted: Boolean)
data class DaySummary(
    val date: LocalDate, val activityCount: Int, val taskCount: Int,
    val completedTaskCount: Int, val workout: WorkoutSummary?, val mealCount: Int
)
data class TodayTaskSnapshot(
    val date: LocalDate, val taskCount: Int, val completedTaskCount: Int,
    val incompleteTasks: List<TaskItem>
)
```

Výstupné zoznamy majú poradie zo sekcie 7.2. TodayTaskSnapshot obsahuje všetky nesplnené úlohy zvoleného dátumu; obmedzenie 1/3 riadkov je až zodpovednosť rozloženia widgetu. Mesačná značka je odvodená z count > 0 alebo workout != null, nie zo stavu splnenia.

#### 8.1.3. Výsledky a chyby

```kotlin
sealed interface RepoResult<out T> {
    data class Success<T>(val value: T) : RepoResult<T>
    data class Failure(val error: RepoError) : RepoResult<Nothing>
}
data class RepoError(
    val code: ErrorCode,
    val fields: Map<String, FieldError> = emptyMap(),
    val entityId: String? = null
)
enum class ErrorCode {
    VALIDATION_FAILED, NOT_FOUND, WORKOUT_EXISTS, STALE_WIDGET_ACTION, STORAGE_FAILURE
}
enum class FieldError { REQUIRED, TOO_LONG, OUT_OF_RANGE, INVALID_FORMAT, INVALID_CHOICE }
```

| Kód | Význam | UI / widget |
| --- | --- | --- |
| VALIDATION_FAILED | Vstup alebo argument nie je platný; fields je neprázdna mapa. | Označiť konkrétne polia, bez zápisu. |
| NOT_FOUND | Platné ID cieľa alebo rodičovského tréningu už neexistuje. | „Táto položka už nie je dostupná.“; návrat/obnova. |
| WORKOUT_EXISTS | Dátum má iný tréning; entityId obsahuje jeho ID. | Ponúknuť otvorenie existujúceho tréningu. |
| STALE_WIDGET_ACTION | expectedDate nie je dnes alebo úloha patrí inému dátumu. | „Zoznam úloh sa zmenil. Obnoviť.“; bez splnenia. |
| STORAGE_FAILURE | DB sa nedá prečítať alebo zápis/commit zlyhal. | Chyba načítania/zápisu podľa kontextu a opakovanie. |

Povolené field kľúče: `title`, `note`, `date`, `startTime`, `time`, `sets`, `reps`, `weight`, `type`, `direction`, `id`, `workoutId`, `start`, `endExclusive`, `expectedDate`. REQUIRED: prázdny názov alebo chýbajúci povinný UI vstup. TOO_LONG: dĺžka názvu/poznámky. OUT_OF_RANGE: platný formát mimo limitu. INVALID_FORMAT: neplatné číslo/dátum/čas/UUID, viac než dve desatinné miesta hmotnosti. INVALID_CHOICE: neznámy typ jedla alebo smer v externom argumente. Pri null optional poli chyba nevzniká.

Pre dané pole vráť iba prvú chybu v poradí REQUIRED → INVALID_FORMAT/INVALID_CHOICE → OUT_OF_RANGE → TOO_LONG. Validuj všetky polia pred DB operáciou. Potom v transakcii over existenciu cieľa/rodiča, špecifické konflikty a vykonaj zápis. Pri neplatnom ID sa nevolá DB. Neočakávané úložiskové chyby sa mapujú na STORAGE_FAILURE; CancellationException sa propaguje. Obsah plánov ani interná SQL chyba sa používateľovi neodhaľujú.

#### 8.1.4. Úplné rozhranie repository

```kotlin
interface PlannerRepository {
    fun observeDay(date: LocalDate): Flow<RepoResult<DaySnapshot>>
    fun observeSummaries(start: LocalDate, endExclusive: LocalDate): Flow<RepoResult<List<DaySummary>>>
    suspend fun loadTodayTasks(date: LocalDate): RepoResult<TodayTaskSnapshot>
    suspend fun loadActivity(id: String): RepoResult<ActivityItem?>
    suspend fun loadTask(id: String): RepoResult<TaskItem?>
    suspend fun loadWorkout(id: String): RepoResult<WorkoutWithExercises?>
    suspend fun loadExercise(id: String): RepoResult<Exercise?>
    suspend fun loadMeal(id: String): RepoResult<Meal?>

    suspend fun createActivity(input: ActivityInput): RepoResult<String>
    suspend fun updateActivity(id: String, input: ActivityInput): RepoResult<Unit>
    suspend fun deleteActivity(id: String): RepoResult<Unit>

    suspend fun createTask(input: TaskInput): RepoResult<String>
    suspend fun updateTaskDetails(id: String, input: TaskInput): RepoResult<Unit>
    suspend fun setTaskCompleted(id: String, completed: Boolean): RepoResult<Unit>
    suspend fun completeTodayTask(id: String, expectedDate: LocalDate): RepoResult<Unit>
    suspend fun deleteTask(id: String): RepoResult<Unit>

    suspend fun createWorkout(input: WorkoutCreateInput): RepoResult<String>
    suspend fun updateWorkoutDetails(id: String, input: WorkoutDetailsInput): RepoResult<Unit>
    suspend fun setWorkoutCompleted(id: String, completed: Boolean): RepoResult<Unit>
    suspend fun deleteWorkout(id: String): RepoResult<Unit>

    suspend fun createExercise(workoutId: String, input: ExerciseInput): RepoResult<String>
    suspend fun updateExercise(id: String, input: ExerciseInput): RepoResult<Unit>
    suspend fun moveExercise(id: String, direction: MoveDirection): RepoResult<Unit>
    suspend fun deleteExercise(id: String): RepoResult<Unit>

    suspend fun createMeal(input: MealCreateInput): RepoResult<String>
    suspend fun updateMealDetails(id: String, input: MealDetailsInput): RepoResult<Unit>
    suspend fun deleteMeal(id: String): RepoResult<Unit>
}
```

create vracia nové UUID po úspešnom commite, vytvára createdAt a pri úlohe/tréningu stav false. Nový cvik sa pridá na koniec rodičovho zoznamu. update zachová ID/createdAt a všetky polia mimo svojho Input; delete odstráni iba cieľ, pri tréningu aj cviky. Chýbajúci cieľ mutácie je NOT_FOUND aj pri opakovanom delete. Posun na okraji poradia je úspešný no-op. Opakované nastavenie existujúcej úlohy/tréningu na rovnaký stav je úspešný no-op.

load podľa platného, ale neexistujúceho ID vracia Success(null); neplatné UUID je VALIDATION_FAILED. Prázdny deň vracia Success(DaySnapshot s prázdnymi zoznamami a null tréningom), nikdy NOT_FOUND. loadTodayTasks(date) číta výslovne zadaný platný deň; volajúci widget získa dátum z AppClock, nie z uloženého predchádzajúceho renderu.

observeSummaries prijíma interval start < endExclusive s najviac 42 dňami. Povolený je hraničný kalendárny týždeň zasahujúci mimo 2026–2100, ak sa interval s podporovaným rozsahom pretína. Výstup má vzostupne jeden DaySummary pre každý podporovaný deň v prieniku vrátane nulových dní; nepodporované bunky vykreslí UI ako neaktívne bez dotazu. Neplatný interval → VALIDATION_FAILED s kľúčom start/endExclusive. Toto neumožňuje vytváranie položiek mimo rozsahu.

Flow emituje prvý výsledok a nový snapshot po zmene príslušných tabuliek. Pri chybe emituje Failure, nie falošný Empty. Retry v UI vytvorí nové predplatné. Read výsledky sú konzistentné snímky, nie ručne synchronizované kópie.

completeTodayTask validuje ID/dátum, v transakcii načíta úlohu a dnešok z AppClock, potom overí expectedDate == today == task.date. Chýbajúca úloha → NOT_FOUND, nezhoda dátumov → STALE_WIDGET_ACTION. Inak nastaví true; už splnená úloha je úspešný no-op. Ak sa miestny deň zmení pred samotným zápisom, kontrolu zopakuje a starú akciu odmietne. Nevytvára záznam ani nepresúva úlohu.

#### 8.1.5. Referenčné DB operácie

Nasledujúce vzory určujú význam DAO zápisov; prispôsob iba syntax parametrov Room:

```sql
-- Detail a stav sú oddelené; textový editor nikdy nezapisuje isCompleted.
UPDATE tasks SET title = :title, dateEpochDay = :date, note = :note WHERE id = :id;
UPDATE tasks SET isCompleted = :completed WHERE id = :id;
-- Splnenie z widgetu po transakčnej kontrole dneška:
UPDATE tasks SET isCompleted = 1 WHERE id = :id AND dateEpochDay = :expectedDate;
-- Existencia tréningu je chránená UNIQUE indexom, nie iba SELECT pred insertom.
-- Zmeny existujúceho záznamu nesmú používať INSERT OR REPLACE.
```

Všetky mutácie s viacerými DB krokmi obal `withTransaction`. Pri posune načítaj usporiadané cviky rodiča, vymeň susedov a zapíš pozície v jednej transakcii. Pri delete cviku odstráň cieľ a prečísluj zostávajúce pozície. Pri storne/zlyhaní transakcie sa zmena ani jej časť nesmie prejaviť.

Koordinácia widgetu je mimo repository. `TaskMutationCoordinator` poskytuje týchto päť metód s presne rovnakými podpismi a výsledkami ako repository: createTask/updateTaskDetails/setTaskCompleted/completeTodayTask/deleteTask. UI aj Glance volajú mutácie úloh cez tento koordinátor, čítanie priamo cez repository. Koordinátor zavolá repository, po Success vyžiada obnovu všetkých widgetov a pri dočasnej chybe naplánuje retry; po Failure neohlási úspešnú zmenu. Zlyhanie obnovy nemení úspešný RepoResult. Závislosti poskytuje AppContainer, spätné volanie z repository do koordinátora neexistuje.

### 8.2. Stav a životný cyklus

Pohľady rozlišujú Loading, Content, Empty a Error s retry. Editory majú draft, pôvodný snapshot pre isDirty, fieldErrors, isSaving a stav potvrdenia. Zoznam úloh má množinu práve zapisovaných ID, nie globálne blokovanie celej aplikácie.

Zbieraj stav cez `collectAsStateWithLifecycle`. SavedStateHandle uchováva dátum, argumenty a malé drafty. Rozpracovaný zápis po zabití procesu automaticky neopakuj; úspech potvrdí úložisko. Úspešný výsledok pre navigáciu spotrebuj jednorazovo, aby rotácia neopakovala odchod.

Pri návrate do popredia a zmene dňa/času/pásma obnov aktuálny dnešok, ale automaticky nepresúvaj používateľom vybraný historický či budúci deň. Dnes a widgetové otvorenie vždy vyhodnotia aktuálny dátum. Rozpracovaný textový draft neprepisuj každou DB emisiou; stav splnenia pozoruj oddelene. Vymazanie editovaného záznamu oznám, nedovoľ jeho opätovné vloženie.

## 9. Widget Dnes: kompletný implementačný kontrakt

### 9.1. Provider a veľkosti

TodayWidget odvoď od GlanceAppWidget a použi provideGlance. Dodať TodayWidgetReceiver, XML metadáta a lokálny preview. `updatePeriodMillis` je 0, periodickosť riadi WorkManager. Widget je pre home screen s horizontálnym a vertikálnym resize.

SizeMode.Responsive: kompaktný 180 × 180 dp a rozšírený 300 × 240 dp; minimum v metadátach 180 × 180 dp. Bunky určí launcher. Kompaktný widget ukáže najviac jednu nesplnenú úlohu, rozšírený najviac tri; zvyšok cez Otvoriť plán. Pri väčšom písme zníž počet úloh pred skrytím hlavičky, dátumu alebo akcií.

Text dlhého názvu možno skrátiť, celý je v detaile. Použi Glance Text/Row/Column, nie Compose UI Text alebo Canvas. Ornament je lokálny obrázok; widget má vlastné spárované light/night resources.

### 9.2. Akcie

- Hlavička/Otvoriť plán: explicitný Intent do MainActivity s cieľom TODAY, dnešok sa vyhodnotí až pri otvorení.
- Názov úlohy: cieľ TASK s ID, aktuálny záznam sa načíta z DB. Ak neexistuje, otvor dnešok so správou.
- Splniť: ActionCallback zavolá completeTodayTask s ID a dátumom vykresleného snapshotu; po úspechu obnov všetky inštancie.
- Obnoviť: načítaj aktuálny dátum a dáta bez siete.

Widget nikdy nezávisí od otvorenej Activity, jej ViewModel ani dát iba v RAM. Starú alebo presunutú úlohu nesplní; STALE_WIDGET_ACTION/NOT_FOUND vyvolá obnovu a stručnú správu. Výsledok nie je toggle.

### 9.3. Obnova a chyby

WidgetScheduler pri pridaní prvého widgetu/štarte aplikácie zosúladí jeden unique periodic work `runora-widget-periodic`, interval 30 minút, KEEP, bez podmienky siete/nabíjania. Po odstránení posledného widgetu ho zruší. Žiadny periodický job pre každú inštanciu.

Po každej zmene úlohy (vrátane presunu a vymazania) zavolá úspešná UI/widget akcia WidgetUpdater. Ten obnoví všetky inštancie a pri dočasnej chybe naplánuje jednorazový retry s backoff. Pri zlučovaní požiadaviek sa nesmie stratiť posledná zmena. Úspešný DB zápis a update widgetu nie sú jedna transakcia: chyba widgetu nevráti dáta späť a nevydáva úspešné uloženie za neúspešné.

Každá obnova vypočíta miestny dnešok nanovo. Presný čas Android negarantuje; nepouži presný alarm na polnoc. Po reštarte over obnovu systémového provideru a workera, pri spustení aplikácie znovu zosúlaď plánovanie. Po vynútenom zastavení môže Android prácu obmedziť do otvorenia aplikácie; nesľubuj opak.

Chyba akcie: dočasný Glance stav danej inštancie ukáže „Zmenu sa nepodarilo uložiť. Obnoviť“. Tento technický stav môže používať Glance Preferences, nie je druhou databázou úloh. Chyba čítania nesmie predstierať nulové údaje. Možno ponechať starý obsah označený ako neaktuálny; viditeľný dátum vždy patrí zobrazenému snapshotu.

Pozri [stav a obnova Glance](https://developer.android.com/develop/ui/compose/glance/glance-app-widget) a [časovanie WorkManager](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work).

## 10. Akceptačné kritériá implementácie

Všetky kritériá sú povinné pri prevzatí MVP; nevykonané kontroly označiť pravdivo. Kritériá príbehov z USER_STORIES.md zostávajú v platnosti.

| ID | Overiteľný výsledok | Väzba |
| --- | --- | --- |
| AC-01 | Plný wrapper a čistý checkout pri dostupnom SDK/závislostiach vytvoria debug APK bez ručných zmien kódu. | Základ |
| AC-02 | APK sa nainštaluje na API 26 a API 36, otvorí Runoru po slovensky bez prihlásenia a siete. | US-19 |
| AC-03 | Prvý štart je prázdny; funguje deň/týždeň/mesiac a vytvorenie obsahu budúceho dňa. | US-01, US-14 |
| AC-04 | Aktivitu možno vytvoriť/upraviť/presunúť/vymazať; zoradenie je chronologické, bez duplicitného presunu. | US-02–03 |
| AC-05 | Úlohu možno spravovať, splniť/znovu otvoriť a presunúť; nesplnená sa automaticky neposúva. | US-04–06 |
| AC-06 | Dva tréningy na deň sa neuložia ani pri súbehu; konflikt ponúkne existujúci. | US-07 |
| AC-07 | Cviky možno spravovať/preusporiadať; poradie prežije reštart a null hmotnosť sa líši od 0. | US-08 |
| AC-08 | Tréning možno dokončiť/znovu otvoriť; vymazanie odstráni cviky, nie ostatné kategórie. | US-09 |
| AC-09 | Viac jedál rovnakého typu sa uloží; funguje úprava/vymazanie a vyprázdnenie voliteľných polí. | US-10–11 |
| AC-10 | Deň s 2 aktivitami, 3 úlohami (1 splnená), 1 tréningom a 4 jedlami má súhrny 2; 1/3; daný tréning/stav; 4. | US-12 |
| AC-11 | Mesiac ukazuje správne kategórie aj po vymazaní poslednej položky; splnená úloha stále znamená obsah. | US-13 |
| AC-12 | Kalendár zvládne 31.12./1.1., 29.2.2028; odmietne 29.2.2100 a dni mimo povoleného rozsahu. | US-12–14, US-21 |
| AC-13 | Widget možno pridať/resize; dátum, počty a úlohy sú čitateľné v oboch témach. | US-15 |
| AC-14 | Hlavička widgetu otvorí dnešok, názov detail; vymazaný cieľ skončí správou a dneškom bez pádu. | US-16 |
| AC-15 | Splnenie vo widgete funguje bez otvorenej aplikácie; opakovanie stav nezvráti a aplikácia ukáže rovnaký výsledok. | US-17 |
| AC-16 | Dva widgety po obnove majú rovnaké počty, existuje jeden periodický job a ručná obnova funguje offline. | US-18 |
| AC-17 | Po zmene dňa obnova načíta nový deň; stará/presunutá úloha sa starou akciou nesplní. | US-18, US-21 |
| AC-18 | Dáta/stavy/väzby prežijú zatvorenie a reštart; aplikácia aj widget fungujú v režime lietadlo. | US-19 |
| AC-19 | 999,99 kg a 0 sa uložia, 1000/−0,01/999,999 nie. Dátumy 2026-01-01 a 2100-12-31 sú platné, susedné vonkajšie dni nie. | US-20 |
| AC-20 | Každé vymazanie sa potvrdzuje, zrušenie zachová dáta; chyba zápisu neukáže úspech ani čiastočnú kaskádu. | US-20 |
| AC-21 | Starší editor pri uložení názvu nezruší novšie widgetové splnenie a nevzkriesi vymazaný záznam. | Súbeh |
| AC-22 | Zmena pásma neposunie uložený dátum/čas; aktuálny dnešok sa prepočíta. | US-21 |
| AC-23 | Dve témy používajú tokeny, knižné nadpisy a ornament; formuláre sú moderné, bez herných mechaník. | Vzhľad |
| AC-24 | Pri šírke 360 dp a písme 200 % sú hlavné postupy ovládateľné bez prekrytia; TalkBack hlási názvy/stavy/chyby. | Prístupnosť |
| AC-25 | Rotácia zachová draft, nezopakuje zápis/navigáciu; odchod so zmenami ponúkne zahodenie. | Formuláre |
| AC-26 | Chyba čítania nie je prázdny plán; chyba obnovy widgetu nemení úspech DB zápisu a možno ju opakovať. | Chyby |
| AC-27 | Žiadne prihlásenie, cloud, AI, XP či ďalšie non-goals; obsah plánov sa neloguje. | Rozsah |
| AC-28 | README vysvetľuje prostredie, verzie, build/testy, pridanie widgetu a vykonané/nevykonané kontroly. | Odovzdanie |

### 10.1. Matica kritérium → realizácia → overenie

Táto matica je záväzný plán testov, nie záznam už vykonaných testov. Každý uvedený názov Class.method MUSÍ mať pri odovzdaní zodpovedajúci test. U: jednotkový test v `app/src/test/java/com/runora/app/`; I: inštrumentovaný Room/widget/work test v `app/src/androidTest/java/com/runora/app/`; E: Compose UI test v rovnakom androidTest strome; M: manuálny protokol v README podľa sekcie 11.6; B: build/statická kontrola. Rovnaká trieda má vždy len jedno umiestnenie uvedené jej typom.

| AC | Realizácia / pravidlo | Konkrétny test alebo protokol a očakávaný výsledok |
| --- | --- | --- |
| AC-01 | D-01, sekcie 3–4 | B: čistý checkout → `assembleDebug` bez lokálnych zmien kódu; vznikne platné debug APK. JDK/SDK/resolve závislostí sú zaznamenané. |
| AC-02 | minSdk 26, manifest, resources | E: `StartupUiTest.launchesSlovakWithoutAccount`; M-01 na API 26 aj 36: inštalácia/štart offline bez loginu. |
| AC-03 | D-03, D-09, DayScreen/NavHost | E: `DayNavigationUiTest.emptyStartAndFutureDay`; čistá DB ukáže prázdny deň, vytvorenie na 2026-11-20 sa zobrazí iba tam. |
| AC-04 | ActivityInput, activity CRUD a radenie | I: `ActivityRepositoryTest.crudMoveAndSort`; 09:00/08:00 → poradie 08:00/09:00, presun zachová ID/createdAt, delete ostatné položky nemení. |
| AC-05 | TaskInput, explicitný stav, zmena dátumu | I: `TaskRepositoryTest.lifecycleKeepsIdentity`; E: `TaskUiTest.createCompleteReopenMoveDelete`; reštart dňa sám úlohu neposunie. |
| AC-06 | UNIQUE workouts.dateEpochDay | I: `WorkoutRepositoryTest.concurrentCreateAllowsOne`; dve súbežné create na deň → jedna Success, jedna WORKOUT_EXISTS s ID víťazného tréningu, DB count 1. |
| AC-07 | ExerciseInput, weightHundredthsKg, poradie | I: `ExerciseRepositoryTest.reorderDeleteAndReopen`; 3 cviky → posun → delete → súvislé pozície, po otvorení rovnako, null a 0 ostanú odlíšené. |
| AC-08 | explicitný stav a FK CASCADE | I: `WorkoutRepositoryTest.completeReopenAndCascade`; E: `WorkoutUiTest.deleteIncludesExercises`; 3 cviky sa odstránia, aktivity/úlohy/jedlá ostanú. |
| AC-09 | MealCreateInput/MealDetailsInput | I: `MealRepositoryTest.duplicateTypesAndNullableUpdate`; dve SNACK položky sú platné, null vymaže čas/poznámku, update zachová ID/dátum. |
| AC-10 | transakčné agregácie kategórií | I: `SummaryRepositoryTest.countsDoNotMultiply`; fixture F-01 musí vrátiť presne 2 aktivít, 3 úloh, 1 splnenú, tréning a 4 jedlá, pred/po mutácii. |
| AC-11 | značky odvodené z count/workout | E: `MonthUiTest.markersFollowLastItem`; vymaž posledné jedlo → značka J zmizne, splnenie poslednej úlohy značku Ú neodstráni. |
| AC-12 | DateRules, intervaly a hraničné bunky | U: `DateRulesTest.rangeLeapYearAndWeekBoundaries`; E: `CalendarUiTest.boundaryCellsDisabled`; 2028-02-29 povolený, 2100-02-29 neplatný a 2025/2101 nemožno vybrať. |
| AC-13 | TodayWidget, responsive rozloženie | M-02: pridaj widget, otestuj 180×180/300×240 dp a obe témy; hlavička/počty/obnova sú dostupné, počet viditeľných úloh najviac 1/3. |
| AC-14 | explicitné Intenty a načítanie podľa ID | E: `WidgetNavigationUiTest.todayTaskAndMissingTarget`; platný cieľ otvorí deň/detail, vymazaný cieľ zobrazí správu a dnešok. |
| AC-15 | completeTodayTask + koordinátor | I: `WidgetActionTest.completionIsIdempotentWithoutActivity`; dve rovnaké akcie → true, completedTaskCount sa zvýši iba raz. M-03 overí skutočný launcher. |
| AC-16 | unique periodic work a všetky inštancie | I: `WidgetSchedulerTest.singleJobAndLastRemoval`; M-03: dve inštancie majú po obnove rovnaké počty, ručná obnova offline. |
| AC-17 | expectedDate a AppClock | I: `WidgetActionTest.rejectsPreviousDayAndMovedTask`; F-02 stará/presunutá úloha ostane nezmenená; M-04 potvrdí dátum po obnove. |
| AC-18 | súborová Room DB, provider/worker | I: `PersistenceTest.fileDatabaseSurvivesReopen`; M-05: uložený F-01 prežije zatvorenie, režim lietadlo a reštart telefónu. |
| AC-19 | InputValidator/WeightParser | U: `WeightParserTest.boundariesAndFormats`, `InputValidatorTest.textNumbersAndDates`; 999,99/0 prijaté, 1000/−0,01/999,999 odmietnuté, platné hranice dátumu prijaté. |
| AC-20 | potvrdenie, rollback, storage error | E: `DeleteUiTest.cancelAndConfirmEachEntity`, `EditorUiTest.failedSaveKeepsDraft`; I: `TransactionTest.failureRollsBackCascadeAndReorder`; žiadna čiastočná zmena. |
| AC-21 | details UPDATE bez isCompleted, žiadny upsert | I: `TaskRepositoryTest.staleEditorCannotUndoWidgetOrResurrect`; po načítaní draftu splň úlohu → zmeň text → stále true; po delete update → NOT_FOUND a count 0. |
| AC-22 | LocalDate/LocalTime + dynamické pásmo clock | U: `AppClockTest.zoneChangeKeepsPlanLocal`; I: `DateRepositoryTest.zoneChangeDoesNotRewriteRows`; čas plánu ostane 09:00, dnešok sa môže zmeniť. |
| AC-23 | RunoraTheme a lokálne resources | E: `ThemeUiTest.systemLightDarkUsesRunora`; U: `ColorContrastTest.requiredPairsMeetThreshold`; M-06: screenshoty tém, ornament/knižné nadpisy bez herných prvkov. |
| AC-24 | pomenované ciele, reflow, 48 dp | E: `AccessibilityUiTest.largeFontKeepsActionsReachable`; M-06: 360 dp/200 %/TalkBack a čitateľné chyby, bez prekrytia alebo odrezaných hlavných akcií. |
| AC-25 | SavedStateHandle, isDirty, jednorazová navigácia | E: `EditorUiTest.recreateKeepsDraftAndNoDoubleSave`, `EditorUiTest.backRequiresDiscard`; draft ostane, počet zápisov 1, Späť má potvrdenie. |
| AC-26 | RepoResult, samostatný WidgetUpdater | U: `DayViewModelTest.readFailureIsNotEmpty`, `TaskMutationCoordinatorTest.widgetFailureDoesNotUndoCommit`; I: `WidgetRefreshWorkerTest.temporaryFailureRetries`; M-07 overí chybové hlášky. |
| AC-27 | non-goals, manifest a logovanie | B/M-08: kontrola merged manifestu, závislostí, obrazoviek a logov počas F-01; bez vlastného INTERNET oprávnenia, účtov, cloudu, obsahu plánov v logoch a zakázaných funkcií. |
| AC-28 | postup odovzdania a protokoly | B/M-08: README obsahuje príkazy, prostredie, výsledky všetkých AC a M-01 až M-08, odkaz/cestu APK a všetky nevykonané kontroly. |

Neplatný dátum typu LocalDate nemožno priamo skonštruovať; priestupné/chybné vstupy testuj aj v textovom/parser/picker rozhraní. Pri chybe kalendárneho formátu ide o INVALID_FORMAT, pri platnom dni mimo rozsahu OUT_OF_RANGE.

## 11. Povinné testy a dôkazy

### 11.1. Jednotkové testy

- InputValidator: trim, prázdny názov, 120/121 Unicode code points vrátane emoji, poznámka 2000/2001, série/opakovania 0/1/999/1000 a necelé číslo.
- WeightParser: null, 0, 25,5, 25.50, 999,99, záporná hodnota, 1000, tretie desatinné miesto a nečíselné formáty.
- DateRules: obe hranice a susedné vonkajšie dni, pondelok/nedeľa, prelom rokov, priestupný 2028 a nepriestupný 2100.
- ViewModel s fake repository/test dispatcherom: Loading→Content/Empty/Error, chyba zápisu zachová draft, dvojité uloženie počas zápisu a retry.
- Nastaviteľné AppClock: zmena dneška/pásma bez posunu uložených položiek.

### 11.2. Room a integračné testy

Použi reálnu Room DB na testovacom zariadení. Väčšina môže byť in-memory, zachovanie po zatvorení a znovuotvorení over na súborovej databáze.

- CRUD všetkých entít, UNIQUE tréning, FK/kaskáda a rollback.
- Posun/odstránenie cviku so súvislým poradím.
- Súhrny testovacieho dňa podľa AC-10 bez násobenia.
- Update detailov nemení stav; update vymazaného ID je NotFound bez insertu.
- `RepositoryContractTest.validationAndFailurePrecedence`: neplatné UUID/vstupy sú VALIDATION_FAILED pred dotazom; platné chýbajúce load je Success(null), update/delete je NOT_FOUND, konflikt tréningu má WORKOUT_EXISTS s existujúcim ID. Každá Failure zachová pôvodné dáta.
- completeTodayTask je idempotentné a nezasahuje do iného dňa/presunutej/vymazanej úlohy.
- Snapshot sa obnoví po zmene a dve widgetové čítania používajú spoločné údaje.
- WorkManager testuje unique periodic job, úspešné obnovenie a retry dočasnej chyby.

### 11.3. Compose a manuálne kontroly

Automatizuj aspoň vytvorenie/splnenie úlohy, neplatný formulár cviku, zrušenie vymazania, vymazanie tréningu s cvikmi, deň otvorený z mesiaca a návrat, zlyhanie zápisu s injektovaným fake a rekreáciu Activity s draftom.

Widgetové akcie/model otestuj automaticky, launcher manuálne. Over dve inštancie, oba rozmery, zavretú aplikáciu, režim lietadlo, obnovu po reštarte, svetlo/tmu, písmo 100 %/200 %, TalkBack a kontrast na API 26 aj API 36. Aspoň jeden finálny widgetový postup over na fyzickom telefóne; ak nie je dostupný, označ kontrolu ako nevykonanú.

### 11.4. Príkazy a záznam výsledkov

Z koreňa projektu vo Windows:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Posledný príkaz vyžaduje zariadenie/emulátor. Sieť môže byť potrebná na prvé stiahnutie build závislostí, nie na používanie Runory. Zaznamenaj príkaz, výsledok a prostredie; pri manuálnych kontrolách postup a screenshoty svetlého/tmavého dňa, mesiaca a widgetu. Chýbajúce SDK/zariadenie nie je úspešný test.

### 11.5. Deterministické testovacie dáta

Každý automatizovaný test má vlastnú čerstvú DB alebo rollbackovanú transakciu. Testy nikdy nepoužívajú skutočnú osobnú DB ani reálny čas. UUID fixture sú platné a odlišné; ich konkrétne konštanty definuje jedno `TestFixtures.kt` použité jednotne v testoch. createdAt je stabilne vzostupný podľa poradia vytvorenia.

**F-01 – naplánovaný deň:** AppClock.today = 2026-11-19; aktivity 09:00 „Škola“ a 18:00 „Prechádzka“; úlohy „Prezentácia“ nesplnená, „Nakúpiť“ splnená a „Čítať“ nesplnená; tréning „Horná časť tela“ nedokončený s cvikmi A (3×10, null kg), B (4×8, 25,50 kg), C (2×12, 0 kg), pozície 0/1/2; jedlá raňajky, obed a dva snacky, jedno bez času. Všetky poznámky môžu byť null.

Očakávaný DaySummary: activityCount=2, taskCount=3, completedTaskCount=1, workout.title="Horná časť tela", workout.isCompleted=false, mealCount=4. Prázdny 2026-11-20 má všetky počty 0 a workout=null. Po splnení Prezentácie sú počty úloh 2/3; po presune Čítať na 20. november má 19. november 2/2 a 20. november 0/1. Ostatné kategórie sa nemenia.

**F-02 – zastaraná akcia:** Vyrenderuj úlohu F-01 s expectedDate=2026-11-19; a) nastav clock na 2026-11-20, b) v samostatnom teste pri clock=2026-11-19 presuň úlohu na 2026-11-20, c) v ďalšom teste ju vymaž. Výsledky a/b: STALE_WIDGET_ACTION, c: NOT_FOUND, žiadne nové splnenie ani insert.

**F-03 – hranice:** Platné dátumy 2026-01-01, 2028-02-29, 2100-12-31; neplatné vstupy 2025-12-31, 2101-01-01 a 2100-02-29. Hmotnosti textovo: prázdne→null, "0"→0, "25,50"→2550, "999.99"→99999; "1000"→OUT_OF_RANGE, "-0,01"→OUT_OF_RANGE, "999,999"→INVALID_FORMAT, "abc"→INVALID_FORMAT. Rozsahy sérií/opakovaní testuj 0, 1, 999, 1000. Názov so 120 code points je platný, 121 nie.

**Chybové vstrekovanie:** ViewModel/UI testy používajú fake repository s výslovne riadenou Failure. Transakčný rollback test použiť cez testovací fault hook, ktorý vyhodí výnimku medzi DB krokmi v transakcii; tento hook nie je verejné produkčné API. Samotná simulácia chyby vo fake repository nenahrádza test reálneho rollbacku.

### 11.6. Manuálne protokoly a podmienky prevzatia

| Protokol | Postup a dôkaz |
| --- | --- |
| M-01 | Na čistých API 26 a API 36 spusti bez siete, over slovenčinu/prázdny plán a vytvorenie záznamu. Zapíš API, obraz systému a screenshot. |
| M-02 | Pridaj widget cez launcher, uprav veľkosť na oba podporované layouty, over 1/3 úlohy, dátum, počty a obe témy. Zapíš launcher a rozmery. |
| M-03 | Dva widgety + F-01: zavri Activity, splň Prezentáciu, obnov oba widgety → 2/3; otvor aplikáciu → rovnaký stav. Otvor názov úlohy/hlavičku a over návrat. |
| M-04 | Na testovacom emulátore zmeň deň, obnov widget a over nový dátum. Starú akciu/presunutý cieľ over automatizovaným F-02; nesľubuj presné polnočné spustenie. |
| M-05 | Na fyzickom telefóne vytvor dáta, ukonči Activity, zapni režim lietadlo a reštartuj. Po odomknutí a obnove porovnaj ID/stavy/súhrny s pôvodnými. |
| M-06 | Svetlo/tma, šírka 360 dp a písmo 100 %/200 %: deň, mesiac, formulár a widget. S TalkBack prejdi názvy, stav, chybu a posun cviku; prilož screenshoty. |
| M-07 | V debug testovacom zostavení vynúť chybu čítania/zápisu/obnovy widgetu. Over error namiesto empty, zachovaný draft, úspešný DB commit pri chybe widgetu a funkčné opakovanie. |
| M-08 | Skontroluj non-goals, merged manifest, logy a README; priraď ku každému AC výsledok PASS/FAIL/NOT_RUN s dôkazom a dôvodom pri neúspechu. |

Referenčné emulátory: API 26 a API 36, šírka 360 dp/výška 800 dp, najmenej 2 vCPU a 2 GiB RAM, launcher dodaný systémovým obrazom. Zapíš skutočný obraz a launcher, nie odhad. Fyzický telefón má API ≥26; model a verziu zaznamenaj pri M-05. Konkrétny vlastnený model nie je podmienka implementácie.

MVP nemá stanovený milisekundový výkonnostný SLO; záväzné je neblokujúce čítanie/zápis, viditeľný stav a žiadny ANR v hlavných postupoch. Neodkladaj implementáciu kvôli vymýšľaniu SLA. Čas odozvy možno zapísať ako meranie, nie ako nepravdivo potvrdenú produktovú garanciu.

Stav **pripravené na prevzatie** možno uviesť až po PASS všetkých AC a povinných manuálnych protokolov. Ak chýba zariadenie alebo SDK, odovzdaj projekt s explicitným NOT_RUN a blokérom; nevyhlasuj úplné prevzatie. Označenie „implementované“ a „overené“ sú dve samostatné informácie.

## 12. Poradie implementácie

1. **Zostaviteľný základ:** Wrapper, verzie, manifest, AppContainer a prázdna Activity. Výstup: assembleDebug a otvorenie aplikácie.
2. **Pravidlá a databáza:** Modely, validácia, clock, Room/repository. Výstup: testy limitov, CRUD, kaskády a súhrnov.
3. **Téma a spoločné komponenty:** Tokeny, dve témy, navigácia, formulárový základ, empty/error. Výstup: reálny denný pohľad bez produkčného seedu.
4. **Aktivity a úlohy:** Editory, stav, presun, potvrdenia, súbeh. Výstup: US-01 až US-06.
5. **Tréning a jedlá:** Jeden tréning, cviky/poradie/limity, jedlá. Výstup: US-07 až US-11.
6. **Prehľady:** Konzistentné súhrny, týždeň/mesiac, návrat. Výstup: US-12 až US-14.
7. **Widget:** Provider, akcie, plánovanie, veľkosti, viac inštancií a chyby. Výstup: US-15 až US-18.
8. **Dokončenie:** Offline/reštart/prístupnosť, testy, README a debug APK. Výstup: výsledky US-19 až US-21 a všetkých AC-01 až AC-28.

Po vytvorení DB ďalšie kroky používajú reálnu repository. TODO v hlavnom postupe, placeholder obrazovka alebo widget ako nemenný obrázok nie sú dokončenou funkciou.

Jeden implementačný priechod rieši jeden očíslovaný krok; predchádzajúce kroky najprv skontroluje a zachová. Krok 1 zahŕňa testovaciu infraštruktúru a wrapper. Každý krok ukonči prehľadom súborov, výsledkami dostupných build/test príkazov a otvorenými kontrolami. Nevytváraj vlastný neexistujúci príkaz typu `/implement`; konkrétne spustenie závisí od použitého nástroja.

## 13. Výstupy implementácie a non-goals

Odovzdaj zdrojový projekt, export Room schémy v1, automatizované testy, README s otvorením v Android Studio a debug APK `app/build/outputs/apk/debug/app-debug.apk`. Uveď výsledky a nevykonané kritériá. Release podpisovanie a publikovanie v Google Play nie sú zadané.

Nepridávaj ciele bez dátumu, opakovania, automatický presun, cloud/export, AI, notifikácie, kalórie, katalógy, výsledky sérií, spoluprácu, reklamy, platby ani gamifikáciu. Widget je iba Dnes s úlohami.

Vytvorenie tohto dokumentu neznamená implementáciu aplikácie ani úspešné zostavenie, testovanie alebo prevzatie. Technické baseline verzie a zariadenia musí implementujúce LLM overiť podľa sekcií 3 a 11.

## 14. Známe riziká a prijaté kompromisy

| ID | Riziko / kompromis | Rozhodnutie a overenie |
| --- | --- | --- |
| R-01 | Android môže odložiť periodickú obnovu alebo zastaviť prácu po force-stop. | D-13: 30-minútová požiadavka, ručná obnova a pravdivý dátum snapshotu; presná polnoc nie je garantovaná. AC-16/17, M-04. |
| R-02 | Launchery rozdielne mapujú bunky, rozmery a fonty widgetu. | D-12: responsive rozmery, obmedzené riadky a cesta do aplikácie; overiť API 26/36 aj fyzický telefón. AC-13/24, M-02/06. |
| R-03 | DB commit uspeje, ale proces zanikne pred obnovou widgetu. | DB zostáva správna; periodická, ručná a pri spustení vyžiadaná obnova spravia zhodu. Widget má eventual consistency, nie spoločnú transakciu s DB. AC-15/26. |
| R-04 | Strata/odinštalovanie telefónu môže znamenať stratu dát. | D-15: bez garantovanej obnovy, informácia v aplikácii; nepridávať cloud ani export. AC-18/27, M-05/08. |
| R-05 | Zmena dňa alebo pásma počas widgetovej akcie. | D-04 a expectedDate: opätovná kontrola pred zápisom, starý cieľ sa odmietne. Presná atómovosť hodín OS a DB nie je dostupná; nové obnovenie vždy opraví zobrazenie. F-02, AC-17/22. |
| R-06 | Starší formulár môže prepísať novšie údaje. | Oddelenie textu a stavu, žiadny upsert; pre súbežné úpravy rovnakého textového poľa sa prijíma posledný úspešný zápis. AC-21. |
| R-07 | Uvedené verzie ešte neboli spoločne zostavené. | Krok 1 overí kompatibilitu; iba preukázaná nevyhnutná technická oprava sa zaznamená v README. MinSdk ani rozsah sa nemenia potichu. AC-01. |
| R-08 | Veľké písmo a malé displeje obmedzia kalendár/widget. | Posúvateľný kalendár a menej riadkov widgetu, prioritne dátum/akcie; čitateľnosť pred počtom položiek. AC-24, M-06. |
| R-09 | Koncept formulára sa stratí pri reštarte telefónu. | Zachovanie pri rotácii je povinné, trvalé koncepty nie. Explicitné Uložiť a potvrdenie odchodu. AC-25. |
| R-10 | Systémová záloha/prenos sa môže líšiť podľa výrobcu. | Nastaviť explicitné backup/extraction rules a overiť manifest; obnova sa používateľovi nesľubuje ani pri OS výnimke. M-08. |
| R-11 | Dlhý dokument môže LLM implementovať iba čiastočne. | Kroky 1–8, úplné kontrakty a matica všetkých 28 AC; chýbajúca funkcia alebo test je FAIL/NOT_RUN, nie tiché vynechanie. |

Tieto kompromisy sú prijaté pre MVP. Zmena, ktorá by pridala nové funkcie alebo zmenila potvrdené produktové pravidlo, vyžaduje samostatné rozhodnutie používateľa; bežné opravy implementácie v rámci kontraktu nie.

## 15. Technické zdroje

Overené 19. 11. 2026. Podporujú vysvetlenie nástrojov; produktové pravidlá a vizuálne tokeny sú návrhom Runory.

- [AGP 8.11 a kompatibilita](https://developer.android.com/build/releases/agp-8-11-0-release-notes), [Kotlin/Gradle kompatibilita](https://kotlinlang.org/docs/gradle-configure-project.html), [KSP 2.2.21-2.0.4](https://github.com/google/ksp/releases/tag/2.2.21-2.0.4).
- [Compose BOM 2025.08.00](https://android-developers.googleblog.com/2025/08/whats-new-in-jetpack-compose-august-25-release.html), [Compose compiler](https://developer.android.com/jetpack/androidx/releases/compose-kotlin).
- [Room vydania](https://developer.android.com/jetpack/androidx/releases/room), [Navigation](https://developer.android.com/jetpack/androidx/releases/navigation), [Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle).
- [Activity](https://developer.android.com/jetpack/androidx/releases/activity), [Core](https://developer.android.com/jetpack/androidx/releases/core), [Glance](https://developer.android.com/jetpack/androidx/releases/glance), [WorkManager](https://developer.android.com/jetpack/androidx/releases/work).
- [AndroidX Test](https://developer.android.com/jetpack/androidx/releases/test), [Coroutines 1.10.2](https://github.com/Kotlin/kotlinx.coroutines/releases/tag/1.10.2).
