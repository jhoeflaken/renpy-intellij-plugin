---
sessionId: f9670e3a-101a-4dc8-80f2-0ddc177fc0b5
---

# Requirements

### Overview & Goals
Het doel is om de productiviteit en gebruikerservaring van visual novel-ontwikkelaars maximaal te verhogen door:
1. Een **New Project Wizard** te bieden waarmee binnen enkele seconden een functioneel en gestructureerd Ren'Py-project kan worden opgezet.
2. Het contextuele **"New" (sub)menu** in het IDE-projectoverzicht uit te breiden met alle relevante Ren'Py-bestanden (`.rpy`, `.rpym`, `_ren.py`), gespecialiseerde templates (screens, modules, dialoog) en verhaaldocumentatie (`.md` outlines en character sheets).
3. Snelle **folder scaffolding** te ondersteunen voor standaard Ren'Py-mappen (`game/`, `images/`, `audio/`, `gui/`, `tl/`).

### Scope
- **In Scope:**
  - Registratie en herkenning van Ren'Py extensies: `.rpy`, `.rpym`, `_ren.py`.
  - `CreateFileFromTemplateAction` implementatie voor Ren'Py bestanden en Markdown documentatie in `NewGroup`.
  - `DirectoryProjectGenerator` en `ModuleBuilder` voor een interactieve New Project Wizard in JetBrains IDEs (PyCharm en IntelliJ Platform).
  - Templates voor Standard Visual Novel, Minimal Project, Screens, Modules en Story/Character Markdown bestanden.
  - Automatische initialisatie van standaard projectmappen (`game/audio`, `game/images`, `game/gui`, `game/tl`) en configuratiebestanden (`options.rpy`, `script.rpy`, `README.md`, `.gitignore`).
  - Bijwerken van `docs/implementatieplan-volledige-renpy-plugin.md` door de New Project Wizard en contextuele menu-items expliciet op te nemen in de sprintplanning (Sprint 1 en Sprint 2) met directe verwijzing naar `add-project-wizard-and-new-menu.md`.
- **Out of Scope:**
  - Externe grafische drag-and-drop visual novel editors.
  - Binaire assetbewerking (afbeeldingen/audio-editors binnen de IDE).

### User Stories
- **Als visual novel-ontwikkelaar** wil ik via een "New Project" wizard direct een nieuw Ren'Py-project kunnen aanmaken, zodat ik zonder handmatige boilerplate meteen kan beginnen met schrijven en coderen.
- **Als schrijver/programmeur** wil ik via het "New..." menu direct nieuwe `.rpy`-scripts, screens, modules (`.rpym`), Python-scripts (`_ren.py`) en story-outlines (`.md`) kunnen aanmaken met een nuttige beginstructuur.
- **Als ontwikkelaar** wil ik dat standaard Ren'Py mappen (`images`, `audio`, `tl`) automatisch worden klaargezet of met één klik worden gegenereerd, zodat mijn project voldoet aan de officiële Ren'Py-conventies.

### Functional Requirements
1. **Bestandstype-ondersteuning:**
   - `.rpy`: Ren'Py Script File
   - `.rpym`: Ren'Py Module File
   - `_ren.py`: Ren'Py Python Script File
2. **Contextueel New Menu (`RenPyCreateFileAction`):**
   - Onderdeel van het `NewGroup`-actiemenu in de projectboom.
   - Sjablonen:
     - *Ren'Py Script*: standaard scriptbestand met label en basisdialoog.
     - *Ren'Py Screen*: template met `screen` definitie en UI layout.
     - *Ren'Py Module*: `.rpym` template voor herbruikbare modules.
     - *Ren'Py Python File*: `_ren.py` voor pure Python logica binnen Ren'Py.
     - *Story Outline / Script Notes*: Markdown template voor verhaallijnen en hoofdstukindelingen.
     - *Character Sheet*: Markdown template voor personage-eigenschappen, sprites en stemacteurs.
