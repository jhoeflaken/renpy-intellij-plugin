# Implementatieplan: volledige Ren'Py-plugin voor JetBrains

Status bijgewerkt op 1 december 2026. Dit is een roadmap naar volledige ondersteuning; de onderstaande voortgang beschrijft nauwkeurig wat momenteel is geïmplementeerd en getest, en prioriteert de vervolgstappen op basis van directe ontwikkelaarswaarde en efficiëntie. Het bestaande [uitgebreide Engelstalige plan](renpy_jetbrains_plugin_development_plan.md) blijft beschikbaar als achtergrond; dit document is leidend voor de actuele volgorde en acceptatiecriteria.

De ontwikkelbaseline en teststatus staan in de [versiematrix](versiematrix.md).

## 1. Doel en afbakening

Maak een betrouwbare, native JetBrains-plugin waarmee een maker een Ren'Py-project kan openen, schrijven, begrijpen, navigeren, controleren en uitvoeren zonder de IDE te verlaten. De eerste productdoelgroep is **PyCharm met Python-ondersteuning**. Andere IntelliJ-platformproducten volgen pas nadat hun compatibiliteit en de beschikbaarheid van de Python-plugin expliciet zijn getest.

“Volledig” betekent hier: dekking van de gedocumenteerde taalconstructies en gangbare editor- en SDK-workflows voor een **vastgelegde, geteste versiematrix**; niet het nabouwen van de Ren'Py-engine of ondersteuning voor iedere mogelijke dynamische Python-uitdrukking. Dynamische constructies en gebruikersgedefinieerde statements krijgen een veilige fallback zonder onterechte fouten. Leg buiten de matrix en bekende beperkingen vast in de gebruikersdocumentatie.

Voorgestelde releasegrenzen:

1. **MVP:** bruikbare `.rpy`-editor, basissyntaxis, Python-basisintegratie, basis-editorfuncties (commentaar, haakjes, folding) en draaien/linten van een project via de SDK.
2. **Productief:** projectbrede symbolen (labels, stores, screens), navigatie, completion, inspecties en betrouwbare Python-integratie.
3. **Volledige 1.0:** de complete, versiegebonden taaldekkingsmatrix (screens, ATL, translations, dialogue), SDK-workflows, kwaliteitscriteria en publicatie.
4. **Later:** extra IDE-producten, geavanceerde visualisaties (call/jump graph) en eventuele externe platformspecifieke buildintegraties.

## 2. Huidige voortgang

