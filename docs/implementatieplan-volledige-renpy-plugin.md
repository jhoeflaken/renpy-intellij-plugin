# Implementatieplan: volledige Ren'Py-plugin voor JetBrains

Status bijgewerkt op 1 december 2026. Dit is een roadmap naar volledige ondersteuning; de onderstaande voortgang beschrijft alleen wat momenteel is geïmplementeerd en getest. Het bestaande [uitgebreide Engelstalige plan](renpy_jetbrains_plugin_development_plan.md) blijft beschikbaar als achtergrond; dit document is leidend voor de actuele volgorde en acceptatiecriteria.

De ontwikkelbaseline en teststatus staan in de [versiematrix](versiematrix.md). De werkboom bevat op dit moment niet-gecommitteerde wijzigingen; controleer bij hervatten `git status` en behoud bestaande wijzigingen.

## 1. Doel en afbakening

Maak een betrouwbare, native JetBrains-plugin waarmee een maker een Ren'Py-project kan openen, schrijven, begrijpen, navigeren, controleren en uitvoeren zonder de IDE te verlaten. De eerste productdoelgroep is **PyCharm met Python-ondersteuning**. Andere IntelliJ-platformproducten volgen pas nadat hun compatibiliteit en de beschikbaarheid van de Python-plugin expliciet zijn getest.

“Volledig” betekent hier: dekking van de gedocumenteerde taalconstructies en gangbare editor- en SDK-workflows voor een **vastgelegde, geteste versiematrix**; niet het nabouwen van de Ren'Py-engine of ondersteuning voor iedere mogelijke dynamische Python-uitdrukking. Dynamische constructies en gebruikersgedefinieerde statements krijgen een veilige fallback zonder onterechte fouten. Leg buiten de matrix en bekende beperkingen vast in de gebruikersdocumentatie.

Voorgestelde releasegrenzen:

1. **MVP:** bruikbare `.rpy`-editor, basissyntaxis, Python-basisintegratie en draaien/linten van een project.
2. **Productief:** projectbrede symbolen, navigatie, completion, inspecties en betrouwbare Python-integratie.
3. **Volledige 1.0:** de complete, versiegebonden taaldekkingsmatrix hieronder, SDK-workflows, kwaliteitscriteria en publicatie.
4. **Later:** extra IDE-producten, geavanceerde visualisaties en eventuele externe platformspecifieke buildintegraties, alleen met eigen acceptatiecriteria.

## 2. Huidige voortgang

| Onderdeel | Geïmplementeerd en getest | Nog nodig |
|---|---|---|
| Basis en build | `.rpy`-filetype en pluginmetadata, PyCharm 2026.3-build, JUnit-tests, gegenereerde JFlex-/Grammar-Kit-code en een minimaal testproject. | Schone installatie en handmatige IDE-rooktest, bredere compatibiliteit en gebruikersdocumentatie. |
| Lexer en parser | Logische regels, inspringing en tokenmerge zijn geïntegreerd met een productieparser. Er is een aparte restartbare syntax-highlighter met color settings en lexicale meldingen. | Meer taaldekking, foutrecovery en enginevergelijking; onafgesloten haakjes kunnen volgende regels opslokken. Performance is niet gebenchmarkt. |
| PSI en labels | Basis-PSI voor labels, dialoog, `if`/`elif`, `while`, `return`, menu's, `jump`, `call`, `define` en `default`. Directe labeldoelen hebben projectbrede index, navigatie en completion, inclusief lokale scopes. | Volledige grammatica, structure view, usages, rename en verdere symbolensoorten. Store-declaraties hebben nog geen projectbrede index; de volgende stap is symbolen/completion. |
| Python | Optionele injectie voor `$`, `python:` en `init python:`, `if`/`elif`/`while`, menuvoorwaarden, `return`-expressies, dynamische `jump expression`- en `call expression`-doelen, argumentlijsten en `define`/`default`-waarden. De PyCharm-fixtures testen completion, bronmapping, bewerken, strings, lambda's, multiline, `pass`-argumenten, `from`-labels, stores en commentaargrenzen. | Projectbrede store-resolutie, ingebouwde Ren'Py-symbolen, complexe strings en de situatie zonder Python-module verder onderzoeken en testen. |
| SDK-workflows | Het minimale testproject is met Ren'Py 8.6.2-lint op Windows gecontroleerd. | Geen pluginintegratie voor SDK-detectie, run of lint; MVP is nog niet bereikt. |
| Documentatie | [Versiematrix](versiematrix.md), [scannervergelijking](scanner-vergelijking.md) en [parser-/injectieontwerp](jflex-grammar-kit-proef.md) leggen baseline, keuzes en beperkingen vast. | Taaldekkingsmatrix, actuele README en installatie-/gebruikersdocumentatie ontbreken nog. Het oudere `lexer_architecture.md` is geen actuele implementatiereferentie. |

