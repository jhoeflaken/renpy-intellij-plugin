<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Renpy-intellij-plugin Changelog

## [Unreleased]

## [1.0.0] - 2026-12-01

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