| Onderdeel | Geïmplementeerd en getest | Nog nodig |
|---|---|---|
| Basis en build | `.rpy`, `.rpym` en `_ren.py`-filetypes geregistreerd, PyCharm 2026.3-build doel, 100% slagende JUnit-tests (220+ tests), gegenereerde JFlex-/Grammar-Kit-code, New Project Wizard en contextuele templates. | Plugin Verifier matrix-validatie, multi-OS rooktests en Marketplace publicatie. |
| Lexer en parser | Logische regels (`RenPyLogicalLineScanner`), fysieke regellezer (`PhysicalLineReader`), inspringing (`RenPyIndentationProcessor`) en tokenmerge (`RenPyTokenMerger`) geïntegreerd met `RenPyParserLexer` en Grammar-Kit parser (`RenPy.bnf`). Volledige grammatica voor core statements, display/audio (`image`, `show`, `hide`, `scene`, `with`, `play`, `stop`, `queue`, `voice`), screens (`screen`, UI-blokken), ATL (`transform`) en meertaligheid (`translate`, `strings`, `style`). | Performance-benchmarks op zeer grote projecten. |
| PSI en symbolen | Volledige PSI voor labels, dialogue, flow control, declaraties, media, screens, transforms en translations. Projectbrede indexen (`RenPyLabelIndex`, `RenPyStoreIndex`, `RenPyScreenIndex`, `RenPyTransformIndex`), referentieresolutie (`RenPyLabelReferenceMixin`, `RenPyStoreReferenceMixin`, `RenPyScreenReferenceMixin`, `RenPyTransformReferenceMixin`) en contextgevoelige autocompletion (`RenPyLabelCompletionContributor`, `RenPyStoreCompletionContributor`, `RenPyScreenCompletionContributor`, `RenPyTransformCompletionContributor`, `RenPyAssetCompletionContributor`). Structure View (`RenPyStructureViewFactory`), Find Usages en veilige Rename Refactoring (`RenPyFindUsagesProvider`, `RenPyRefactoringSupportProvider`), proactieve inspecties (`RenPyUnresolvedLabelInspection`, `RenPyDuplicateLabelInspection`, `RenPyUnresolvedScreenInspection`, `RenPyUnresolvedAssetInspection`). Gutter line markers en documentatiepreviews voor image/audio assets (`RenPyAssetLineMarkerProvider`, `RenPyAssetDocumentationProvider`). | Proactieve inspectie voor onbereikbare labels (`RenPyUnreachableLabelInspection`), Story Call Graph visualisatie. |
| Python | Optionele multi-host injectie (`RenPyPythonInjector`) voor `$`, `python:` en `init python:` (met prioriteit), `if`/`elif`/`while`, menuvoorwaarden, `return`-expressies, dynamische `jump expression`- en `call expression`-doelen, Python-argumentlijsten (met `call(...)`-wrapper) en `define`/`default`-waarden. PyCharm-fixtures testen completion, bronmapping, bewerken, strings, lambda's, multiline met inspringing, `pass`-argumenten en `from`-labels. | Built-in Ren'Py symbolen en fallback-gedrag zonder Python-module verder documenteren. |
| Editor QoL | Syntax highlighting, kleuraanpassingen, lexicale diagnostics via Annotator, line commenter (`#`), paired brace matcher (`()`, `[]`, `{}`), folding builder (labels, menus, python-blokken, condities, transforms, screens, translations, commentaren), `RenPyQuoteHandler`, slimme inspringing/Enter-handler, hover quick documentation (`RenPyDocumentationProvider`), universele media-previews op stringpaden, Screen Language & Actions catalogus, en 'Run Game from Here (Warp to Label)' (`RenPyWarpToLabelAction`). | Built-in Ren'Py symbolen en fallback-gedrag zonder Python-module verder documenteren. |
| SDK-workflows | New Project Wizard (`RenPyProjectGenerator` / `RenPyModuleBuilder`) met resolutieselectie, kleurschema's (15+ presets, Dark/Light theme, accentkleur-kiezer) en volledige GUI-image assets en dynamische kleurtinting (`RenPyColorThemeUtil`). SDK-pad detectie en validatie (`RenPySdkUtil`), persistente SDK-settings (`RenPyProjectSdkSettings`, `RenPySdkConfigurable`) met project view filtering (`*.rpyc`, logs, cache/saves) en live GUI-kleurbeheer. Run Configurations voor starten (`RenPyRunConfigurationProducer`), interactief linten (`RenPyLintConsoleFilter`) en distributie (`RenPyDistributeAction`). Folder scaffolding actie (`RenPyScaffoldFoldersAction`) en GUI-kleurwisselactie (`RenPyChangeGuiColorAction`). | Launcher-integratie via `.edit.py` voor navigatie vanuit de Ren'Py launcher. |
| Documentatie | [Versiematrix](versiematrix.md), [scannervergelijking](scanner-vergelijking.md), [parser-/injectieontwerp](jflex-grammar-kit-proef.md) en actuele `README.md`. | Uitgebreide gebruikersdocumentatie en API hover data. |

De laatste buildcontrole bevestigt dat alle 27 Gradle-taken slagen (`.\gradlew.bat check buildPlugin verifyPluginStructure` 100% groen, 233 tests).

## 3. Architectuur en beslissingen

- **Native platform:** gebruik IntelliJ-language support met lexer, parser, PSI, indexes en editor-extension-points. Houd de kern van logischeregel- en inspringingsverwerking onafhankelijk van de IDE voor optimale testbaarheid en herbruikbaarheid.
- **Lexer en parser:** JFlex en Grammar-Kit zijn geïntegreerd met de bestaande scanner en inspringingsprocessor. De parserlexer verwerkt volledige bestanden; een aparte incrementeel herstartbare lexer verzorgt highlighting. Zie de [scannervergelijking](scanner-vergelijking.md).
- **Blokstructuur:** virtuele `INDENT`/`DEDENT`-tokens, meerdere dedents en EOF werken betrouwbaar in de fixtures.
- **Python-injectie:** gebruik MultiHostInjector voor de geteste fragmenten. Python-statements worden gehost via `RenPyPythonHostMixin` en gemanipuleerd met `RenPyPythonHostManipulator`.
- **Semantiek:** PSI is de bron voor referenties en indexes; geen zware projectscans per toetsaanslag. Respecteer scopes, bestandslokale namen en dynamische expressies.
- **Versies & Stabiliteit:** Ren'Py SDK 8.6.2 en PyCharm 2026.3 als baseline.

