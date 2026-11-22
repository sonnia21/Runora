# Runora – SPEC: Funkčná špecifikácia MVP

## 1. Účel a nadväznosť

Tento dokument definuje požadované správanie Android aplikácie na osobné plánovanie. Vychádza z [project.md](project.md), [INITIATIVE.md](INITIATIVE.md), [EPICS.md](EPICS.md) a [USER_STORIES.md](USER_STORIES.md). Spôsob realizácie je v [DESIGN.md](DESIGN.md).

**Stav:** Záväzné zadanie pre implementáciu MVP; aplikácia zatiaľ nie je týmto dokumentom implementovaná ani otestovaná. Najnovší výslovný pokyn používateľa má prednosť. Uzavreté rozhodnutia D-01 až D-16 v [DESIGN.md](DESIGN.md) spresňujú starší všeobecný rozsah; tento súbor je zdroj správania a DESIGN.md zdroj technickej realizácie. MUSÍ označuje podmienku prevzatia, MAL BY odporúčanie s povinne vysvetlenou odchýlkou. Neoznačené pravidlá majú význam MUSÍ.

## 2. Rozsah a uzavreté pravidlá

Aplikácia spája denné aktivity, úlohy, jeden tréning na deň a jedlá. Poskytuje týždenný a mesačný prehľad a widget „Dnes“ s úlohami. Používateľ zadáva obsah ručne.

- **D-02 – lokálne používanie:** Jedna osoba používa aplikáciu na jednom telefóne bez registrácie, všetky hlavné funkcie sú dostupné offline.
- **Pravidlo S-P1 (D-06):** Dokončený tréning možno znovu označiť za nedokončený.
- **Pravidlo S-P2 (D-07):** Používateľ môže meniť poradie cvikov.
- **Pravidlo S-P3 (D-09):** Prvé otvorenie prehľadu vychádza z aktuálne zvoleného dňa.
- **SPEC-P1 (D-08):** Polia formulára sa ukladajú výhradne tlačidlom „Uložiť“; opustenie upraveného formulára vyžaduje potvrdenie zahodenia zmien. Stav splnenia a poradie cvikov sú samostatné okamžité akcie, ktoré neukladajú rozpracované textové polia.
- **SPEC-P2 – limity vstupov (D-05):** Názvy majú po trim najviac 120 Unicode code points, poznámky 2 000. Série a opakovania sú v rozsahu 1–999; hmotnosť 0–999,99 kg s najviac dvoma desatinnými miestami. Nezadaná hmotnosť je platná a líši sa od 0. Hmotnosť do 999,99 kg výslovne potvrdil používateľ; ostatné hodnoty uzatvára implementačný register rozhodnutí.
- **Potvrdené SPEC-P3:** Dátumy sú dostupné od 1. 1. 2026 do 31. 12. 2100 vrátane; predchádzajúce a nasledujúce obdobie mimo rozsahu nemožno otvoriť. Tento rozsah výslovne potvrdil používateľ.

Pôvodné predpoklady správania sú uzavreté implementačné pravidlá s ponechanými identifikátormi kvôli nadväznosti príbehov. Podpora je od Androidu 8.0/API 26; povinné testovacie prostredia sú API 26 a API 36 podľa DESIGN.md. Termín, rozpočet a úspech pilotu sa neurčujú technickým dokumentom a nie sú blokérom implementácie.

## 3. Pojmy a všeobecné pravidlá

**Deň** je kalendárny dátum bez časového pásma. **Dnešok** je aktuálny miestny dátum telefónu. **Aktivita** je položka s časom začiatku; **úloha** je položka so stavom splnenia. **Prehľad** je odvodené zobrazenie uložených položiek, nie ich ďalšia kópia.

### SPEC-01 – Navigácia a spoločný deň

- Bežné nové otvorenie aplikácie zobrazí dnešný denný plán. Návrat z formulára zachová zvolený deň; obnovenie rozpracovanej relácie môže zachovať navigáciu.
- Používateľ môže vybrať dátum a prepínať medzi denným, týždenným a mesačným pohľadom.
- Otvorenie dňa z prehľadu nastaví presne vybraný dátum. Návrat zachová pôvodné zobrazené obdobie.
- Tlačidlo „Dnes“ vráti aktuálny pohľad na dnešný deň alebo obdobie obsahujúce dnešok.
- Výber iného dňa nevytvára údaje automaticky. Prázdne sekcie ponúkajú pridanie obsahu.

### SPEC-02 – Ukladanie a zmeny

- Nový formulár predvyplní dátum zvoleného dňa. Uloženie prebehne až po úspešnej validácii a potvrdení používateľom.
- Počas zápisu je opakované odoslanie zablokované. Úspech sa oznámi až po potvrdení zápisu.
- Úprava zachová identitu záznamu; nevytvorí kópiu. Zmena dátumu aktivity alebo úlohy presunie záznam aj v prehľadoch.
- Vymazanie každého druhu záznamu vyžaduje potvrdenie. Zrušenie dialógu zachová dáta.
- Pri chybe zostáva formulár dostupný na opravu alebo opakovanie. Zlyhanie zápisu sa neprezentuje ako úspech.