3. **New Project Wizard (`RenPyProjectGenerator`):**
   - Keuze uit templates:
     - *Standard VN Project*: inclusief `game/script.rpy`, `game/options.rpy`, `game/screens.rpy`, `game/gui.rpy`, asset-mappen, `README.md` en `.gitignore`.
     - *Minimal Game*: minimale opzet met enkel `game/script.rpy`, `game/options.rpy` en basismappen.
   - Projectinstellingen: Speltitel, Auteur, SDK-pad selectie/detectie.
   - Automatische aanmaak van de standaard mappenstructuur (`game/`, `game/images/`, `game/audio/`, `game/gui/`, `game/tl/`).
4. **Scaffolding Actie:**
   - Snelle actie in het contextmenu om ontbrekende standaard asset- en taalmappen aan te maken.

### Non-Functional Requirements
- **Snelheid:** Aanmaken van bestanden en projecten verloopt direct en synchroon zonder vertraging van de IDE-interface.
- **Offline beschikbaarheid:** Alle templates zijn gebundeld in de plugin resources en vereisen geen netwerkverbinding.
- **Platformonafhankelijkheid:** Werkt naadloos op Windows, macOS en Linux.

# Technical Design

### Current Implementation
- `plugin.xml` registreert momenteel enkel het `.rpy` extensie-bestandstype (`RenpyFileType`).
- Er is nog geen implementatie van `DirectoryProjectGenerator`, `ModuleBuilder` of `CreateFileFromTemplateAction`.
- Het contextmenu bevat nog geen Ren'Py-specifieke opties voor bestands- of projectcreatie.

### Key Decisions
1. **Gebruik van `CreateFileFromTemplateAction` en IntelliJ File Templates:**
   - We gebruiken het officiële IntelliJ template-mechanisme (`fileTemplates/internal/*.ft`). Dit zorgt ervoor dat templates herbruikbaar zijn, variabelen ondersteunen (zoals `${NAME}`) en gebruikers desgewenst via IDE Settings templates kunnen aanpassen.
2. **`DirectoryProjectGenerator` & `ModuleBuilder` voor maximale IDE-dekking:**
   - Implementeer `DirectoryProjectGenerator<RenPyProjectSettings>` (cruciaal voor PyCharm) en registreer een module type / builder voor IntelliJ IDEA.
3. **Contextuele zichtbaarheid:**
   - In het contextmenu van de Project View worden Ren'Py-acties prominent getoond wanneer de geselecteerde map zich binnen een Ren'Py-project of `game/`-directory bevindt.

### Proposed Changes & Components
- **File Types:**
  - Uitbreiden van `RenpyFileType` of toevoegen van `RenpyModuleFileType` voor `.rpym` en configuratie voor `_ren.py`.
- **Action Group & Creation (Opgenomen in Sprint 1 van implementatieplan):**
  - `RenPyCreateFileAction` geregistreerd onder `NewGroup` in `plugin.xml`.
  - Templates in `src/main/resources/fileTemplates/internal/`:
    - `RenPy Script.rpy.ft`
    - `RenPy Screen.rpy.ft`
    - `RenPy Module.rpym.ft`
    - `RenPy Python Script._ren.py.ft`
    - `RenPy Story Outline.md.ft`
    - `RenPy Character Sheet.md.ft`
- **Project Wizard & Generation (Opgenomen in Sprint 2 van implementatieplan):**
  - `RenPyProjectGenerator`: verzorgt het aanmaken van de directorystructuur (`game/`, `images/`, `audio/`, `gui/`, `tl/`) en het wegschrijven van de projectbestanden.
  - `RenPyProjectSettingsPanel`: UI voor invoer van speltitel, auteur en SDK-locatie.
  - `RenPyProjectTemplate`: enum met templates (*Standard*, *Minimal*).