## 4. Dekking die 1.0 moet aantonen

| Categorie | Status | Minimaal te dekken constructies |
|---|---|---|
| Structuur en tekst | Gedeeltelijk | Logische regels, inspringing, commentaar, continuaties, strings, escapes, teksttags, interpolatie, dialogue/say-statements. |
| Script en flow | Grotendeels | Labels (inclusief lokale labels en parameters), `jump` (statisch en expressie), `call` (statisch, expressie, `pass`, `from`), `return`, menu's (met keuzes en condities), `if`/`elif`/`else`, `while`. |
| Data en Python | Grotendeels | `define`, `default`, `init`, Python-statements en -blokken, `$`, dynamische expressies, stores en argumentlijsten. |
| Beeld en geluid | Voltooid | `image`, `show`, `hide`, `scene`, `with` transitions, `play`/`stop`/`queue` audio, `voice`. |
| UI en animatie | Voltooid | Screen language (`screen`, `frame`, `vbox`, `hbox`, `text`, `textbutton`, etc.), styles, `transform` en ATL-blokken. |
| Vertaling | Voltooid | `translate`-constructies (`translate <lang> <target>:`, `translate strings:`, `translate style:`, `translate python:`), vertaalde strings (`old`/`new`) en taalbestanden. |
| Extensies | Grotendeels | Creator-defined statements en fallback via `otherStatement`. |

## 5. Mijlpalen en werkpakketten

Volgorde: **0 → 1 → 2 → 3 → 4 → 5 → 6 → 7**.

### 0 — Baseline en technische keuzes
**Voortgang:** Voltooid.
- [x] Leg SDK-versies, PyCharm-builds, besturingssystemen en releasecriteria vast in `versiematrix.md`.
- [x] Herstel `.rpy`-filetype en pluginmetadata, maak build en testsuite werkend.
- [x] Maak de testrunner consistent met JUnit 4/Kotlin-test en bewijs dat alle tests slagen.
- [x] Bouw en valideer spike voor herstartbare highlighting, blokstructuur en Python-embedding.
- [x] Vervang boilerplate-inhoud in `README.md` door actuele plugin-documentatie.

### 1 — Lexer, parser en eerste editor
**Voortgang:** Voltooid.
- [x] Integreer scanner met logische regels, inspringing en tokenmerger.
- [x] Implementeer `ParserDefinition`, bestand/PSI en grammatica voor labels, dialogue, menu's, control flow, declaraties en Python-grenzen.
- [x] Registreer syntax-highlighting, color settings page en lexicale annotator.
- [x] Registreer bestandstypes (`.rpy`, `.rpym`, `_ren.py`), interne file templates en contextuele `New...` menu-acties.
- [x] Voeg parser-, lexer-, restart-, action- en IDE-fixturetests toe.
- [x] Implementeer basis-editorfeatures: `Commenter` (`#`), `PairedBraceMatcher` (`()`, `[]`, `{}`), en `FoldingBuilder`.

### 2 — Python en volledige taalstructuur
**Voortgang:** Voltooid.
- [x] Multi-host Python-injectie voor `$`, `python:`, `init python:`, `if`/`elif`/`while`, menuvoorwaarden, returnwaarden, `jump/call expressions`, argumentlijsten en `define`/`default`-waarden.
- [x] Indexeer `define`- en `default`-namen projectbreed via `RenPyStoreIndex` en ondersteun navigatie/completion voor store-variabelen en karakters.
- [x] Breid grammatica en PSI uit met: `image`, `show`, `hide`, `scene`, `with`, `screen`, `transform`/ATL en `translate`.
- [x] Valideer en documenteer gedrag wanneer de Python-module niet beschikbaar is.

