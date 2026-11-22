# Runora – USER STORIES

## 1. Kontext a spoločné akceptačné kritériá

Príbehy rozpracúvajú [EPICS.md](EPICS.md) v rámci [INIT-01](INITIATIVE.md). Základ rozsahu je [project.md](project.md), presné správanie určuje [SPEC.md](SPEC.md) a uzavreté implementačné rozhodnutia [DESIGN.md](DESIGN.md). Všetky príbehy majú stav **pripravené na implementáciu**, patria do MVP a zatiaľ nie sú označené ako implementované/otestované.

Pre každý relevantný príbeh platí:

- Funkcia funguje bez internetu a používa spoločné lokálne údaje.
- Uložené zmeny sa zobrazia v príslušnom dni a prehľadoch; pri zmene úloh sa vyžiada aj obnova widgetov.
- Povinný názov po odstránení okrajových medzier nesmie byť prázdny. Neplatný vstup sa neuloží a používateľ dostane zrozumiteľnú informáciu.
- Vymazanie vyžaduje potvrdenie; zrušenie potvrdenia zachová údaje.
- Úspešne uložené údaje a stavy zostanú zachované po opätovnom spustení aj reštarte telefónu.
- Pri chybe uloženia aplikácia oznámi neúspech a neprezentuje zmenu ako uloženú.

**Uzavreté pravidlá:** Označenie tréningu za dokončený možno zrušiť (S-P1/D-06); poradie cvikov možno ručne meniť (S-P2/D-07); obdobie v prehľade sa pri prvom otvorení odvodí od zvoleného dňa (S-P3/D-09). Historické identifikátory sú zachované, nejde o otvorené voľby. Každý výber/vytvorenie dátumu rešpektuje 2026-01-01 až 2100-12-31; hmotnosť je null alebo 0–999,99 kg. Matica DESIGN.md 10.1 priraďuje príbehom konkrétne testy cez AC-01 až AC-28.

## 2. EP-01 – Denný plán a časové aktivity

### US-01 – Zobrazenie a výber dňa

Ako používateľ chcem otvoriť ľubovoľný deň, aby som videl a plánoval jeho obsah.

**Akceptačné kritériá:**

1. Pri bežnom spustení aplikácie sa zobrazí dnešok; otvorenie z widgetu rešpektuje jeho cieľ.
2. Možno vybrať minulý, dnešný aj budúci dátum a zobrazuje sa označenie vybraného dátumu.
3. Deň obsahuje sekcie aktivít, úloh, tréningu a jedál nad existujúcimi údajmi.
4. Prázdny deň ponúkne pridanie obsahu a nevytvorí záznamy automaticky.

### US-02 – Vytvorenie a úprava aktivity

Ako používateľ chcem naplánovať časovú aktivitu, aby som vedel, čo ma v daný deň čaká.

**Akceptačné kritériá:**

1. Aktivita vyžaduje názov, dátum a platný čas začiatku; poznámka je voliteľná.
2. Uložená aktivita sa zobrazí v chronologickom poradí vybraného dňa.
3. Možno upraviť všetky jej polia; zmena dátumu ju presunie do nového dňa bez vytvorenia kópie.
4. Aktivity s rovnakým časom možno uložiť; poradie medzi nimi nie je v MVP podstatné.

### US-03 – Vymazanie aktivity

Ako používateľ chcem vymazať zrušenú aktivitu, aby môj plán zostal aktuálny.

**Akceptačné kritériá:**

1. Po potvrdení aktivita zmizne z daného dňa a zodpovedajúcich prehľadov.
2. Ostatné aktivity, úlohy, tréning a jedlá zostanú zachované.

## 3. EP-02 – Denné úlohy

### US-04 – Vytvorenie a úprava úlohy

Ako používateľ chcem zapisovať denné úlohy, aby som nezabudol na svoje povinnosti.

**Akceptačné kritériá:**

1. Úloha obsahuje povinný názov a dátum a voliteľnú poznámku.
2. Nová úloha má stav „nesplnená“ a zobrazí sa pri zadanom dni.
3. Názov a poznámku možno upraviť bez zmeny stavu splnenia.

### US-05 – Splnenie a opätovné otvorenie úlohy

Ako používateľ chcem meniť stav úlohy, aby som rozlíšil hotové a zostávajúce povinnosti.

**Akceptačné kritériá:**

1. Nesplnenú úlohu možno označiť za splnenú a splnenú znovu otvoriť.
2. Stav je viditeľný v dennom zozname a ovplyvní počty splnených úloh.
3. Opakované nastavenie rovnakého stavu nemení celkový počet úloh.

### US-06 – Presun a vymazanie úlohy

Ako používateľ chcem úlohu presunúť alebo vymazať, aby zodpovedala mojim aktuálnym plánom.

**Akceptačné kritériá:**

1. Zmena dátumu presunie tú istú úlohu a zachová jej obsah aj stav.
2. Nesplnená úloha zostáva pri pôvodnom dátume, kým ju používateľ sám nepresunie.
3. Potvrdené vymazanie odstráni úlohu a upraví príslušné počty.

## 4. EP-03 – Gym plán