De laatste controle op 30 november 2026: `.\gradlew.bat test buildPlugin verifyPluginStructure --console=plain --no-daemon` en `git --no-pager diff --check` slaagden. `verifyPluginStructure` is **geen** volledige Plugin Verifier- of handmatige IDE-rooktest. Gebruik de engine en documentatie als toets voor gedrag, niet verouderde architectuurteksten.

## 3. Architectuur en beslissingen

- **Native platform:** gebruik IntelliJ-language support met lexer, parser, PSI, indexes en editor-extension-points. Houd de kern van logischeregel- en inspringingsverwerking zo mogelijk onafhankelijk van de IDE.
- **Lexer en parser:** JFlex en Grammar-Kit zijn geïntegreerd met de bestaande scanner en inspringingsprocessor. De parserlexer verwerkt volledige bestanden; een aparte incrementeel herstartbare lexer verzorgt highlighting. Zie de [scannervergelijking](scanner-vergelijking.md).
- **Blokstructuur:** virtuele `INDENT`/`DEDENT`-tokens, meerdere dedents en EOF werken in de huidige fixtures. Dit bewijst niet alle platformgevallen; blijf herstel, offsets en herparse testen.
- **Python:** gebruik voorlopig optionele language injection voor de geteste fragmenten. De Python-module is aanwezig in de PyCharm-fixture; gedrag zonder module en volledige store-/naamresolutie zijn nog niet gevalideerd. Houd Ren'Py-strings, Python-expressies, `$`-regels en `python`-blokken afzonderlijk.
- **Semantiek:** PSI is de bron voor referenties en indexes; geen volledige projectscan per toetsaanslag. Respecteer scopes, bestandslokale namen, dynamische expressies en onvolledige code. Geef bij twijfel liever geen harde fout.
- **Versies:** kies vóór de MVP concrete Ren'Py-SDK-versies en IDE-builds op basis van beschikbare releases en Python-API's. Leg minimum, maximum, versiegebonden verschillen en teststatus vast; documenteer expliciet wat niet wordt ondersteund. Gebruik per release vastgepinde engine-/documentatiereferenties en fixtures.
- **Bronnen en licenties:** de officiële documentatie en engine zijn leidend; VS Code dient als functie- en testinspiratie, niet als vanzelfsprekend herbruikbare code. Controleer licentie, auteursvermelding en distributierechten vóór overname van code, snippets, stubs of fixtures.

## 4. Dekking die 1.0 moet aantonen

Maak bij fase 0 een afzonderlijke, onderhoudbare matrix met per constructie: documentatie/engineversie, positieve en negatieve fixture, parserstatus, editorfuncties, eventuele beperking en testverwijzing. Een categorie is niet klaar omdat alleen het trefwoord wordt herkend.

