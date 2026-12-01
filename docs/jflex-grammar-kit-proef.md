# JFlex- en Grammar-Kit-proef

Deze proef is bewust beperkt tot testcode en wordt niet als taalondersteuning in de plugin geregistreerd. De Gradle-build genereert de proeflexer en -parser uit `src/test/grammar` in `build/generated`; gegenereerde code wordt niet opgeslagen in Git. De build gebruikt de Grammar-Kit-subplugin van de IntelliJ Platform Gradle Plugin, in plaats van de niet meer onderhouden afzonderlijke Gradle-plugin.

Sinds deze proef bestaat daarnaast een aparte productieparser in `src/main/grammar` voor labels, dialoog, `if`, `return`, `menu`, `jump` en `call`; andere regels worden voorlopig generiek bewaard. De proef blijft als onafhankelijke regressietest bestaan.

Menu's hebben afzonderlijke PSI voor keuzes, inclusief geteste geneste en voorwaardelijke keuzes. Directe globale en lokale labeldoelen hebben aparte PSI voor declaraties en verwijzingen; dynamische doelen en `call screen` worden niet als labelverwijzingen aangemerkt. Expressies en argumenten buiten de onderstaande Python-fragmenten zijn voorlopig tokenreeksen, geen gevalideerde Python-PSI; uitgebreide menu- en Python-syntax blijven vervolgstappen.

Directe `jump`- en `call`-verwijzingen ondersteunen declaratienavigatie binnen projectbestanden, inclusief lokale scopes, benoemde menu's en `from`-labels. Dubbele namen leveren meerdere doelen op. Tijdens indexering is resolutie niet beschikbaar. Onbekende blokken worden conservatief overgeslagen om bijvoorbeeld Python-inhoud niet als Ren'Py-labels te behandelen; `init`, `while`, `elif` en `else` worden wel doorzocht.

Een bestandsindex selecteert kandidaatbestanden op naamcomponenten uit de JFlex-tokenstroom; de PSI-controle bepaalt vervolgens de echte declaraties en lokale scope. De index kan dus kandidaten bevatten die geen doel zijn. PSI-resultaten worden per bestand gecachet. Tests dekken onder meer niet-opgeslagen wijzigingen en het verplaatsen, hernoemen en verwijderen van bestanden; de performance van grote projecten is nog niet gebenchmarkt.

Basiscompletion bij directe `jump`- en `call`-doelen gebruikt dezelfde index en scopecontrole. Ze toont globale labels en lokale labels uit de huidige scope, en ondersteunt ook expliciet gekwalificeerde lokale namen. Dynamische doelen, `call screen` en declaraties na `from` krijgen geen labelvoorstellen; tijdens indexering is completion niet beschikbaar.

Voor `$`-regels, `python:`- en `init python:`-blokken, `return`-expressies en voorwaarden van Ren'Py-`if`-, `elif`-, `while`- en menuopties wordt Python optioneel met een `MultiHostInjector` geïnjecteerd wanneer de Python-module beschikbaar is. `init python` ondersteunt een optionele getekende gehele prioriteit en dezelfde clausules als `python`. De blokinjectie verwijdert de basisinspringing uit afzonderlijke bronbereiken; continuatieregels behouden hun broninspringing. Python-PSI, lokale completion, offsetmapping en bewerkingen zijn in de PyCharm-fixture getest. Zonder Python-module blijft de Ren'Py-parser beschikbaar, maar is er geen Python-injectie.

Dit is een eerste subset: onder meer andere Python-expressies, complexe f-strings en alle bijzondere multilinegevallen zijn nog niet volledig ondersteund of gevalideerd. Een onafgesloten haakje kan de scanner over volgende regels laten doorlopen. Python-injectie geeft nog geen volledige Ren'Py-specifieke Python-semantiek of ingebouwde Ren'Py-symbolen.

## Geteste keten

1. De gegenereerde JFlex-lexer herkent een kleine subset: `label`, `if`, `pass`, `return`, namen, dubbele punt en whitespace.
2. De bestaande `RenPyLogicalLineScanner` en `RenPyIndentationProcessor` berekenen logische regels en structurele events.
3. `RenPyTokenMerger` voegt die events samen met JFlex-tokens. De testadapter zet de bestaande tokentypes om naar de door Grammar-Kit gegenereerde types.
4. De gegenereerde parser verwerkt de tokenstroom via de echte IntelliJ `PsiBuilder`. Tests controleren bronbehoud, parserfouten en top-level statements.

Op de gekozen PyCharm 2026.3-build slagen de proeftests voor meerdere dedents op dezelfde positie, geneste blokken aan EOF met en zonder afsluitende newline, en herstart van de **eenvoudige proeflexer** bij elke tokenboundary. De parserproef bevat zowel virtuele `INDENT`/`DEDENT`-tokens als een virtuele afsluitende `NEWLINE`.

## Grenzen en vervolg

- De parseradapter werkt uitsluitend voor volledige bestanden en is niet restartbaar. Hij is niet geregistreerd als editorlexer. Er is nu een aparte JFlex-highlighter met lexertoestanden voor gewone en drievoudig geciteerde strings, inclusief backticks. Restarttests en editorbewerkingen vergelijken zijn uitvoer met een volledige scan; Python-injectie is beperkt tot de hierboven beschreven vormen.
- De proefgrammatica is geen Ren'Py-grammatica. Comments, strings, Python, multiline-expressies, foutrecovery en de bekende scannerafwijkingen zijn niet hiermee opgelost.
- De tests tonen aan dat de gekozen `PsiBuilder` deze voorbeelden verwerkt, niet dat virtuele tokens in iedere IntelliJ-context veilig zijn. PSI-offsets, herparse en foutgevallen zijn beperkt getest; bredere platformdekking blijft nodig.
- De huidige merger en volledige bestandsscan zijn geen gevalideerde performanceoplossing. Benchmark de parser en highlighter met grotere projecten.
- De vier eerder vastgestelde scannerafwijkingen zijn aangepakt; zie de [scannervergelijking](scanner-vergelijking.md). Verdere taaldekking en validatie van herstel zijn nodig.

Gerichte test:

```powershell
.\gradlew.bat test --tests 'io.mayasoft.renpy.proof.GrammarProofTest'
```