### US-07 – Správa denného tréningu

Ako používateľ chcem vytvoriť tréning na deň, aby som si dopredu pripravil cvičenie.

**Akceptačné kritériá:**

1. Tréning má povinný názov, dátum a voliteľnú poznámku; nový tréning je nedokončený.
2. Na rovnaký deň nemožno uložiť druhý tréning; používateľ dostane možnosť otvoriť existujúci.
3. Názov a poznámku možno upraviť.
4. Deň bez tréningu je platný a nevyžaduje náhradný záznam.

### US-08 – Správa cvikov

Ako používateľ chcem zostaviť zoznam cvikov, aby som vedel, čo a v akom poradí odcvičiť.

**Akceptačné kritériá:**

1. Cvik patrí konkrétnemu tréningu a má názov, kladný celočíselný počet sérií a opakovaní.
2. Plánovaná hmotnosť v kg je voliteľná; zadaná hodnota musí byť číslo väčšie alebo rovné nule.
3. Cvik možno pridať, upraviť a po potvrdení vymazať.
4. Poradie cvikov sa zachová po opätovnom otvorení; možno ho zmeniť podľa pravidla S-P2.
5. Vymazanie cviku neodstráni tréning ani ostatné cviky.

### US-09 – Dokončenie a vymazanie tréningu

Ako používateľ chcem tréning označiť za dokončený alebo ho zrušiť, aby plán odrážal aktuálny stav.

**Akceptačné kritériá:**

1. Dokončenie tréningu sa zobrazí v dennom aj týždennom pohľade.
2. Stav možno vrátiť na nedokončený podľa pravidla S-P1.
3. Potvrdené vymazanie tréningu odstráni aj jeho cviky; potvrdenie upozorní na tento dôsledok.
4. Úlohy, aktivity a jedlá daného dňa zostanú zachované.

## 5. EP-04 – Meal plán

### US-10 – Pridanie jedla

Ako používateľ chcem naplánovať jedlá na deň, aby som mal prehľad o zamýšľanom stravovaní.

**Akceptačné kritériá:**

1. Jedlo má povinný názov, dátum a typ: raňajky, obed, večera alebo snack.
2. Poznámka a platný miestny čas sú voliteľné.
3. Na deň možno pridať viac jedál aj rovnakého typu vrátane viacerých snackov.

### US-11 – Úprava a vymazanie jedla

Ako používateľ chcem meniť naplánované jedlá, aby som prispôsobil plán svojim potrebám.

**Akceptačné kritériá:**

1. Možno upraviť názov, typ, poznámku a čas; voliteľné polia možno vyprázdniť.
2. Potvrdené vymazanie odstráni iba vybrané jedlo a aktualizuje jeho počet v prehľadoch.
3. Úprava nevytvára duplicitný záznam jedla.

## 6. EP-05 – Týždenný a mesačný prehľad

### US-12 – Týždenný prehľad

Ako používateľ chcem vidieť plány na týždeň, aby som sa orientoval v najbližších povinnostiach.

**Akceptačné kritériá:**

1. Prehľad obsahuje sedem dní od pondelka do nedele a označené dátumy.
2. Pri každom dni zobrazuje počet aktivít, počet splnených a všetkých úloh, názov a stav tréningu a počet jedál.
3. Deň bez obsahu zobrazuje nulové počty a neprítomnosť tréningu.
4. Možno prejsť na predchádzajúci a nasledujúci týždeň aj cez hranicu mesiaca či roka.

### US-13 – Mesačný prehľad

Ako používateľ chcem vidieť mesiac v kalendári, aby som vedel, ktoré dni už mám naplánované.

**Akceptačné kritériá:**

1. Kalendár zobrazuje správne dátumy vybraného mesiaca vrátane priestupného februára.
2. Pri dňoch s obsahom rozlišuje značky aktivít, úloh, tréningu a jedál.
3. Po vymazaní posledného záznamu kategórie príslušná značka zmizne.
4. Možno prechádzať medzi susednými mesiacmi aj cez hranicu roka.

### US-14 – Otvorenie a úprava dňa z prehľadu

Ako používateľ chcem z prehľadu otvoriť deň, aby som mohol jeho plán doplniť.

**Akceptačné kritériá:**

1. Výber dátumu v týždni alebo mesiaci otvorí presne tento denný plán.
2. Možno pridať a upraviť obsah aj v budúcom dni.
3. Po návrate do prehľadu sa zobrazia aktuálne uložené hodnoty bez druhého zadávania.
4. Prvé otvorenie obdobia vychádza zo zvoleného dňa podľa pravidla S-P3.

## 7. EP-06 – Widget „Dnes“

### US-15 – Pridanie a zobrazenie widgetu

Ako používateľ chcem mať dnešné úlohy na ploche telefónu, aby som ich videl bez otvorenia aplikácie.

**Akceptačné kritériá:**