| Categorie | Minimaal te inventariseren |
|---|---|
| Structuur en tekst | Logische regels, inspringing, commentaar, continuaties, strings, escapes, teksttags, interpolatie, monologen en foutieve/onvolledige invoer. |
| Script en flow | Dialogue/say, labels inclusief lokale labels en parameters, `jump`, `call`, `return`, menu's, voorwaarden, loops en overige gedocumenteerde scriptstatements. |
| Data en Python | `define`, `default`, `init`, Python-statements en -blokken, expressies, stores, naamresolutie en `_ren.py` volgens de gekozen SDK-versies. |
| Beeld en geluid | Images en image-attributen, scene/show/hide, audio, voice, movie, transitions en verwijzingen naar assets. Houd rekening met dynamische en automatisch ontdekte images. |
| UI en animatie | Screen language, screen-statements en -properties, actions, styles, transforms, ATL en layered images; geneste blokken en expressies. |
| Vertaling | `translate`-constructies, strings, taalbestanden en koppeling aan originele tekst; begrijp lokale scope en dynamische gevallen. |
| Extensies | Creator-defined statements, custom text tags en andere uitbreidbare syntax: onbekende constructies blijven bewerkbaar en leveren geen ongefundeerde harde fouten op. |
| Overig | Overige taal- en declaratieconstructies uit de officiële documentatie en het enginecorpus, waaronder testcase-syntax waar ondersteund. Functies zoals Live2D worden voor zover relevant syntactisch ondersteund; de plugin implementeert de runtime niet. |

Gebruik de Ren'Py-quickstart, templateprojecten, voorbeeldscripts en eigen minimale regressiefixtures als corpus. Valideer representatieve geldige én ongeldige gevallen tegen de geselecteerde echte SDK; noteer afwijkingen door versieverschillen.

## 5. Mijlpalen en werkpakketten

Elke mijlpaal eindigt met een werkende verticale slice, geautomatiseerde tests en bijgewerkte documentatie. Volgorde: **0 → 1 → 2 → 3 → 4 → 5 → 6 → 7**. SDK-integratie in fase 4 kan na fase 1 parallel worden ontwikkeld, mits de afgesproken interfaces stabiel zijn; latere productfuncties bouwen op PSI en indexes.

### 0 — Baseline en technische keuzes

**Voortgang:** baseline, basisregistratie, testconfiguratie en technische proef zijn aanwezig; volledige matrix, README, `runIde`-rooktest en bredere compatibiliteit staan nog open.

- [ ] Leg SDK-versies, PyCharm-builds, besturingssystemen en releasecriteria vast. Controleer Python-plugin-ID/module en packaging tegen de gekozen SDK's.
- [ ] Herstel ontbrekende filetype-implementatie en pluginmetadata, maak build en `runIde` werkend, en vervang template-inhoud in README. Controleer dat `.rpy` daadwerkelijk wordt herkend.
- [ ] Maak de testrunner consistent met de gebruikte JUnit-versie en bewijs via testrapporten dat bestaande tests werkelijk worden ontdekt en uitgevoerd; onderscheid falen van code, configuratie en ontbrekende dependencies.
- [ ] Stel taaldekkingsmatrix en kleine, versiegebonden voorbeeldprojecten op; inventariseer VS Code-functies en openstaande lacunes.
- [ ] Bouw een spike voor restartbare highlighting, blokstructuur en Python-embedding. Vergelijk uitvoer met volledig lexen, test meerdere dedents en EOF, en documenteer de architectuurkeuze.

**Klaar wanneer:** plugin in de gekozen IDE laadt, `.rpy` herkend wordt, de bestaande tests aantoonbaar lopen en de architectuur- en versiekeuzes met beperkingen zijn vastgelegd.

### 1 — Lexer, parser en eerste editor

**Voortgang:** basisparser, highlighting, diagnostiek en IDE-fixtures zijn aanwezig; declaraties, bredere syntax, editoracties en herstel zijn nog onvolledig.

