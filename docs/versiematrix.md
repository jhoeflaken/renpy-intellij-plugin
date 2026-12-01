# Versiematrix en minimaal testproject

Vastgesteld op 30 november 2026 als eerste **ontwikkelbaseline**, niet als garantie dat de plugin al volledige ondersteuning biedt.

| Onderdeel | Baseline | Status |
|---|---|---|
| Ren'Py SDK | 8.6.2 (`8.6.2.26112614`) | Het minimale testproject is met lint op Windows gecontroleerd; andere versies en plugin-SDK-integratie zijn nog niet getest. |
| JetBrains IDE | PyCharm 2026.3, build `PY-263.7307.206` | Builddoel; pluginregistratie en platformtests zijn op Windows uitgevoerd. Dit is geen compatibiliteitsclaim voor andere builds of producten. |
| Python-ondersteuning | De Python-module die bij de genoemde PyCharm-build hoort | Optionele Python-injectie voor een beperkte subset is in PyCharm-fixtures getest; zonder Python-module en in andere producten is de integratie nog niet gevalideerd. Zie het [parser-/injectieontwerp](jflex-grammar-kit-proef.md). |
| Besturingssysteem | Windows | Eerste ontwikkel- en testplatform; Linux en macOS zijn nog niet gevalideerd. |

Er is nog geen ondersteund bereik van Ren'Py- of IDE-versies vastgesteld. Ook binnen de baseline ontbreken de meeste pluginfuncties. Breid deze tabel pas uit na bijbehorende geautomatiseerde tests en pluginverificatie. De online Ren'Py-documentatie kan nieuwere ontwikkelversies beschrijven; bij afwijkingen is de gekozen SDK-versie de referentie.

## Testproject

Het zelfgeschreven project in [`src/test/resources/projects/minimal`](../src/test/resources/projects/minimal) bevat twee `.rpy`-bestanden met declaraties, dialogue, Python, een menu en een labelverwijzing tussen bestanden. Het vereist geen externe assets en dient als klein regressievoorbeeld, niet als volledige taaldekkingsmatrix. `MinimalProjectTest` leest beide bestanden als testresources en controleert de huidige scanner.

### Valideren met Ren'Py op Windows

Download de [officiële SDK 8.6.2](https://www.renpy.org/release/8.6.2) en vul hieronder het uitgepakte SDK-pad in. Werk op een tijdelijke kopie: Ren'Py maakt onder meer `.rpyc`-bestanden en caches aan. De lintoptie `--error-code` geeft een foutcode bij gevonden lintfouten.

```powershell
$sdk = 'C:\pad\naar\renpy-8.6.2-sdk'
$project = Join-Path $env:TEMP 'renpy-plugin-minimal-test'
if (Test-Path $project) { throw "De testmap bestaat al: $project" }
Copy-Item 'src\test\resources\projects\minimal' $project -Recurse
$python = Join-Path $sdk 'lib\py3-windows-x86_64\python.exe'
& $python (Join-Path $sdk 'renpy.py') --version
& $python (Join-Path $sdk 'renpy.py') $project lint (Join-Path $project 'lint.txt') --error-code
if ($LASTEXITCODE -ne 0) { throw "Ren'Py lint is mislukt: $LASTEXITCODE" }
Get-Content (Join-Path $project 'lint.txt')
```

Kies voor `$project` een nog niet bestaande tijdelijke map en verwijder na afloop alleen die kopie. Voor andere platformen en SDK-versies zijn de opdrachten en resultaten nog niet vastgesteld.

## Referenties

- [Ren'Py 8.6.2](https://www.renpy.org/release/8.6.2) en [officiële downloads](https://www.renpy.org/latest.html).
- [Ren'Py CLI](https://www.renpy.org/doc/html/cli.html): versieafhankelijk en mogelijk gewijzigd na de gekozen SDK.
- [JetBrains buildnummers en compatibiliteit](https://plugins.jetbrains.com/docs/intellij/build-number-ranges.html).