## 4. Funkčné požiadavky

### SPEC-03 – Denný plán a aktivity

Denný pohľad zobrazuje sekcie Aktivity, Úlohy, Tréning a Jedlá pre ten istý dátum. Aktivita má povinný názov, dátum a čas začiatku a voliteľnú poznámku. Používateľ ju môže vytvoriť, upraviť a vymazať.

Aktivity sú zoradené podľa času vzostupne; zhoda časov je povolená. Stabilné doplnkové poradie je čas vytvorenia a identifikátor. Trvanie, koniec aktivity, upozornenia na kolízie a celodenné udalosti nie sú definované v MVP.

### SPEC-04 – Úlohy

Úloha má povinný názov a dátum, voliteľnú poznámku a stav nesplnená/splnená. Nová úloha je nesplnená. Používateľ mení obsah, dátum a stav alebo ju vymaže. Opätovné otvorenie splnenej úlohy zachová jej obsah a dátum.

Nesplnené úlohy sa nepresúvajú automaticky. Poradie: nesplnené pred splnenými, v skupine podľa vytvorenia a identifikátora. Súhrn „splnené/všetky“ počíta iba úlohy s daným dátumom.

### SPEC-05 – Gym plán

Tréning má názov, dátum, voliteľnú poznámku a stav nedokončený/dokončený. Na jeden deň existuje najviac jeden tréning; pri konflikte aplikácia ponúkne otvorenie existujúceho. Tréning možno uložiť aj bez cvikov a postupne ho dopĺňať.

Cvik patrí práve jednému tréningu. Má názov, počet sérií, počet opakovaní, voliteľnú plánovanú hmotnosť v kg a poradie. Jedna hodnota opakovaní a hmotnosti sa vzťahuje na všetky plánované série cviku. Nulová hmotnosť je platná a odlišná od nezadanej hodnoty.

Cvik možno pridať, upraviť, vymazať a posunúť v poradí. Tréning možno premenovať, upraviť poznámku, dokončiť, znovu otvoriť a vymazať. Samostatný presun tréningu medzi dátumami sa týmto návrhom nepridáva. Vymazanie tréningu a všetkých jeho cvikov je jedna nedeliteľná operácia; potvrdenie pomenuje tento dôsledok.

### SPEC-06 – Meal plán

Jedlo má povinný názov, dátum a typ (raňajky, obed, večera, snack), voliteľný čas a poznámku. Na jeden deň možno vytvoriť ľubovoľný počet jedál vrátane rovnakých typov. Jedlo možno upraviť a vymazať; voliteľné polia možno vyprázdniť.

Poradie: skupiny raňajky, obed, večera a snack; v skupine podľa času, nezadaný čas na konci a potom podľa vytvorenia a identifikátora. Jedlo nemá stav „zjedené“, kalorické údaje ani množstvo skonzumovanej porcie. Dátum jedla po vytvorení zostáva zachovaný; jeho presun nie je funkciou MVP.

### SPEC-07 – Týždenný prehľad

- Zobrazuje sedem dní pondelok–nedeľa a možnosť prejsť na susedný týždeň.
- Každý deň obsahuje dátum, počet aktivít, úlohy v tvare splnené/všetky, názov a stav tréningu alebo „Bez tréningu“ a počet jedál.
- Prázdny deň má nulové počty. Výber dňa otvorí detail, kde možno plán upravovať.
- Výpočet správne pokrýva hranice mesiacov a rokov; okrajové dni mimo rozsahu SPEC-P3 sú neaktívne.

### SPEC-08 – Mesačný prehľad

- Zobrazuje názov mesiaca, rok a kalendár s pondelkom ako prvým dňom týždňa.
- Každý deň má samostatné značky prítomnosti aktivít, úloh, tréningu a jedál. Splnená úloha aj dokončený tréning sa stále počítajú ako prítomný obsah.
- Po vymazaní poslednej položky kategórie príslušná značka zmizne. Značky nesmú byť rozlíšené iba farbou.
- Výber dňa otvorí jeho plán. Prechádzanie mesiacov pokrýva december/január aj priestupný február.

### SPEC-09 – Widget „Dnes“