- **Roadmap & Sprint Integratie in `docs/implementatieplan-volledige-renpy-plugin.md`:**
  - **Sprint 1 (Essentiële Editor Ondersteuning & Store Indexering):** Contextuele Ren'Py New-menu items, bestandstypes (`.rpym`, `_ren.py`) en file templates (scripts, screens, modules, story/character markdown) worden hier toegevoegd om directe productiviteit tijdens het bewerken te maximaliseren, met een expliciete verwijzing naar `add-project-wizard-and-new-menu.md`.
  - **Sprint 2 (SDK Integratie & Uitvoeringsworkflow - MVP-Gereedheid):** De New Project Wizard (`RenPyProjectGenerator` / `RenPyModuleBuilder`), automatische mappen-scaffolding en SDK-koppeling bij projectcreatie worden hier ondergebracht om een complete, direct uitvoerbare end-to-end ontwikkelcyclus op te leveren, met een expliciete verwijzing naar `add-project-wizard-and-new-menu.md`.

### File Structure
- `src/main/kotlin/io/mayasoft/renpy/actions/RenPyCreateFileAction.kt`
- `src/main/kotlin/io/mayasoft/renpy/project/wizard/RenPyProjectGenerator.kt`
- `src/main/kotlin/io/mayasoft/renpy/project/wizard/RenPyProjectSettings.kt`
- `src/main/kotlin/io/mayasoft/renpy/project/wizard/RenPyProjectSettingsPanel.kt`
- `src/main/kotlin/io/mayasoft/renpy/project/wizard/RenPyProjectTemplate.kt`
- `src/main/resources/fileTemplates/internal/` (alle `.ft` templates)
- `src/main/resources/META-INF/plugin.xml` (registraties van templates, acties en generators)
- `docs/implementatieplan-volledige-renpy-plugin.md` (bijwerken roadmap)

### Architecture Diagram
```mermaid
graph TD
    A[IDE New Project Dialog] -->|Selects Ren'Py Project| B[RenPyProjectGenerator]
    B -->|Configures Settings & SDK| C[RenPyProjectSettings]
    B -->|Applies Template| D[RenPyProjectTemplate]
    D -->|Generates Structure| E[Game Folder: script.rpy, options.rpy, screens.rpy, gui.rpy]
    D -->|Generates Asset Folders| F[images/, audio/, gui/, tl/]
    D -->|Generates Docs| G[README.md, .gitignore]
    
    H[Project View Context Menu] -->|New...| I[RenPyCreateFileAction]
    I -->|Reads Internal Templates| J[fileTemplates/internal/*.ft]
    J -->|Creates| K[New .rpy / .rpym / _ren.py / .md file]
```

### Risks & Mitigations
- **Risico:** Bestaande bestanden overschrijven bij projectcreatie in een niet-lege map.
  - *Mitigatie:* Validatie in `RenPyProjectGenerator` die controleert of de doelmap leeg is of expliciete bevestiging vraagt.
- **Risico:** Verschillen tussen PyCharm en IntelliJ projectcreatie API's.
  - *Mitigatie:* Gebruik van platform-agnostische interfaces (`DirectoryProjectGenerator` compatibel met PyCharm Community/Professional en IntelliJ Platform).

# Testing

### Validation Approach
De verificatie van de wizard en het contextuele menu gebeurt via automatische IDE fixture tests en integratietests.

### Key Scenarios
1. **Bestandscreatie via sjablonen:**
   - Aanmaken van een nieuw `script.rpy` via `RenPyCreateFileAction` levert een geldig parseerbaar `.rpy` bestand op met de juiste startlabels.
   - Aanmaken van `_ren.py` activeert correcte Python injectie / syntax highlighting.
   - Aanmaken van `.md` story outline genereert de verwachte Markdown template-structuur.
2. **Projectcreatie via New Project Wizard:**
   - Genereren van een "Standard Visual Novel" project maakt alle vereiste mappen (`game/images`, `game/audio`, `game/gui`, `game/tl`) en bestanden (`script.rpy`, `options.rpy`, `screens.rpy`, `gui.rpy`, `README.md`, `.gitignore`) aan.
   - Het gegenereerde project wordt direct zonder parserfouten ingeladen en de labelindex indexeert direct het `start` label.
3. **Contextuele zichtbaarheid:**
   - Acties verschijnen op de juiste positie in het `New...` contextmenu binnen een Ren'Py-project.