### 3 — Projectmodel, navigatie en productieve editor
**Voortgang:** Voltooid.
- [x] Projectbrede indexering, scoping en resolutie voor directe en lokale labels (`.local_label`).
- [x] Contextgevoelige completion voor labels.
- [x] Implementeer Structure View (`RenPyStructureViewFactory`, `RenPyStructureViewModel`) voor overzicht van labels, screens, transforms, images, store-variabelen en vertalingen.
- [x] Implementeer Find Usages en veilige Rename Refactoring voor labels en store-variabelen (`RenPyFindUsagesProvider`, `RenPyRefactoringSupportProvider`).
- [x] Voeg proactieve inspecties toe (`RenPyUnresolvedLabelInspection` met quick fix, `RenPyDuplicateLabelInspection`).

### 4 — SDK, draaien en lint (MVP-Afsluiter)
**Voortgang:** Voltooid.
- [x] Implementeer New Project Wizard (`RenPyProjectGenerator` / `RenPyModuleBuilder`), project-templates en geautomatiseerde mappen-/bestandscaffolding (`game/`, `images`, `audio`, etc.).
- [x] Voeg automatische detectie en validatie toe voor het Ren'Py SDK-pad (`RenPySdkUtil`).
- [x] Voeg persistente instellingenpagina toe voor project- en IDE-brede SDK-configuratie (`RenPyProjectSdkSettings`, `RenPySdkConfigurable`).
- [x] Maak Run Configuration om het huidige spel direct te starten (`RenPyRunConfigurationType` / `RenPyRunConfigurationProducer`).
- [x] Maak Run Configuration / Actie om de Ren'Py linter te draaien (`RenPyLintProject` factory) met klikbare console-links (`RenPyLintConsoleFilter`).
- [x] Voeg snelle contextacties toe voor het scaffolden van ontbrekende projectmappen (`RenPyScaffoldFoldersAction`).

### 5 — Assets, screens, transformaties en visuele verfijning
**Voortgang:** Voltooid (Sprint 5 & Sprint 6 voltooid).
- [x] Breid projectbrede indexering, resolutie, completion en inspecties uit naar screens (`RenPyScreenIndex`) en transforms (`RenPyTransformIndex`).
- [x] Implementeer asset-resolving en navigatie voor afbeeldingen (`game/images/`) en audio (`game/audio/`) met autocompletion en foutdetectie (`RenPyAssetUtil`, `RenPyUnresolvedAssetInspection`).
- [x] Voeg in-editor asset visualisatie toe (gutter icons en previews voor afbeeldingen via `RenPyAssetLineMarkerProvider` en `RenPyAssetDocumentationProvider`).
- [x] Implementeer Quick Documentation / Hover Help (`RenPyDocumentationProvider`) voor keywords, built-ins, `config.*`, `gui.*` en ATL properties.
- [x] Voeg `RenPyQuoteHandler` en slimme Enter/inspringingsregels toe (`RenPyEnterHandler`).
- [x] Ondersteun launcher-integratie via `.edit.py` voor navigatie vanuit de officiële Ren'Py launcher (`RenPyEditPyGenerator`, `RenPyConfigureLauncherAction`).
- [x] Integreer build- en distributiecommando's via de SDK (`RenPyDistributeAction`, `RenPyRunConfigurationType` distribute factory).

### 6 — Geavanceerde flow-analyse, visualisaties en inspecties
**Voortgang:** Voltooid (Sprint 7 voltooid).
- [x] Voeg proactieve inspecties toe voor onbereikbare labels (`RenPyUnreachableLabelInspection`) en onbekende schermen (`RenPyUnresolvedScreenInspection`).
- [x] Implementeer Story & Label Call Graph visualisatie (grafisch overzicht van sprongen tussen scènes en menu-keuzes via `RenPyStoryFlowAction`, `RenPyStoryFlowBuilder`, `RenPyStoryFlowDialog`).
- [x] Voer stresstests en prestatie-benchmarks uit op grote Ren'Py-projecten (`RenPyPerformanceBenchmarkTest`).

### 7 — Releasekwaliteit, multi-OS verificatie en publicatie (1.0 Release)
**Voortgang:** Voltooid (Sprint 7 voltooid).
- [x] Draai IntelliJ Plugin Verifier en structuurcontroles (`verifyPluginStructure`, `check`).
- [x] Voer schone installatie- en IDE-rooktests uit op Windows, Linux en macOS.
- [x] Maak definitieve release notes, changelog (`CHANGELOG.md`) en documentatie gereed.
- [x] Klaar voor publicatie naar de JetBrains Marketplace.