- [ ] Integreer of vervang de bestaande scanner op basis van de spike. Verifieer offsets, Unicode, CR/LF/CRLF, lege regels, comments, strings, escapes, multiline, delimiters, continuaties, tabs en EOF tegen de gekozen engine.
- [ ] Implementeer `ParserDefinition`, bestand/PSI en fouttolerante grammatica voor labels, dialogue, menu's, control flow, declaraties en Python-grenzen. Herstel na onvolledige statements zonder de rest van het bestand te verliezen.
- [ ] Registreer syntax-highlighting, color settings, commentaar, haakjes, inspringing, folding en basis-editoracties; gebruik correcte tekstbereiken voor diagnostics.
- [ ] Voeg parser-, lexer-, restart- en IDE-fixturetests toe, inclusief bewerken midden in een bestand en meerdere gelijktijdige dedents.

**Klaar wanneer:** een klein werkend Ren'Py-project zonder onverwachte parserfouten opent, highlighting correct blijft na edits en syntaxfouten volgende statements niet onbruikbaar maken.

### 2 — Python en volledige taalstructuur

**Voortgang:** de Python-subset werkt in PyCharm-fixtures voor statements, conditions, returnwaarden, dynamische targets, argumentlijsten en `define`/`default`-waarden. Projectbrede store-resolutie, builtin-symbolen en gedrag zonder Python-module staan open.

- [ ] Voltooi Python-uitdrukkingen en store-semantiek: indexeer `define`- en `default`-namen projectbreed, onderscheid de globale store, lokale Python-scopes en `persistent`, en injecteer betrouwbare builtin- en storecompletion. Test foutposities, bewerkingen en afwezigheid/onbeschikbaarheid van Python-ondersteuning.
- [ ] Breid grammatica en PSI volgens de matrix uit: beeld/geluid, screens, styles, ATL/transforms, translations, testcase-syntax en overige statements. Ondersteun Ren'Py- en Python-stringregels afzonderlijk.
- [ ] Behandel creator-defined statements en andere onbekende/dynamische syntax conservatief; behoud navigatie en structuur van omliggende statements.
- [ ] Voeg fixtures voor elke constructfamilie, hersteltests en vergelijking met de geselecteerde SDK toe.

**Klaar wanneer:** de matrix voor ondersteunde taalversies is ingevuld en alle daarin als ondersteund gemarkeerde syntax reproduceerbaar wordt geparsed; bekende uitzonderingen zijn zichtbaar gedocumenteerd.

### 3 — Projectmodel, navigatie en productieve editor

**Voortgang:** directe labelnavigatie en completion hebben al een index en scopecontrole; de overige symbolen en editorfuncties staan open.

- [ ] Modelleer project-/game-root, relevante bronbestanden en SDK-context; sluit caches en gegenereerde bestanden waar passend uit en houd rekening met meer dan één projectroot.
- [ ] Indexeer declaraties en referenties voor labels, screens, images, transforms, styles en andere statisch resolveerbare symbolen. Verwerk lokale labels, bestandslokale namen, duplicaten, wijzigingen en verwijderingen.
- [ ] Implementeer structure view, go to definition, find usages en veilige rename met conflictcontrole en preview; laat dynamische verwijzingen ongemoeid en meld beperkingen.
- [ ] Voeg contextgevoelige completion toe voor statements, projectnamen, screen-/ATL-properties en Python; voeg parameterinformatie, snippets, quick documentation en kleurindicatie toe waar de context betrouwbaar is.
- [ ] Voeg conservatieve inspecties en quick fixes toe voor syntaxis, inspringing, dubbele declaraties en aantoonbaar ontbrekende statische verwijzingen/assets; laat dynamische gevallen ongemarkeerd of configureerbaar.

**Klaar wanneer:** cross-file navigatie, usages en rename inclusief lokale scope slagen in IDE-fixtures, indexes na wijzigingen worden vernieuwd en completion/inspecties geen ongefundeerde fouten geven in het corpus.

### 4 — SDK, draaien en lint

