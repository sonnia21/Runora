# Runora

**Tvoj deň, zapísaný do vlastnej kroniky.**

Runora je Android aplikácia na osobné plánovanie, ktorá spája každodenné povinnosti, tréningy a jedlá do jedného prehľadného denníka. Pomáha naplánovať si deň bez prepínania medzi viacerými aplikáciami.

Vzhľad čerpá z atmosféry fantasy kníh: jemný pergamen, tmavý atrament, smaragdové akcenty a knižná typografia. Moderné ovládanie dopĺňa svetlý a tmavý režim podľa nastavenia telefónu.

## Čo už Runora dokáže

- **Denný plán:** výber dátumu a prehľad aktivít, úloh, tréningu a jedál na jednom mieste.
- **Časové aktivity:** vytvorenie, úprava, presun na iný deň a vymazanie; zobrazenie podľa času začiatku.
- **To-do list:** denné úlohy, označenie splnenia, opätovné otvorenie a ručný presun na iný dátum.
- **Tréningový plán:** jeden tréning na deň, vlastné cviky, série, opakovania, voliteľná hmotnosť a zmena poradia cvikov.
- **Plán jedál:** raňajky, obed, večera a snacky s voliteľným časom a poznámkou.
- **Offline používanie:** údaje sa ukladajú priamo v telefóne a zostávajú zachované po zatvorení aplikácie.

Na používanie netreba účet ani internet. Plánovať možno dni od **1. januára 2026 do 31. decembra 2100**.

## Stav projektu

Runora je vo vývoji. Dokončené sú **kroky 1–5 z 8**; celé MVP ešte nie je hotové.

| Oblasť | Stav |
| --- | --- |
| Základ aplikácie a lokálna databáza | Hotové |
| Vizuálna téma a spoločné komponenty | Hotové |
| Denné aktivity a úlohy | Hotové |
| Tréningy, cviky a jedlá | Hotové |
| Týždenný a mesačný prehľad | Plánované – krok 6 |
| Widget „Dnes“ na domovskú obrazovku | Plánovaný – krok 7 |
| Záverečné doladenie a odovzdanie MVP | Plánované – krok 8 |

Týždenný a mesačný prehľad umožnia prezerať existujúce denné plány v širšom kontexte. Widget sprístupní dnešné úlohy a ich splnenie priamo na ploche telefónu.

## Technológie

Aplikácia je vytvorená natívne pre Android v **Kotline**. Rozhranie používa **Jetpack Compose a Material 3**, lokálne údaje ukladá **Room nad SQLite**. Stav obrazoviek spravujú **ViewModel, Coroutines a Flow**.

Podporovaný je **Android 8.0 a novší (API 26+)**. Projekt používa JDK 17, Android SDK 36 a Gradle wrapper; konkrétne verzie závislostí sú v [gradle/libs.versions.toml](gradle/libs.versions.toml).

## Spustenie projektu

1. Naklonuj repozitár:

   ```powershell
   git clone https://github.com/sonnia21/Runora.git
   cd Runora
   ```

2. Otvor koreň projektu v Android Studio, sprístupni JDK 17 a Android SDK 36 a nechaj dokončiť synchronizáciu Gradle.
3. Vyber telefón alebo emulátor s Androidom 8.0 alebo novším a spusti modul `app`.

Debug APK možno zostaviť aj z koreňa projektu vo Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

Výsledok bude v `app/build/outputs/apk/debug/app-debug.apk`. Prvé stiahnutie vývojových závislostí vyžaduje internet; samotná aplikácia funguje offline.

## Súkromie a rozsah MVP

Plány zostávajú lokálne v telefóne. MVP neobsahuje cloudovú synchronizáciu, zdieľanie plánov, AI generovanie, počítanie kalórií ani notifikácie. Po odinštalovaní aplikácie alebo strate telefónu nie je obnova údajov garantovaná.

## Dokumentácia

- [Projekt a rozsah MVP](project.md)
- [Iniciatíva a cieľ produktu](INITIATIVE.md)
- [Epiky](EPICS.md)
- [Používateľské príbehy](USER_STORIES.md)
- [Funkčná špecifikácia](SPEC.md)
- [Dizajn a implementačný kontrakt](DESIGN.md)
- [Pokyny pre vývoj v Codexe](AGENTS.md)