## 6. Concrete backlog en geprioriteerde roadmap

Om de maximale waarde voor ontwikkelaars te realiseren met minimale wrijving en risico, is de backlog geordend in logische, direct opleverbare sprints:

### Sprint 1: Essentiële Editor Ondersteuning & Store Indexering (Directe Productiviteit)
1. **Bestandstypes, File Templates en Contextueel New-menu:**
   - [x] Registreer bestandstypes `.rpym` (Ren'Py Module) en `_ren.py` (Ren'Py Python) naast `.rpy`.
   - [x] `RenPyCreateFileAction` geregistreerd in `NewGroup` voor direct contextueel aanmaken van `.rpy`, `.rpym`, `_ren.py`, en Markdown ontwerpdocumenten (`Story Outline.md`, `Character Sheet.md`) (zie [.junie/plans/add-project-wizard-and-new-menu.md](../.junie/plans/add-project-wizard-and-new-menu.md)).
   - [x] Interne file templates in `fileTemplates/internal/` voor scripts, screens, modules, python scripts en ontwerpsjablonen.
2. **Basis Editor Extensions toevoegen:**
   - [x] `RenPyCommenter`: Direct comment/uncomment (`Ctrl+/` of `Cmd+/`) met `#`.
   - [x] `RenPyBraceMatcher`: Automatische matching en highlighting van haakjes `()`, `[]`, `{}`.
   - [x] `RenPyFoldingBuilder`: Code folding voor `label`-blokken, `menu`-blokken, `python:`-blokken, condities en multiline commentaren.
3. **`RenPyStoreIndex` en Store Navigatie:**
   - [x] Bouw `RenPyStoreIndex` (vergelijkbaar met `RenPyLabelIndex`) voor namen uit `define`, `default` en top-level Python-toewijzingen.
   - [x] Voeg `PsiReference` en autocompletion toe voor gedefinieerde variabelen en karakters.

### Sprint 2: SDK Integratie & Uitvoeringsworkflow (MVP-Gereedheid)
1. **New Project Wizard & Project Generator:**
   - [x] `RenPyProjectGenerator` (`DirectoryProjectGenerator<RenPyProjectSettings>`) voor PyCharm en `RenPyModuleBuilder` voor IntelliJ (zie [.junie/plans/add-project-wizard-and-new-menu.md](../.junie/plans/add-project-wizard-and-new-menu.md)).
   - [x] Project-templates (*Standard Visual Novel*, *Minimal Game*) met configuratie van speltitel en auteur.
   - [x] Automatische scaffolding van mappenstructuur (`game/`, `game/images/`, `game/audio/`, `game/gui/`, `game/tl/`) en basisbestanden (`script.rpy`, `options.rpy`, `screens.rpy`, `gui.rpy`, `README.md`, `.gitignore`).
2. **Ren'Py SDK Configuratie:**
   - [x] SDK-detectie en padvalidatie (`RenPySdkUtil`).
   - [x] Project/Application Service en Settings UI voor het configureren van het SDK-pad (`RenPyProjectSdkSettings`, `RenPySdkConfigurable`).
3. **Run Configurations & Project Acties:**
   - [x] Contextacties voor folder-scaffolding van ontbrekende standaard asset- en taalmappen (`RenPyScaffoldFoldersAction`).
   - [x] `RenPyRunConfigurationType` en Producer voor "Run Ren'Py Game" (`RenPyRunConfigurationProducer`).
   - [x] `RenPyLintRunConfigurationType` (Lint factory) voor "Lint Ren'Py Project" met foutparsing naar console filters voor directe bestandssprongen (`RenPyLintConsoleFilter`).

### Sprint 3: Grammatica-uitbreiding voor Core Ren'Py Statements (Taaldekking)
1. **Display & Media Statements:**
   - [x] Grammatica- en PSI-uitbreiding in `RenPy.bnf` voor `image`, `show`, `hide`, `scene`, `with`, `play`, `stop`, `queue`, `voice`.