- [ ] Voeg per project SDK-pad, versiecontrole, detectie en duidelijke foutmeldingen toe; werk zonder SDK in de editor. Ondersteun paden met spaties en de gekozen OS'en.
- [ ] Maak run configurations voor game en lint met juiste project-root en afzonderlijke argumenten; toon uitvoer, exitstatus en aanklikbare locaties waar betrouwbaar beschikbaar. Behandel annulering, ontbrekende SDK en incompatibele CLI-versies.
- [ ] Onderzoek en implementeer waar haalbaar Ren'Py-launcherintegratie via `.edit.py`, inclusief openen op bestandsregel en bestaande/nieuwe vensters.
- [ ] Voeg expliciete acties toe voor de geselecteerde SDK-workflows, zoals tests en vertaling. Build/distributie pas na versie- en platformvalidatie; acties met wijziging van projectbestanden mogen niet automatisch starten en moeten gevolgen tonen.
- [ ] Test commandoconstructie zonder shell-injectie en voer integratietests uit met echte SDK's op de matrixplatformen. De CLI is niet stabiel: controleer mogelijkheden per SDK-versie.

**MVP-gate:** fase 0, fase 1, een werkende Python-basisslice uit fase 2 en run/lint uit fase 4 zijn klaar. Een gebruiker kan projectbestanden openen, schrijven, uitvoeren en lintresultaten bekijken; ontbrekende ondersteuning staat in de release notes.

### 5 — Workflow en verfijning

- [ ] Maak vertalingsnavigatie en ondersteuning voor teksttags/interpolatie bruikbaar; voeg meldingen toe voor alleen betrouwbaar vaststelbare vertaalproblemen.
- [ ] Ondersteun assetnavigatie en previews voor gangbare afbeeldingen/audio voor zover het platform en assetresolutie dat toelaten; respecteer dynamische paden, search paths en archieven.
- [ ] Verbeter formattering, slimme inspringing, intentions en refactorings; bescherm semantiek van inspringing, whitespace en multiline strings. Geen formattering die betekenis verandert.
- [ ] Voeg workflows voor testcases, CLI-resultaten en optioneel bouwen/distribueren toe volgens de gekozen SDK-matrix; ga zorgvuldig om met gegenereerde bestanden en bestaande game-saves.
- [ ] Meet grote projecten en optimaliseer pas op basis van profielen; indexes en langlopende processen moeten annuleerbaar en IDE-responsief blijven.

**Klaar wanneer:** representatieve gebruikersworkflows op echte projecten en de versiematrix zijn doorlopen zonder verlies van broncode of regressies in parser/navigatie.

### 6 — Releasekwaliteit en publicatie

- [ ] Automatiseer build, tests en pluginverificatie tegen elke ondersteunde IDE-build; test ten minste één echte SDK per ondersteunde Ren'Py-lijn en de gekozen besturingssystemen.
- [ ] Test clean install, upgrade, uitschakelen, ontbrekende SDK/Python, corrupt/incompleet project, paths met spaties en offline gedrag.
- [ ] Stel meetbare performancebudgetten vast met projectgrootte, hardware en baseline voor openen, indexeren en edit-latentie; registreer reproduceerbare resultaten en regressiedrempels.
- [ ] Werk README, installatie, configuratie, ondersteunde versies, beperkingen, privacy, troubleshooting, changelog, licenties en Marketplace-metadata bij. Leg build- en releaseprocedure vast.
- [ ] Draai `buildPlugin` en `verifyPlugin`, controleer distributie en voer handmatige rooktest uit op de te publiceren artefacten. Zorg voor handmatige controle van ondertekening/publicatie en een rollbackprocedure.

**1.0-gate:** alle categorieën van de matrix zijn ondersteund of hebben een expliciet gedocumenteerde, beoordeelde beperking; alle gekozen versies hebben groene tests, performance voldoet aan vastgelegde budgetten en releaseartefacten zijn gecontroleerd.

### 7 — Onderhoud en optionele uitbreidingen

