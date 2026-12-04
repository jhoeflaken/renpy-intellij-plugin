<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Renpy-intellij-plugin Changelog

## [Unreleased]

### Added
- **Built-in API Catalog & Autocompletion:** Added `RenPyBuiltInCatalog` and `RenPyBuiltInCompletionContributor` with signature tooltips and autocompletion for `Character(...)` keyword arguments, `renpy.*` API functions, built-in displayables/transitions, config/gui variables, and dialogue text tags (`{b}`, `{color=...}`, `{size=...}`).
- **Rich Hover Documentation & Target Resolution:** Expanded `RenPyDocumentationProvider` with custom documentation element resolution (`getCustomDocumentationElement`), cross-language Python support in injected expressions (`python-support.xml`), and rich HTML documentation cards for built-in classes (`Character`, `Dissolve`), `renpy.*` calls, ATL properties, and `Character` parameters (`color`, `image`, `what_prefix`, etc.).
- **In-Editor Compiler & Runtime Diagnostics Feedback:** Implemented `RenPyRuntimeErrorAnnotator` and `RenPyRuntimeErrorParser` to parse `errors.txt` (syntax/compiler errors) and `traceback.txt` (runtime crash dumps) and display inline error annotations and detailed stacktrace tooltips on the exact script lines in the editor, with automated deduplication so identical errors on the same line are displayed only once.
- **Granular Project Explorer Filtering:** Expanded `RenPyTreeStructureProvider` and `RenPyProjectSdkSettings` to filter compiled binaries (`*.rpyc`, `*.rpymc`, `*.rpyb`), runtime logs (`log.txt`, `traceback.txt`, `errors.txt`), and save/cache directories (`saves/`, `cache/`, `*.save`, `persistent`) with configurable options in **Settings -> Languages & Frameworks -> Ren'Py**.
- **Python SDK Type Stubs (.pyi) with Docstrings:** Added bundled `.pyi` type stubs (`RenPyStubGenerator`, `RenPyStubRootsProvider`) with rich docstrings exposing `renpy` and `store` globals, classes, parameter tables, and Sphinx-formatted hover documentation for native PyCharm code completion and type checking.
- **In-Editor Color Gutter Badges & Color Picker:** Implemented `RenPyColorLineMarkerProvider` and `RenPyColorUtil` for in-editor gutter color preview and interactive color picking for hex color literals (`#rgb`, `#rgba`, `#rrggbb`, `#rrggbbaa`), with element validity guards against `PsiInvalidElementAccessException` during color picker focus and close events.
- **SDK Path Settings UX:** Enhanced `RenPySdkConfigurable` so that when no custom SDK path is configured, the auto-detected SDK path is prefilled directly into the input field while explicitly reporting via the status label that no custom path is set (using auto-detected).
- **Comprehensive Ren'Py Project Wizard & GUI Color Customizer:** Added rich project creation matching standard Ren'Py distributions with resolution selector (1080p, 720p, 2K, 4K), 15+ built-in color scheme presets, dark/light theme background selection, and accent color picker. Added automated GUI asset copying and dynamic pixel-level image tinting (`RenPyGuiImageGenerator`, `RenPyColorThemeUtil`) for GUI buttons, bars, sliders, scrollbars, and overlays.
- **In-IDE GUI Color Customization:** Added GUI color management to **Settings -> Languages & Frameworks -> Ren'Py** (`RenPySdkConfigurable`) and a dedicated IDE action `RenPyChangeGuiColorAction` ("Change Ren'Py GUI Colors...") to update `game/gui.rpy` and dynamically recolor theme image assets in existing projects at any time.
- **Code Analysis & Inspection Descriptions:** Added standard HTML inspection descriptions for all Ren'Py inspections, modernized deprecated VFS and file chooser API usages (`guessProjectDir`, modern descriptor builders), and eliminated compiler and extension analysis warnings across the codebase.

## 1.0.0 - 2026-12-01

### Added
- **Core Syntax & Grammars:** Complete grammar support for Ren'Py scripts (`.rpy`, `.rpym`, `_ren.py`), statements (`label`, `jump`, `call`, `scene`, `show`, `hide`, `with`, `image`, `play`, `stop`, `queue`, `voice`), screen language (`screen`, UI blocks), ATL/transforms (`transform`), translations (`translate`, `old`/`new` strings) and multi-host Python injection (`$`, `python:`, expressions).
- **Indexing & Navigation:** Project-wide indices (`RenPyLabelIndex`, `RenPyStoreIndex`, `RenPyScreenIndex`, `RenPyTransformIndex`) with Go to Declaration, Find Usages, and Rename Refactoring across project files.
- **Story Flow Graph Visualization:** Interactive narrative flow visualization (`RenPyStoryFlowAction`, `RenPyStoryFlowBuilder`, `RenPyStoryFlowDialog`) with export to Mermaid (`.md`/`.mmd`), Graphviz (`.dot`), and text outlines.
- **In-Editor Asset Previews:** Gutter icons and Quick Doc hover previews for images (`game/images/`) and audio files (`game/audio/`).
- **Context-Aware Autocompletion:** Autocompletion contributors for labels, dialogue speakers, store variables/characters, screens, transforms, and image/audio assets.
- **Proactive Inspections & Quick Fixes:** Real-time IDE warnings and quick fixes for unresolved labels, duplicate labels, unreachable labels (`RenPyUnreachableLabelInspection`), unresolved screens, and missing asset files.
- **Project Scaffolding & Wizard:** New Project Wizard (`RenPyProjectGenerator` / `RenPyModuleBuilder`), `.ft` file templates in the `New...` menu, and one-click folder scaffolding (`RenPyScaffoldFoldersAction`).
- **SDK & Execution Integration:** Ren'Py SDK configuration service, "Run Game", "Lint Project", and "Build Distribution" run configurations with interactive console filters (`RenPyLintConsoleFilter`).
- **Ren'Py Launcher Integration:** One-click `.edit.py` configuration (`RenPyConfigureLauncherAction`) for opening scripts directly from the official Ren'Py GUI.
- **Editor QoL:** `RenPyCommenter`, `RenPyBraceMatcher`, `RenPyFoldingBuilder`, `RenPyQuoteHandler`, and smart `RenPyEnterHandler` indentation.
