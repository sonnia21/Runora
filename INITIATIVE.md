# Runora – INITIATIVE

## 1. Identifikácia

- **ID:** INIT-01
- **Názov:** Plánovanie povinností, tréningov a jedál na jednom mieste.
- **Stav:** Definované MVP, pripravené na implementáciu; zatiaľ neimplementované.
- **Zdroj rozsahu:** [project.md](project.md).
- **Rozpracovanie:** [EPICS.md](EPICS.md) a [USER_STORIES.md](USER_STORIES.md).

## 2. Problém a cieľoví používatelia

Ľudia, ktorí si plánujú povinnosti, tréningy a jedlá v oddelených nástrojoch, nemajú na jednom mieste prehľad o svojom dni a nadväzujúcich plánoch na týždeň a mesiac.

Iniciatíva sa zameriava na jednotlivcov s Android telefónom, najmä študentov a pracujúcich ľudí, ktorí si chcú sami organizovať každodenné povinnosti, pohyb a stravovanie.

## 3. Cieľ a očakávaná hodnota

Umožniť používateľovi zostaviť osobný denný plán a získať nad ním týždenný a mesačný prehľad bez opakovaného zadávania tých istých údajov. Dnešné úlohy má mať dostupné aj cez widget na domovskej obrazovke.

Očakávaným prínosom je jednoduchšia orientácia v plánoch a menšia potreba prepínať medzi nástrojmi. Ide o očakávaný výsledok, ktorý treba overiť s používateľmi.

## 4. Rozsah MVP

| Oblasť | Výsledok pre používateľa | Epik |
| --- | --- | --- |
| Denný plán | Vyberie dátum, naplánuje časové aktivity a vidí všetky sekcie dňa. | EP-01 |
| To-do list | Spravuje úlohy, mení dátum a sleduje ich splnenie. | EP-02 |
| Gym plán | Naplánuje jeden tréning na deň vrátane cvikov a označí ho za dokončený. | EP-03 |
| Meal plán | Naplánuje viac jedál na deň a upraví ich podľa potreby. | EP-04 |
| Týždeň a mesiac | Prezerá súhrny existujúcich plánov a otvára detail dňa. | EP-05 |
| Widget | Prezerá dnešné úlohy a označuje ich za splnené priamo na ploche. | EP-06 |
| Spoľahlivosť dát | Používa plánovač offline a nájde uložené údaje aj po reštarte. | EP-07 |

Všetky uvedené oblasti patria do MVP vrátane widgetu. Poradie realizácie v dokumente epikov predstavuje závislosti pri vývoji, nie vyradenie neskorších oblastí z MVP.

## 5. Čo je mimo rozsahu

Rozsah výnimiek preberá táto iniciatíva z aktuálneho `project.md`:

- Účty, cloudová synchronizácia, export a obnova zálohy: odkladá sa správa identity, prenos a riešenie konfliktov dát.
- Zdieľanie plánov a chat: prvá verzia rieši osobnú organizáciu.
- AI generovanie obsahu: hodnotu plánovania možno overiť ručným zadávaním.
- Kalórie, makrá, databázy jedál, recepty a nákupné zoznamy: išlo by o ďalší rozsiahly produktový celok.
- Katalóg cvikov, videá, tréningové štatistiky a záznam jednotlivých sérií: prvá verzia rieši plán tréningu.
- Opakovania, šablóny a automatické presúvanie úloh: pridávajú pravidlá a výnimky.
- Notifikácie a pripomienky: vyžadujú samostatné plánovanie upozornení.
- Externé integrácie, iOS, web, platby, reklamy a gamifikácia: neprispievajú k prvému overeniu hlavnej hodnoty na Androide.
- Samostatné gym, meal a mesačné widgety a pokročilé prispôsobenie: MVP obsahuje základný widget „Dnes“.

## 6. Predpoklady a otvorené rozhodnutia

- **Rozhodnutie I-P1/D-02:** Jeden používateľ používa aplikáciu na jednom telefóne bez registrácie; údaje zostávajú lokálne bez synchronizácie.
- **Rozhodnutie I-P2/D-03:** Týždenné a mesačné plánovanie je plánovanie konkrétnych dní dopredu; samostatné ciele bez dátumu nie sú v MVP.
- **Predpoklad I-P3:** Jednoduchý spoločný plánovač bude cieľovej skupine užitočný; zatiaľ nejde o potvrdený výsledok výskumu.
- **Rozhodnutie D-01/D-14:** Android od API 26, overenie na API 26 a API 36 plus fyzický telefón pre widget. Úplný register implementačných rozhodnutí je v [DESIGN.md](DESIGN.md).
- **Otvorené rozhodnutie:** Termín, kapacita tímu a rozpočet nie sú zadané; tento dokument ich neodhaduje.

## 7. Podmienky dokončenia a overenie hodnoty

Iniciatíva je funkčne dokončená, keď sú splnené akceptačné kritériá všetkých príbehov MVP a používateľ dokáže offline naplánovať deň, zmeniť údaje, označiť úlohu aj tréning za hotové, prezerať prehľady a používať widget nad rovnakými údajmi. Uložené údaje zostávajú zachované po zatvorení aplikácie aj reštarte telefónu.

**Návrh overenia hodnoty, nie schválený záväzok:** Uskutočniť dvojtýždňový pilot s 5–10 ľuďmi. Sledovať, či si bez pomoci vytvoria plán, opakovane sa k aplikácii vracajú a hodnotia spoločný prehľad ako užitočný. Spätnú väzbu zbierať rozhovormi; analytický systém sa týmto nepridáva do MVP. Číselné ciele úspechu stanoviť pred pilotom.

## 8. Hlavné riziká

| Riziko | Ako ho riešiť |
| --- | --- |
| Príliš veľa funkcií v prvej verzii | Zachovať jednoduché ručné zadávanie a uvedené non-goals. |
| Rozdielne údaje v prehľadoch a widgete | Použiť spoločný zdroj dát a overiť zmeny naprieč obrazovkami. |
| Oneskorená obnova widgetu na pozadí | Poskytnúť ručné obnovenie a negarantovať aktualizáciu presne o polnoci. |
| Strata telefónu alebo odinštalovanie | Jasne uviesť, že obnova dát nie je v MVP garantovaná. |
