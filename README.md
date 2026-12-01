# Ren'Py Plugin for JetBrains IDEs

[![JetBrains Platform](https://img.shields.io/badge/JetBrains%20Platform-Plugin-blue)][jb:platform]
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen)]()

Native Ren'Py language support for developing visual novels in JetBrains IDEs (PyCharm, IntelliJ IDEA).

---

## 📖 Overview

The **Ren'Py Plugin** provides deep integration and intelligence for Ren'Py script files (`.rpy`) within JetBrains IDEs. It helps visual novel creators write, navigate, understand, and debug scripts with native platform features.

### ✨ Implemented Features

- **New Project Wizard & Scaffolding:** Interactive project wizard (`DirectoryProjectGenerator` / `ModuleBuilder`) with project templates (*Standard Visual Novel*, *Minimal Game*), automatic folder scaffolding (`game/images/`, `game/audio/`, `game/gui/`, `game/tl/`), and standard config files (`options.rpy`, `screens.rpy`, `gui.rpy`, `script.rpy`, `README.md`, `.gitignore`).
- **Contextual New Menu & File Templates:** Direct creation of `.rpy` scripts, `.rpym` modules, `_ren.py` Python files, screens, and Markdown design documents (`Story Outline.md`, `Character Sheet.md`).
- **Lexer & Parser:** Full logical line scanner, physical line reader, indentation processor (`INDENT`/`DEDENT` tokens), and token merger integrated with Grammar-Kit and JFlex.
- **Complete Syntax & PSI Coverage:**
  - Control flow: `label` (with scoped local `.sub_label`), `menu`, `jump`, `call` (with `pass` and `from`), `return`, `if`/`elif`/`else`, `while`, `pass`.
  - Data & Stores: `define`, `default`, character declarations, `$`, and multi-line `python:` blocks.
  - Visuals & Media: `scene`, `show`, `hide`, `with`, `image`, `play`, `stop`, `queue`, `voice`.
  - UI & Animation: `screen <name>(...)` definitions with UI layouts and `transform <name>(...)` with ATL blocks.
  - Localization & Translations: `translate <lang> <target>:`, `translate strings:` with `old`/`new`, `translate style:`, and `translate python:`.
- **Project-Wide Navigation & Autocompletion:**
  - `RenPyLabelIndex` for project-wide label indexing, navigation, and completion.
  - `RenPyStoreIndex` for project-wide store/character/variable indexing, navigation, and completion.
  - `RenPyScreenIndex` and `RenPyTransformIndex` for screen and transform navigation and autocompletion.
  - `RenPyAssetUtil` for asset discovery (`images/`, `audio/`), cross-file asset resolving, and asset autocompletion.
- **Visuals & In-Editor Previews:** Gutter icons for images with clickable line markers and rich hover documentation cards with image previews and audio metadata.
- **Hover & Quick Documentation:** Full Quick Doc cards (`Ctrl+Q` / `F1`) for statements (`label`, `scene`, `show`, `screen`, `transform`, etc.), built-in variables (`config.*`, `gui.*`, `renpy.*`, `Character`), and ATL properties (`xalign`, `linear`, `ease`) with links to official documentation.
- **Structure View & Breadcrumbs:** `StructureViewTreeElement` overview of labels, screens, transforms, images, definitions, and translations in the Structure Tool Window.
- **Find Usages & Safe Rename Refactoring:** Full support for finding usages and renaming labels, store declarations, screens, and transforms across the entire project.
- **Proactive Inspections & Quick Fixes:** In-editor warnings for unresolved labels (with "Create label" quick fix), duplicate labels, unresolved screens (with "Create screen" quick fix), and missing asset files.
- **SDK & Execution Integration:** Automatic Ren'Py SDK detection, persistent project settings, and Run Configurations for running games (`renpy <dir> run`), linting (`renpy <dir> lint`), and building standalone distributions (`renpy <dir> distribute`).
- **Official Launcher Integration:** One-click generation of `.edit.py` integration files to open scripts and syntax errors from the Ren'Py Launcher directly in PyCharm/IntelliJ.
- **Editor Typing QoL:** Auto-closing paired quotes (`"`, `'`), line commenting (`#`), paired brace matching (`()`, `[]`, `{}`), smart Enter auto-indentation after colons (`:`), and intelligent code folding.

---

## 🛠️ Requirements & Baseline

- **Target IDE:** PyCharm 2026.3 (`PY-263.7307.206`) / IntelliJ Platform 2026.3
- **Python Module:** `com.intellij.modules.python` (bundled in PyCharm or installed as plugin)
- **Ren'Py SDK Baseline:** Ren'Py 8.6.2

---

## 🏗️ Building and Testing

Run all unit and integration tests:

```bash
./gradlew test
```

Build the plugin distribution zip:

```bash
./gradlew buildPlugin
```

Run an interactive IDE instance with the plugin loaded:

```bash
./gradlew runIde
```

---

## 🗺️ Roadmap & Documentation

For detailed architectural decisions and the upcoming milestone roadmap, see the [Documentation](docs/):
- [Implementatieplan (Actuele roadmap)](docs/implementatieplan-volledige-renpy-plugin.md)
- [Versiematrix & Testproject](docs/versiematrix.md)
- [Scanner & Lexer Architectuur](docs/scanner-vergelijking.md)
- [Parser & Python-injectie Ontwerp](docs/jflex-grammar-kit-proef.md)

---

## 📄 License

Distributed under the Apache 2.0 License.

[jb:platform]: https://platform.jetbrains.com/