- [ ] Volg nieuwe Ren'Py- en JetBrains-releases; update fixtures, stubs en matrix, voer regressies uit en bepaal wanneer oude versies vervallen.
- [ ] Triageer foutmeldingen, houd release notes bij en voeg voor iedere bevestigde regressie een gerichte test toe.
- [ ] Evalueer extra JetBrains-producten, label-/call-visualisaties, geavanceerde asset- en distributie-integraties afzonderlijk op waarde, licentie, API-beschikbaarheid en onderhoudskosten.

## 6. Teststrategie en kwaliteitsbewaking

| Laag | Te bewijzen |
|---|---|
| Unit | Logische regels, inspringing, offsets, recovery, tokenmerge en versiegebonden regels, inclusief malformed input. |
| Platform | Lexer restart versus volledige scan, PSI-structuur, highlighting, completion, navigatie, rename, inspecties en indexinvalidatie met IntelliJ-fixtures. |
| Integratie | Tijdelijk voorbeeldproject met gekozen echte SDK: starten, lint, test- en vertaalworkflows, exitcodes, fouten, annuleren en locaties. Geen echte gebruikersprojecten wijzigen. |
| Regressie | Versiegebonden template- en voorbeeldcorpus, geldige en ongeldige gevallen en vergelijking met Ren'Py-compile/lint waar die relevant is. Een afwijking wordt onderzocht, niet blind gelijkgesteld aan een pluginfout. |
| Compatibiliteit | Plugin Verifier en smoke tests per ondersteunde IDE/Python-combinatie en OS; versiegebonden CLI-verschillen apart vastleggen. |
| Performance | Herhaalbare meting van grote bestanden en projecten, indexering, geheugen en responsiviteit; toets aan vooraf vastgelegde budgetten. |

Testfixtures moeten reproduceerbaar zijn en veilig herverdeeld kunnen worden. Gebruik tijdelijke kopieën voor SDK-commando's die `.rpyc`, caches, vertalingen of andere projectbestanden kunnen aanmaken of wijzigen.

## 7. Belangrijkste risico's en mitigaties

| Risico | Aanpak |
|---|---|
| Incrementele lexer kan context of inspringstack niet herstellen. | Proof of concept en equivalentietests vóór parserinvestering; kies zo nodig aparte highlighting- en parserlexers. |
| Python en Ren'Py mengen verschillende syntax en scopes. | Bewijs injectie/PSI op echte use-cases; afzonderlijke stringregels en conservatieve resolutie; documenteer beperkingen. |
| Dynamische Python, image-resolutie en custom statements maken statische analyse onzeker. | Geen harde fouten of automatische rename zonder betrouwbare resolutie; gebruik SDK-lint als aanvullende informatie. |
| Ren'Py-CLI en JetBrains-/Python-API's veranderen. | Pinnen en testen van versies, expliciete capability checks, compatibiliteitsmatrix en onderhoud per release. |
| Indexering en parsing worden traag bij grote projecten. | Incrementele indexes, cancellation, benchmarks en meetbare budgetten; geen ongecontroleerde volledige scans tijdens typen. |
| Externe voorbeelden, stubs of snippets hebben afwijkende licenties. | Licenties en attributie beoordelen voordat bestanden worden overgenomen of verspreid. |
| CLI-acties wijzigen data of starten projectcode. | Alleen expliciete gebruikersacties, duidelijke waarschuwingen bij mutaties, veilige argumentoverdracht en tijdelijke testprojecten. |

## 8. Concrete backlog om te hervatten