### Test Changes
- Toevoegen van `RenPyCreateFileActionTest` om template-instantiatie te valideren.
- Toevoegen van `RenPyProjectGeneratorTest` om de gegenereerde directorystructuur en bestandsinhoud te testen.

# Delivery Steps

### ✓ Step 1: Implementeer bestandstypes, file templates en contextuele New-acties (Sprint 1)
Alle bestandstypes, template-acties en sjablonen voor Ren'Py-scripts en markdown-ontwerpen zijn geregistreerd en direct inzetbaar in het IDE-contextmenu.

- Registreer de bestandstypes `.rpym` (Ren'Py Module) en `_ren.py` (Ren'Py Python) naast het bestaande `.rpy` in `plugin.xml` en `RenpyFileType`.
- Implementeer `RenPyCreateFileAction` (subklasse van `CreateFileFromTemplateAction`) met ondersteuning voor pictogrammen, namen en sjablonen.
- Maak interne file templates in `src/main/resources/fileTemplates/internal/` voor:
  - `RenPy Script.rpy.ft` (standaard script met startlabel en basisstructuur)
  - `RenPy Screen.rpy.ft` (screen-definitie met UI-elementen)
  - `RenPy Module.rpym.ft` (modulair script)
  - `RenPy Python Script._ren.py.ft` (pure Python Ren'Py-scripting)
  - `RenPy Story Outline.md.ft` & `RenPy Character Sheet.md.ft` (ontwerpdocumenten voor verhaallijnen en personages)
- Koppel de actie aan de `NewGroup` in het IDE-contextmenu met contextgevoeligheid voor Ren'Py-projectmappen.
- Werk `docs/implementatieplan-volledige-renpy-plugin.md` bij door deze items op te nemen in **Sprint 1: Essentiële Editor Ondersteuning & Store Indexering** met een expliciete verwijzing naar `add-project-wizard-and-new-menu.md`.

### ✓ Step 2: Bouw de New Project Wizard en projectgenerator (Sprint 2)
Ontwikkelaars kunnen via de IDE een compleet nieuw Ren'Py-project initialiseren met de juiste mappenstructuur en sjablonen.

- Implementeer `RenPyProjectGenerator` (`DirectoryProjectGenerator<RenPyProjectSettings>`) voor PyCharm / directory-based IDEs en `RenPyModuleBuilder` voor IntelliJ.
- Voeg project-templates toe (bijv. "Standard Visual Novel" en "Minimal Game") inclusief opties voor speltitel en auteur.
- Bouw de geautomatiseerde mappen- en bestandscaffolding:
  - `game/` root met `script.rpy`, `options.rpy`, `screens.rpy` en `gui.rpy`
  - Asset-mappen `game/images/`, `game/audio/`, `game/gui/` en `game/tl/`
  - Documentatie- en configuratiebestanden: `README.md` en `.gitignore`
- Werk `docs/implementatieplan-volledige-renpy-plugin.md` bij door de wizard en scaffolding op te nemen in **Sprint 2: SDK Integratie & Uitvoeringsworkflow (MVP-Gereedheid)** met een expliciete verwijzing naar `add-project-wizard-and-new-menu.md`.
- Schrijf geautomatiseerde tests om te valideren dat projectgeneratie de complete directorystructuur correct en foutloos aanmaakt.

### ✓ Step 3: Koppel SDK-configuratie, run configurations en folder scaffolding
Nieuwe projecten worden direct voorzien van een gekoppelde SDK, werkende Run Configurations en project-specifieke contextacties.

- Integreer SDK-detectie in de wizard zodat het SDK-pad direct bij projectcreatie kan worden geselecteerd en gevalideerd.
- Genereer automatisch een standaard "Run Game" en "Lint Project" configuratie bij het aanmaken van een nieuw Ren'Py-project.
- Voeg snelle context-acties toe in de projectboom om ontbrekende standaard assetmappen (`audio`, `images`, `gui`, `tl`) met één klik toe te voegen.
- Voeg integratietests toe voor de wizard en contextacties.