1. Widget možno pridať cez výber widgetov v podporovanom Android launcheri.
2. Zobrazuje dnešný dátum, počet splnených a všetkých dnešných úloh a nesplnené úlohy podľa dostupného priestoru.
3. Obsah sa prispôsobí podporovaným veľkostiam bez prekrývania ovládacích prvkov.
4. Pri nulovom počte úloh zobrazí „Na dnes nemáš žiadne úlohy“ a odkaz na denný plán; pri všetkých splnených úlohách zachová správne počty.

### US-16 – Otvorenie aplikácie z widgetu

Ako používateľ chcem z widgetu otvoriť úlohu alebo dnešný plán, aby som mohol pokračovať v plánovaní.

**Akceptačné kritériá:**

1. Klepnutie na hlavičku alebo odkaz na denný plán otvorí dnešok.
2. Klepnutie na existujúcu úlohu otvorí jej detail.
3. Ak bola úloha medzičasom vymazaná, aplikácia oznámi jej nedostupnosť a umožní prejsť na dnešný plán bez pádu.

### US-17 – Splnenie úlohy vo widgete

Ako používateľ chcem splniť úlohu priamo vo widgete, aby som nemusel otvárať aplikáciu.

**Akceptačné kritériá:**

1. Ovládanie splnenia je odlíšené od otvorenia detailu a uloží stav úlohy ako splnený.
2. Po úspešnej zmene sa vyžiada obnova všetkých inštancií widgetu; úloha zmizne zo zoznamu nesplnených a počty sa upravia.
3. Aplikácia po otvorení zobrazuje rovnaký stav a správne súhrny.
4. Opakovaná požiadavka na splnenie tej istej úlohy ju znovu neotvorí ani nezvýši počet úloh.
5. Neúspešná zmena sa neprezentuje ako uložená a používateľ dostane informáciu o chybe.

### US-18 – Obnova widgetu

Ako používateľ chcem obnovovať widget, aby som videl aktuálne úlohy aj po zmene dátumu.

**Akceptačné kritériá:**

1. Po uložení zmeny úlohy v aplikácii sa vyžiada obnova widgetov.
2. Ručné obnovenie načíta údaje pre aktuálny miestny dátum a funguje offline.
3. Periodická obnova takisto vyberá aktuálny deň; nepredpokladá sa presný čas spustenia Androidom.
4. Po reštarte telefónu a následnej obnove sa zobrazia zachované údaje pre aktuálny deň.
5. Pri viacerých inštanciách sa po ich obnove zobrazujú rovnaké počty nad spoločnými údajmi.

## 8. EP-07 – Spoľahlivé údaje a spoločné pravidlá

### US-19 – Zachovanie údajov offline

Ako používateľ chcem mať plány uložené v telefóne, aby som ich mohol používať bez internetu.

**Akceptačné kritériá:**

1. V režime bez pripojenia možno vytvárať, upravovať a mazať všetky druhy záznamov a používať prehľady aj widget.
2. Po zatvorení aplikácie a reštarte telefónu zostanú zachované polia, dátumy, stavy a vzťahy tréningu s cvikmi.
3. Opakované otvorenie obrazoviek nevytvára duplicitné záznamy.
4. Používateľské informácie uvádzajú, že po odinštalovaní alebo strate telefónu nie je obnova dát garantovaná.

### US-20 – Validácia, potvrdenia a chyby

Ako používateľ chcem rozumieť neplatným vstupom a chybám, aby som vedel, či sa môj plán uložil.

**Akceptačné kritériá:**

1. Neplatné vstupy sa neuložia: názov po trim musí mať 1–120 Unicode code points, poznámka najviac 2 000, dátum 2026-01-01 až 2100-12-31, platný miestny čas s presnosťou na minúty, série/opakovania celé 1–999 a hmotnosť null alebo 0–999,99 kg s najviac dvoma desatinnými miestami.
2. Chybová informácia označí problém a umožní vstup opraviť.
3. Každé vymazanie vyžaduje potvrdenie a jeho zrušenie zachová pôvodné údaje.
4. Pri zlyhaní zápisu sa zobrazí chyba; pri opätovnom načítaní sa zobrazí skutočne uložený stav.
5. Neúspešná operácia nezanechá čiastočne vymazaný tréning s osamotenými cvikmi.

### US-21 – Konzistentné dátumy a miestne časy

Ako používateľ chcem, aby položky zostali pri zadaných dňoch a časoch, aby sa mi plán svojvoľne neposúval.

**Akceptačné kritériá:**

1. Zmena časového pásma neprepočíta dátumy ani plánované miestne časy uložených položiek.
2. Dnešok sa vyhodnocuje podľa aktuálneho miestneho dátumu telefónu; widget ho použije pri najbližšej obnove.
3. Týždenný a mesačný prehľad priraďujú položky podľa uloženého dátumu vrátane prelomu roka a priestupného dňa.

## 9. Spoločná definícia dokončenia

Príbeh je hotový, keď sú splnené jeho vlastné aj príslušné spoločné kritériá, prešiel overením hlavného postupu a relevantných chybových stavov a jeho zmeny sa správne premietajú do všetkých dotknutých pohľadov. Widget sa overuje aj na fyzickom telefóne v podporovanom launcheri. Implementácia ani testovanie príbehov sa vytvorením tohto dokumentu nepovažujú za vykonané.