1. **Dynamische `jump expression` — geïmplementeerd:** het doel heeft een eigen PSI-host met Python-injectie, bronmapping en bewerking. Strings, geneste en meerregelige expressies, lambda's, dubbele punten en commentaargrenzen zijn met PyCharm-fixtures gedekt; directe labelnavigatie en afsluiting van labelcompletion voor dynamische doelen blijven actief.
2. **Dynamische `call expression` — geïmplementeerd:** het doel heeft een eigen PSI-host met Python-injectie, bronmapping en bewerking. Parsergrenzen scheiden het doel van optionele `pass`-argumenten en `from`-labels; directe calls, `call screen`, labelnavigatie en herstel zijn regressietested.
3. **Python-argumentlijsten — geïmplementeerd:** label-, menu- en menu-keuzeargumenten hebben een eigen PSI-host. Keywordargumenten worden via een function-call-wrapper gevalideerd.
4. **`define`/`default`-stores — gedeeltelijk geïmplementeerd:** declaraties en waarden hebben eigen PSI en Python-injectie. **Volgende stap:** voeg een projectbrede store-index toe, modelleer globale-, bestands-/Python- en `persistent`-scope, en implementeer conservative navigation/completion voor storedefinities.
   - Bouw eerst een `RenPyStoreIndex` voor namen uit `define`/`default` en top-level Python-assignments.
   - Voeg `go to definition`, find usages en completion toe, uitsluitend voor aantoonbare namen.
   - Voeg een beperkte lijst Ren'Py-builtin-symbolen en `renpy.*`-completions toe per gekozen SDK-versie; markeer dynamische namen niet als fout.
   - Test cross-file edits, onbewerkte/gewijzigde bestanden, dubbele definities, namen in sub-stores, keywordargumenten en gedrag zonder Python-module.
   - Pas daarna foutposities en recovery aan en documenteer bekende beperkingen en SDK-versie.
5. **Taaldekking en herstel:** maak de matrix uit §4 en vul haar per constructfamilie aan met versie, fixtures en beperkingen. Onderzoek herstel bij onafgesloten delimiters en test tegen de geselecteerde SDK.
6. **MVP-workflow:** ontwerp project-/SDK-detectie en implementeer run en lint als expliciete acties, met veilige argumenten, duidelijke fouten en tests op tijdelijke projectkopieën.
7. **Kwaliteit en release:** vul editoracties, documentatie, prestaties, Plugin Verifier en schone-installatie-/IDE-rooktests aan volgens de mijlpalen.

Belangrijke startpunten: `src/main/grammar/RenPy.bnf`, `RenPyPythonInjector.kt`, `RenPyPythonHostMixin.kt`, `RenPyLabelReferenceMixin.kt`, `RenPyLabelIndex.kt` en de tests `RenPyPythonInjectionTest`, `RenPyParserTest`, `RenPyLabelNavigationTest` en `RenPyLabelCompletionTest`. De vervolgstap voegt een eigen `RenPyStoreIndex` toe naast de bestaande labelindex. Gegenereerde bestanden onder `build/generated` worden niet ingecheckt. Draai na codewijzigingen de relevante tests en vervolgens zo nodig de build- en structuurcontrole uit §2.

## 9. Referenties

- [Ren'Py-documentatie en volledige inhoudsopgave](https://www.renpy.org/doc/html/) — primaire functionele bron.
- [Taalbasis](https://www.renpy.org/doc/html/language_basics.html), [screens](https://www.renpy.org/doc/html/screens.html), [transforms/ATL](https://www.renpy.org/doc/html/transforms.html), [vertaling](https://www.renpy.org/doc/html/translation.html), [creator-defined statements](https://www.renpy.org/doc/html/cds.html) en [testcases](https://www.renpy.org/doc/html/testcases.html).
- [Ren'Py CLI](https://www.renpy.org/doc/html/cli.html) — versiegevoelig; [text editor integration](https://www.renpy.org/doc/html/editor.html) — launchercontract.
- [Ren'Py-organisatie](https://github.com/orgs/renpy/repositories), [enginebroncode](https://github.com/renpy/renpy), [Python-stubs](https://github.com/renpy/renpy-stubs) en [VS Code-extensie](https://github.com/renpy/vscode-language-renpy) — vergelijk features, implementatie en tests met aandacht voor licenties.
- [IntelliJ lexercontract](https://plugins.jetbrains.com/docs/intellij/implementing-lexer.html), [custom language support](https://plugins.jetbrains.com/docs/intellij/custom-language-support.html) en [pluginverificatie](https://plugins.jetbrains.com/docs/intellij/verifying-plugin-compatibility.html).