- Používateľ pridá widget cez ponuku Androidu. Widget zobrazuje dátum, počet splnených a všetkých dnešných úloh a nesplnené úlohy podľa dostupného priestoru.
- Hlavička otvorí dnešný plán; názov úlohy otvorí jej detail. Samostatné ovládanie nastaví stav na splnený, nikdy ho neprepína naslepo.
- Opakované spracovanie splnenia tej istej úlohy nemení počet úloh ani ju neotvorí znovu.
- Každá zmena úlohy vyžiada obnovu všetkých widgetov. Dostupná je ručná aj periodická obnova, vždy podľa aktuálneho miestneho dátumu.
- Pri nule úloh sa zobrazí „Na dnes nemáš žiadne úlohy“. Ak sú všetky splnené, zobrazí sa „Všetky dnešné úlohy sú hotové“ a správne počty.
- Pri nedostupnom zázname sa otvorí dnešný plán so správou o nedostupnej úlohe. Widget neobnovuje vymazaný záznam.
- Ak zastaraný widget obsahuje úlohu presunutú na iný deň, akcia splnenia ju nezmení a vyžiada obnovu.
- Chyba akcie alebo načítania zobrazí stručný chybový stav s možnosťou obnovy; nesmie predstierať nulové údaje ani úspech.
- Presný čas aktualizácie na pozadí sa negarantuje, ani presne o polnoci. Pri zastaranom obsahu zostáva viditeľný dátum zobrazených údajov do ďalšej obnovy.

## 5. Validácia a dátumové pravidlá

| Pole | Pravidlo |
| --- | --- |
| Názov | Povinný, po odstránení okrajových medzier neprázdny; limit SPEC-P2. |
| Poznámka | Voliteľná; limit SPEC-P2. |
| Dátum | Platný kalendárny dátum v rozsahu SPEC-P3. |
| Čas | Platný miestny čas v presnosti na minúty, 00:00–23:59. |
| Série a opakovania | Celé kladné čísla podľa SPEC-P2. |
| Hmotnosť | Nezadaná alebo konečné nezáporné číslo podľa SPEC-P2; slovenský formulár prijíma desatinnú čiarku. |
| Typ jedla | Práve jedna z definovaných hodnôt. |

Zmena časového pásma neposúva uložený dátum ani miestny čas. Mení iba vyhodnotenie dnešného dátumu. Údaje sa nikdy automaticky nekopírujú ani nepresúvajú medzi dňami.

## 6. Nefunkčné požiadavky

- **Offline a trvácnosť:** Všetky uvedené funkcie pracujú bez siete; úspešné zápisy prežijú reštart. Cloudová obnova nie je garantovaná.
- **Konzistencia:** Pohľady aj widget čítajú spoločné údaje. Zlyhanie obnovy widgetu nevráti úspešnú databázovú zmenu späť.
- **Prístupnosť:** Text rešpektuje systémovú veľkosť písma, akcie majú čitateľné pomenovanie a význam nie je vyjadrený iba farbou. Rozhranie sa overí s čítačkou obrazovky.
- **Odozva:** Načítanie a zápis nesmú blokovať ovládanie; počas spracovania sa zobrazuje stav. V hlavných postupoch nesmie vzniknúť ANR. MVP nemá stanovený milisekundový SLO; meranie odozvy sa zaznamenáva bez vymýšľania ďalšej produktovej garancie.
- **Súkromie:** Bez účtov a analytického odosielania obsahu; plánované položky sa nezapisujú do diagnostických logov. Používateľ má informáciu o lokálnom uložení a obmedzení obnovy.
- **Jazyk:** Používateľské texty sú v slovenčine; dátumy a časy sú jednotné v aplikácii aj widgete.

## 7. Mimo rozsahu

Platia non-goals z `project.md`: účty, synchronizácia, export a obnova zálohy, spolupráca, AI, výživové výpočty, katalógy cvikov, evidencia sérií, štatistiky, opakovania, šablóny, automatický presun, pripomienky, notifikácie, integrácie, iOS, web, platby, reklamy a gamifikácia. Samostatné gym, meal a mesačné widgety sa odkladajú.

## 8. Nadväznosť a prevzatie MVP

| Špecifikácia | Epik | Príbehy |
| --- | --- | --- |
| SPEC-01, SPEC-03 | EP-01 | US-01–US-03 |
| SPEC-04 | EP-02 | US-04–US-06 |
| SPEC-05 | EP-03 | US-07–US-09 |
| SPEC-06 | EP-04 | US-10–US-11 |
| SPEC-07, SPEC-08 | EP-05 | US-12–US-14 |
| SPEC-09 | EP-06 | US-15–US-18 |
| SPEC-02, sekcie 5 a 6 | EP-07 a ostatné | US-19–US-21 a spoločné kritériá |

MVP možno prevziať po splnení akceptačných kritérií všetkých 21 príbehov a overení spoločného postupu: vytvoriť obsah budúceho dňa, upraviť ho, skontrolovať prehľady, splniť dnešnú úlohu vo widgete a nájsť rovnaký stav po reštarte. Osobitne sa overia zlyhanie zápisu, potvrdenia vymazania, viac widgetov, zmena dátumu a priestupný rok. Záväzná matica všetkých AC-01 až AC-28 s realizáciou a konkrétnym testom je v DESIGN.md, sekcia 10.1; testovacie dáta F-01 až F-03 a manuálne protokoly M-01 až M-08 sú v sekcii 11. Tento dokument opisuje plán overenia, nie jeho výsledky.