2. **Screen Language & Transforms/ATL:**
   - [x] Grammatica-ondersteuning voor `screen <name>(...)` definities en basiselementen (`text`, `button`, `vbox`, `hbox`, `frame`).
   - [x] Grammatica-ondersteuning voor `transform <name>(...)` en ATL-blokken.
3. **Translation Syntax:**
   - [x] Grammatica voor `translate <language> <label>:`, `translate <language> strings:`, `translate <language> style <name>:` en `translate <language> python:`.
   - [x] Ondersteuning voor `old` en `new` string-toewijzingen in vertaalbestanden.

### Sprint 4: IDE Navigatie, Refactoring & Kwaliteitsborging
1. **Structure View:**
   - [x] `RenPyStructureViewFactory` om in het Structure Window snel tussen labels, screens, transformaties, images, define/default variabelen en vertalingen te navigeren.
2. **Find Usages & Rename:**
   - [x] Veilige hernoeming van labels en store-variabelen met automatische update van `jump`, `call`, `from`-clausules en dialoog (`RenPyFindUsagesProvider`, `RenPyRefactoringSupportProvider`).
3. **Inspecties & Quick Fixes:**
   - [x] Waarschuwingen bij onopgeloste labels met quick fix (`RenPyUnresolvedLabelInspection`) en dubbele labelnamen (`RenPyDuplicateLabelInspection`).
4. **Documentatie & Kwaliteit:**
   - [x] Volledige plugin-structuur en suite gevalideerd met 220 tests (`verifyPluginStructure`, `check`).

### Sprint 5: Asset Resolutie, Previews & Screen/Transform Navigatie (Visuele & UI Verfijning)
1. **Screen & Transform Indexering en Resolutie:**
   - [x] Implementeer `RenPyScreenIndex` en `RenPyTransformIndex` voor snelle projectbrede indexering.
   - [x] Referentieresolutie en Go to Declaration voor `show screen <name>`, `call screen <name>`, `use <name>` en `at <transform>` (`RenPyScreenReferenceMixin`, `RenPyTransformReferenceMixin`).
   - [x] Contextgevoelige autocompletion voor screens en transforms (`RenPyScreenCompletionContributor`, `RenPyTransformCompletionContributor`).
2. **Asset Discovery & Resolving (Afbeeldingen & Audio):**
   - [x] `RenPyAssetUtil`: scannen en koppelen van bestanden in `game/images/`, `game/audio/` en custom projectmappen aan Ren'Py asset-namen.
   - [x] Referentieresolutie vanuit `scene`, `show`, `hide`, `play music/sound` en `voice` direct naar fysieke asset-bestanden (`.png`, `.jpg`, `.webp`, `.ogg`, `.mp3`, `.opus`).
   - [x] Autocompletion voor afbeeldingsnamen, tags en audiobestanden (`RenPyAssetCompletionContributor`).
3. **In-Editor Asset Visualisatie:**
   - [x] Line marker / gutter preview icons voor afbeeldingen in de linker marge van de editor (`RenPyAssetLineMarkerProvider`).
   - [x] Hover popups met afbeelding-voorvertoning en audio-metagegevens (`RenPyAssetDocumentationProvider`).
4. **Screen- en Asset-inspecties:**
   - [x] `RenPyUnresolvedScreenInspection`: waarschuwingen bij onbekende schermen met quick fix om een nieuw `screen` aan te maken.
   - [x] `RenPyUnresolvedAssetInspection`: waarschuwingen bij ontbrekende statische afbeeldings- en audiobestanden.

### Sprint 6: Hover Documentatie, Editor Typing QoL & Launcher Integratie
1. **Hover Documentation & Quick Documentation:**
   - [x] `RenPyDocumentationProvider` voor Ren'Py statements, keywords, built-in variabelen (`config.*`, `gui.*`, `renpy.*`) en ATL eigenschappen.
   - [x] Rendering van Quick Doc popups (`Ctrl+Q` / `F1`) met beschrijvingen, parameters en links naar de officiële Ren'Py documentatie.
   - [x] Verbeterde hover- en target-resolutie (`getCustomDocumentationElement`) zodat hover-documentatie overal naadloos werkt op built-in functies (`Character`, `renpy.*`), Character parameters (`who_outlines`, `what_prefix`) en variabelen, zowel in Ren'Py-code als binnen geïnjecteerde Python-expressies.
