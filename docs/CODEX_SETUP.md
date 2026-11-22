# Príprava Runory pre Codex

Kontrola: 22. 11. 2026, Windows/PowerShell. Aplikácia sa touto prípravou
neimplementuje. Produktové dokumenty a rozsah ostávajú nezmenené.

## Konfigurácia a postup

- `AGENTS.md` smeruje implementačné požiadavky na lokálny skill `implement`.
- `.agents/skills/implement/SKILL.md` riadi jeden krok z DESIGN §12.
- `.agents/agents/implementer.md` a `verifier.md` obsahujú pokyny a formáty
  reportov, bez pôvodných nekompatibilných modelových a nástrojových polí.
- `.codex/agents/implementer.toml`: `gpt-6.2-sol`, reasoning `high`.
- `.codex/agents/verifier.toml`: `gpt-6.2-astra`, reasoning `high`.
- `.codex/config.toml` povoľuje agentov a najviac štyri otvorené podriadené
  kontexty (implementácia, overenie, oprava, opätovné overenie). Samotný
  postup vykonáva roly postupne, nie súbežne.

Modely a podporu `high` potvrdil lokálny katalóg
`codex debug models --bundled` v Codex CLI `0.171.0-alpha.13` a ponuka
subagentov v tejto relácii. Nie je to vykonanie implementačnej pipeline ani
záruka budúcej dostupnosti účtu. Ak model nebude dostupný, postup sa zastaví
s vysvetlením; nesmie potichu použiť iný model.

Codex načítava projektovú konfiguráciu v dôveryhodnom projekte. Po pridaní
profilov začni nový chat v tomto projekte a skontroluj dostupnosť subagentov.
Nemeň globálnu konfiguráciu ani bezpečnostné nastavenia. Pri rozhraní bez výberu
vlastného profilu skill výslovne odovzdá pokyny a model do `spawn_agent`.

Implementer aj každý verifier začínajú bez histórie rodiča
(`fork_turns="none"`). Verifier dostane iba kontrakt, rozsah, report a úplný
snímok zmien vrátane nových súborov. Kód si prečíta a testy spustí sám.
Má zákaz opráv; nejde o osobitný read-only sandbox, oprávnenia dedí od rodiča.
Najviac 3 implementačné pokusy na fázu a 2 overovacie kolá na celý priechod.
Reporty a krátky log sa ukladajú do `reports/implementation/<run-id>/`.

Príklad budúceho zadania (až po príprave prostredia):

```text
Použi $implement s dokumentom DESIGN.md a implementuj iba krok 1.
Zachovaj implementer → nezávislý verifier, oddelené kontexty a reporty.
```

`$implement` je odkaz na zručnosť Codexu, nie shellový príkaz ani
neexistujúci `/implement`. Po dokončení kroku sa ďalší nespúšťa automaticky.

## Git a obsah prípravného commitu

Pri vstupnej kontrole bola vetva `master` bez commitov, index prázdny,
všetky projektové súbory nesledované a žiadny Git remote nakonfigurovaný.
Prípravný commit zahŕňa šesť pôvodných produktových dokumentov bez zmeny,
upravené pokyny rolí/skill a pridané `AGENTS.md`, `.gitignore`, tento záznam
a natívne profily Codexu. Východiskový commit umožní uložiť BASE SHA a porovnávať
neskoršiu implementáciu. Žiadny aplikačný zdroj, wrapper ani APK sa teraz netvorí.

Pred commitom skontroluj explicitný zoznam súborov a staged diff; nepridávaj
celý priečinok naslepo. `.gitignore` vylučuje lokálne Android/Gradle súbory,
výstupy, lokálne prostredie, autentifikáciu a podpisové materiály.
Pred každou implementáciou musí byť pracovný strom čistý. Nič nepushuj.

## Overenie prostredia

