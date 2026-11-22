# Runora v Codexe

Produktový kontrakt je v `DESIGN.md` a `SPEC.md`; poradie autority určuje
DESIGN §1. Dokumenty `project.md`, `INITIATIVE.md`, `EPICS.md` a
`USER_STORIES.md` zachovaj. Táto konfigurácia nemení produkt ani jeho rozsah.

Pri požiadavke implementovať Runoru použi `.agents/skills/implement/SKILL.md`.
Deleguj implementáciu a následné nezávislé overenie dvom oddeleným agentom;
orchestrátor iba pripravuje zadania, zbiera dôkazy a smeruje opravy.
Príprava konfigurácie alebo dokumentácie sama osebe nespúšťa implementáciu.

- Jeden priechod = jeden krok z DESIGN §12. Skontroluj predchádzajúce kroky,
  neskoršie neimplementuj. Chýbajúce číslo znamená prvý nedokončený krok,
  ktorý možno doložiť stavom kódu a reportmi (v prázdnom projekte krok 1).
- Použi nové kontexty bez zdedenia histórie; pri `spawn_agent` nastav
  `fork_turns="none"`. Verifier nikdy nesmie byť autorom overovaného kódu.
- Natívne profily sú v `.codex/agents/*.toml`, pokyny rolí v
  `.agents/agents/*.md`. Ak nástroj nevie zvoliť vlastný profil, odovzdaj
  pokyny roly explicitne a nastav model/effort podľa TOML. Nedostupný model
  oznám; nezamieňaj ho potichu ani nenahrádzaj verifiera orchestrátorom.
- Limity: najviac 3 implementačné pokusy v jednej fáze a 2 overovacie kolá
  na priechod. Podrobný postup a reporty určuje skill.
- Agenti pracujú postupne v spoločnom workspace. Iba implementer mení kód;
  verifier ho neopravuje. Zdieľaný workspace nie je zdieľaný kontext.
- Vo Windows používaj PowerShell a po vytvorení wrappera `./gradlew.bat`.
  Build/test príkazy a požadované zariadenia určuje DESIGN §11.
  Chýbajúci nástroj alebo zariadenie = NOT_RUN s dôvodom, nikdy PASS.
- Necommituj tajomstvá, `local.properties`, lokálne SDK cesty, podpisové
  kľúče ani build výstupy. Bez výslovného zadania nepushuj ani nepublikuj.

Stav pripravenosti prostredia a príklad spustenia: `docs/CODEX_SETUP.md`.