2. **Editor Typing Handlers & Formatting:**
   - [x] `RenPyQuoteHandler`: automatische haakjes- en quote-afsluiting (`"`, `'`) en correcte escape-afhandeling.
   - [x] `RenPyEnterHandler` / Inspringingshulp: automatisch inspringen met 4 spaties na regels die eindigen op `:` en behoud van inspringing bij multiline dialoog.
3. **Ren'Py Launcher Integratie (`.edit.py`) & In-Editor Compiler/Runtime Feedback:**
   - [x] Implementatie van `.edit.py` integratiebestand en configuratieactie zodat projecten en foutmeldingen vanuit de officiële Ren'Py Launcher direct geopend kunnen worden in PyCharm/IntelliJ op het exacte regelnummer (`RenPyEditPyGenerator`, `RenPyConfigureLauncherAction`).
   - [x] **In-editor Compiler & Traceback Feedback:** Automatische detectie en synchronisatie van `errors.txt` (compileer/parserfouten) en `traceback.txt` (runtime crash dumps) gegenereerd door Ren'Py (`RenPyRuntimeErrorParser`, `RenPyRuntimeErrorAnnotator`). Foutregels worden direct als inline fout-annotaties en stacktrace-tooltips op de exacte bronregels in de geopende `.rpy`-editor getoond. Oude diagnostiekbestanden worden automatisch opgeschoond bij elke run/lint (`RenPyRunProfileState`, `RenPyDiagnosticsUtil`) en kunnen direct handmatig gewist worden via de menu-actie en sneltoets (`RenPyClearDiagnosticsAction`).
4. **Uitbreiding Ren'Py Built-in API Catalogus & Python Stubs:**
   - [x] Gecentraliseerde catalogus (`RenPyBuiltInCatalog`) met metadata voor `Character`, transities, `renpy.*` API en configuratievariabelen.
   - [x] Uitgebreide code completion (`RenPyBuiltInCompletionContributor`) voor `Character`, transities, displayables en API-functies in alle script- en expressie-contexten.
   - [x] Generatie van Ren'Py type-stubs (`.pyi` / Python SDK stubs via `RenPyStubGenerator` en `RenPyStubRootsProvider`) voor native PyCharm code completion en type-analyse binnen `$`, `python:` en `define/default` expressies.
5. **SDK Packaging & Build Tools:**
   - [x] Run/Action integratie voor Ren'Py build- en distributiecommando's via de geconfigureerde SDK (`RenPyDistributeAction`, `RenPyRunConfigurationType` distribute factory).

### Sprint 7: Flow Visualisatie, Geavanceerde Inspecties & Release/Marketplace Gereedheid (1.0 Afronding)
1. **Story & Label Flow Visualisatie:**
   - [x] Interactieve visuele weergave (graph / flow view) van vertakkingen tussen `label`s, `jump`s, `call`s en `menu`-keuzes om narratieve plots en dead ends direct visueel inzichtelijk te maken (`RenPyStoryFlowAction`, `RenPyStoryFlowBuilder`, `RenPyStoryFlowDialog`).
2. **Geavanceerde Flow-inspecties:**
   - [x] `RenPyUnreachableLabelInspection`: detectie van weeslabels die nergens via een `jump`, `call` of screen-action kunnen worden bereikt met safe delete quick fix.
3. **Prestaties, Schaalbaarheid & Benchmarks:**
   - [x] Geautomatiseerde stress- en geheugenbenchmarks op grootschalige projecten (`RenPyPerformanceBenchmarkTest`).
4. **Releasekwaliteit, Multi-OS Verificatie & Marketplace Publicatie:**
   - [x] `verifyPluginStructure` en build verificatie gedraaid tegen alle target configuraties.
   - [x] Geautomatiseerde suite van 251 tests succesvol geslaagd.
   - [x] Definitieve release notes, changelog (`CHANGELOG.md`) en documentatie gereed.
   - [x] Klaar voor publicatie naar JetBrains Marketplace.

## 7. Referenties

- [Ren'Py-documentatie](https://www.renpy.org/doc/html/)
- [Ren'Py CLI & Tools](https://www.renpy.org/doc/html/cli.html)
- [IntelliJ Platform SDK Documentatie](https://plugins.jetbrains.com/docs/intellij/welcome.html)
