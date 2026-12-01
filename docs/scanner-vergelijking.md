# Vergelijking scanner en inspringing met Ren'Py 8.6.2

De vergelijking hieronder is een bronanalyse van de huidige Kotlin-scanner en `RenPyIndentationProcessor` met de [taalregels](https://www.renpy.org/doc/html/language_basics.html) en de specifiek vastgepinde [lexer van Ren'Py 8.6.2.26112614](https://github.com/renpy/renpy/blob/8.6.2.26112614/renpy/lexer.py) en [stringherkenning](https://github.com/renpy/renpy/blob/8.6.2.26112614/renpy/lexersupport.pyx). De online documentatie kan een nieuwere versie beschrijven. Dit is geen volledige differentiële test met de engine.

| Onderwerp | Vergelijking en status |
|---|---|
| Lege regels en commentaar | Losse lege en commentaarregels veranderen de blokstructuur niet; commentaar in een open expressie beëindigt die niet. Bestaande en nieuwe tests dekken dit. |
| Meerregelige regels | Open haakjes, strings en een backslash kunnen een logische regel voortzetten. Nieuwe tests dekken ook gewone enkele quotes over meerdere regels, CRLF en commentaar/haakjes in strings. |
| Inspringing | De scanner berekent de inspringing van de eerste fysieke regel; `RenPyIndentationProcessor` beheert de stack, dedents en herstel na inconsistente inspringing. Tabs in voorloopinspringing leveren een diagnostic; de tabbreedte van acht is alleen editorherstel, geen geldige Ren'Py-inspringing. |
| Eerste regel ingesprongen | De processor geeft nu een diagnostic en behoudt herstelbare structurele events. Een regressietest controleert dit. |
| Backtick-strings | De scanner herkent backticks, ook over meerdere regels. Een regressietest controleert commentaar- en haakjestekens binnen zo'n string. |
| BOM | De scanner slaat een BOM aan het begin van het bestand over en bewaart de originele offset. Een regressietest controleert beide. |
| Backslash met navolgende tekens | De scanner rapporteert een diagnostic voor onder meer spaties en commentaar na de backslash en behandelt die niet als geldige continuation. |
| Overige ongeldige tekens | De engine meldt ook tabs buiten strings en andere ongeldige control characters. De scanner beperkt tabdiagnostics tot inspringing en valideert niet alle tekens; de uiteindelijke lexer moet dit afdekken zonder tekst te verliezen. |
| Python-f-strings | De engine herkent geneste expressies, strings en comments in f-strings. De huidige scanner behandelt quotes zonder die context; complexe Python-inhoud moet nog worden onderzocht en getest. |
| Recovery en representatie | De engine stopt bij bepaalde syntaxfouten; de editorpipeline geeft gedeeltelijke resultaten en diagnostics terug om verder te kunnen bewerken. Dat is een bewuste editorbehoefte, geen bewijs dat ongeldige invoer geldig is. Originele offsets en bereikdekking blijven afzonderlijke IntelliJ-eisen. |

De vier eerder uitgeschakelde regressietests zijn nu actief. Voeg daarnaast differentiële fixtures tegen de gekozen SDK toe, met name voor strings, foutieve invoer en bronoffsets.

## Vervolgarchitectuur

De productieparser gebruikt JFlex, Grammar-Kit en de bestaande inspringingsprocessor voor een beperkte subset, waaronder menu's en labelaanroepen. Een aparte restartbare JFlex-highlighter kleurt sleutelwoorden uit die subset, strings, commentaar en dubbele punten. Python-embedding, volledige taaldekking en bredere performance- en reparsevalidatie blijven vervolgstappen.