| Predpoklad | Zistenie pri príprave | Čo zostáva |
| --- | --- | --- |
| JDK 17 | Nenájdený na PATH ani v preverovaných štandardných umiestneniach. `java -version` aj `javac -version` = 1.8.0_341; JAVA_HOME smeruje na JDK 8. | Nainštalovať alebo sprístupniť JDK 17, nastaviť JAVA_HOME a PATH; overiť obe verzie. |
| Android SDK | `ANDROID_HOME` a `ANDROID_SDK_ROOT` nenastavené; `adb` a `sdkmanager` nie sú na PATH, bežné SDK priečinky neexistujú. | Sprístupniť SDK, platformu Android 36, kompatibilné build tools a platform-tools. |
| Android Studio/JBR | V bežných Program Files a LocalAppData umiestneniach nenájdené. | Android Studio je možná cesta k SDK; jeho existencia nenahrádza overenie JDK 17. |
| Emulátory API 26/36 | Bez SDK/adb ich dostupnosť nebolo možné overiť. | Pripraviť oba obrazy a zariadenia podľa DESIGN D-14 a §11.6. |
| Fyzický telefón API ≥26 | Neoverené, adb nedostupné. | Pripojiť testovací telefón pre povinné widgetové/reštartové protokoly. |
| Gradle wrapper a build | Projekt ešte nemá wrapper ani aplikačný modul. | Vytvorí až implementačný krok 1; build/testy zatiaľ NOT_RUN. |

Kontrola zahŕňala PATH, premenné JAVA_HOME/ANDROID_HOME/ANDROID_SDK_ROOT,
JavaSoft register a štandardné priečinky Java, Android, Android Studio/JBR,
Eclipse Adoptium, Microsoft a používateľské `.jdks`. Nešlo o úplné prehľadanie
všetkých diskov; neštandardná inštalácia môže existovať inde. Žiadne nástroje
sa neinštalovali a systémové premenné sa nemenili.

Po sprístupnení nástrojov over vo vlastnom prostredí:

```powershell
java -version
javac -version
Get-Command java,javac,adb,sdkmanager
sdkmanager --list_installed
adb devices -l
```

Po vytvorení wrappera spúšťaj príkazy DESIGN §11.4 cez `./gradlew.bat`.
Inštrumentované testy zopakuj na oboch požadovaných API. Chýbajúca sieť pri
prvom resolve závislostí, SDK alebo zariadenie znamenajú NOT_RUN s dôvodom.
Úplné prevzatie MVP vyžaduje všetky AC a manuálne protokoly podľa DESIGN;
táto príprava nepreukazuje build ani funkčnosť aplikácie.

## Zdroje konfigurácie

Kontroly prípravy: tri TOML súbory sa úspešne parsovali cez Python `tomllib`;
`codex app-server --strict-config --print-startup-config` skončil s exit kódom 0.
SHA-256 všetkých šiestich produktových dokumentov sa zhodujú so vstupom.
Overené boli odkazy na roly, jednoduché YAML frontmatter polia zručnosti
a ignorovanie lokálnych/citlivých výstupov. Základná kontrola vzorov tajomstiev
nenašla zhodu v súboroch projektu. Oficiálny `quick_validate.py` nebolo možné
spustiť pre chýbajúci PyYAML v pribalenom Pythone; jednoduché polia a pravidlá
frontmatter boli preto skontrolované samostatne štandardnou knižnicou.
Agenti ani Android build sa v prípravnej fáze nespúšťali.

Overené voči oficiálnemu manuálu Codexu a lokálnej CLI nápovede:
[Subagents](https://learn.chatgpt.com/docs/agent-configuration/subagents),
[Configuration Reference](https://learn.chatgpt.com/docs/config-file/config-reference).
Natívne profily sú samostatné TOML v `.codex/agents/`; staré Markdown definície
s `model: sonnet/opus` a `tools: Read, Bash, ...` sa ako profily Codexu nepoužívajú.
