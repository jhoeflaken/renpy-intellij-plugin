---
sessionId: f9670e3a-101a-4dc8-80f2-0ddc177fc0b5
---

# Requirements

### Overview & Goals
The goal is to elevate the Ren'Py development experience to match and exceed the capabilities of the leading VS Code Ren'Py extensions by:
1. **Expanding Ren'Py Built-in API Documentation & Code Completion:** Adding comprehensive hover documentation, signature tooltips, and context-aware code completion for all core Ren'Py functions (`renpy.*`), built-in classes (`Character`, `ImageDissolve`, `Fade`, `LiveComposite`, `Transform`, etc.), keyword parameters (e.g. `Character(name, color=..., image=..., what_prefix=...)`), built-in configurations (`config.*`, `gui.*`, `preferences.*`), and dialogue text tags (`{b}`, `{color=...}`, `{size=...}`).
2. **Comprehensive Project Explorer Filtering:** Expanding project tree filtering so that all Ren'Py-generated runtime artifacts—compiled bytecode (`*.rpyc`, `*.rpymc`, `*.rpyb`), diagnostic logs (`log.txt`, `traceback.txt`, `errors.txt`), save directories (`saves/`, `game/saves/`), and bytecode caches (`cache/`, `game/cache/`)—can be cleanly hidden by default with customizable settings.
3. **In-Editor Color Previews & Dialogue Styling:** Providing gutter color badges/pickers for hex color codes in scripts and definitions (`color="#c8ffc8"`, `gui.accent_color = "#4bc"`).

### Scope
- **In Scope:**
  - **Ren'Py Built-in API & Class Catalog:** Comprehensive database of `renpy.*` functions (e.g. `renpy.pause`, `renpy.jump`, `renpy.call`, `renpy.notify`, `renpy.music.*`, `renpy.movie_cutscene`, `renpy.random.*`), built-in displayable/transition classes (`Character`, `DynamicCharacter`, `Fade`, `Dissolve`, `Pixellate`, `MoveTransition`, `LiveComposite`, `ConditionSwitch`, `Transform`), and config variables (`config.*`, `gui.*`, `preferences.*`, `persistent.*`).
  - **Signature & Parameter Completion (`RenPyBuiltInCompletionContributor`):** Autocompletion for `Character(...)` keyword arguments (`name`, `image`, `color`, `what_prefix`, `who_outlines`, etc.) and built-in Python expressions.
  - **Enhanced Hover Documentation (`RenPyDocumentationProvider`):** Rich HTML documentation cards with parameter tables, code examples, and direct links to official Ren'Py docs.
  - **Expanded Project View Filtering (`RenPyTreeStructureProvider`):** Configurable hiding of:
    - Compiled binaries: `*.rpyc`, `*.rpymc`, `*.rpyb`
    - Runtime logs & dumps: `log.txt`, `traceback.txt`, `errors.txt`
    - Save data: `saves/`, `game/saves/`, `*.save`, `persistent`
    - Cache & temporary data: `cache/`, `game/cache/`
  - **Settings UI (`RenPySdkConfigurable` & `RenPyProjectSdkSettings`):** Checkboxes and toggles for hiding compiled files, logs, and cache/saves directories.
  - **Color Picker & Gutter Color Preview (`RenPyColorLineMarkerProvider`):** Gutter color preview and color picker integration for color hex strings.
  - **Documentation & Sprint Planning:** Integrating these features into `docs/implementatieplan-volledige-renpy-plugin.md`.

- **Out of Scope:**
  - Emulating a full external Python runtime debugger inside the bytecode interpreter.
  - Binary image/audio editing within the IDE.

### User Stories
- **As a Ren'Py scriptwriter**, I want full autocompletion and hover documentation for `Character(...)` arguments and `renpy.*` functions so that I don't have to look up syntax or parameter names in the online manual.
- **As a visual novel developer**, I want Ren'Py runtime logs (`log.txt`, `traceback.txt`), save folders (`saves/`), cache folders (`cache/`), and compiled files (`*.rpyc`) to be hidden by default in the Project Explorer so that my project tree stays clean and focused on source files.
- **As a developer**, I want to see inline color previews and easily pick colors for character dialogue and UI styles directly in the editor.

### Functional Requirements
1. **Built-in Functions, Classes & Parameter Completion:**
   - Autocompletion for `Character`, `DynamicCharacter`, `ImageDissolve`, `Fade`, `Dissolve`, `LiveComposite`, `Transform`, etc.
   - Keyword argument completion inside `Character(...)` (e.g. `name`, `color`, `image`, `what_prefix`, `what_suffix`, `who_prefix`, `who_suffix`, `who_color`, `what_color`, `who_outlines`, `what_outlines`, `window_background`, `ctc`, `callback`).
   - Autocompletion and signature help for `renpy.*` API functions.
2. **Rich Hover Documentation:**
   - Quick Doc (`Ctrl+Q` / hover) for all Ren'Py built-ins, standard classes, ATL properties, and configuration variables.
3. **Comprehensive Project Explorer Filtering:**
   - Filter `*.rpyc`, `*.rpymc`, `*.rpyb` (compiled bytecode).
   - Filter `log.txt`, `traceback.txt`, `errors.txt` (runtime log files).
   - Filter `saves/`, `game/saves/` (save directories & persistent data).
   - Filter `cache/`, `game/cache/` (cache directories).
   - Configurable options in **Settings -> Languages & Frameworks -> Ren'Py**.
4. **Color Gutter Icons & Previews:**
   - Render color swatches in the editor gutter for hex color literals (`"#ffffff"`, `"#c8ffc8"`, `"#4bc"`).
   - Allow color choosing via JetBrains Color Picker dialog.

# Technical Design

### Current Implementation
- `RenPyDocumentationProvider` has basic entries for major statements and a few `renpy.*` functions (`renpy.pause`, `renpy.jump`, `renpy.call`, `renpy.notify`).
- `RenPyStoreCompletionContributor` provides autocompletion for user-defined characters and store variables.
- `RenPyTreeStructureProvider` filters compiled bytecode `*.rpyc`, `*.rpymc`, `*.rpyb`.
- `RenPyProjectSdkSettings` has `hideCompiledFiles: Boolean`.

### Key Decisions
1. **Comprehensive Built-in Catalog (`RenPyBuiltInCatalog`):**
   - Create a centralized catalog containing structured definitions (name, category, parameters, default values, documentation, examples, doc URL) for:
     - Classes: `Character`, `DynamicCharacter`, `ImageDissolve`, `Fade`, `Dissolve`, `Pixellate`, `MoveTransition`, `LiveComposite`, `Transform`, etc.
     - `renpy.*` API functions (over 80+ common Ren'Py Python API functions).
     - `config.*`, `gui.*`, `preferences.*`, and `persistent.*` variables.
2. **Granular Project Explorer Filtering Options:**
   - Expand `RenPyProjectSdkSettings` to support:
     - `hideCompiledFiles`: `*.rpyc`, `*.rpymc`, `*.rpyb` (default: true).
     - `hideRuntimeLogs`: `log.txt`, `traceback.txt`, `errors.txt` (default: true).
     - `hideCacheAndSaves`: `cache/`, `saves/`, `game/cache/`, `game/saves/` (default: true).
3. **Color Gutter & Line Marker Provider (`RenPyColorLineMarkerProvider`):**
   - Use JetBrains `LineMarkerProvider` to detect hex color literals (`#rgb`, `#rgba`, `#rrggbb`, `#rrggbbaa`) inside strings and assignments, rendering clickable color icons.

### Components & File Structure
- `src/main/kotlin/io/mayasoft/renpy/catalog/RenPyBuiltInCatalog.kt`: Database of built-in functions, classes, arguments, and configs.
- `src/main/kotlin/io/mayasoft/renpy/language/RenPyBuiltInCompletionContributor.kt`: Code completion for built-in classes, functions, and named parameters.
- `src/main/kotlin/io/mayasoft/renpy/doc/RenPyDocumentationProvider.kt`: Expanded documentation lookup backed by `RenPyBuiltInCatalog`.
- `src/main/kotlin/io/mayasoft/renpy/colors/RenPyColorLineMarkerProvider.kt`: Color swatches and picker in the gutter.
- `src/main/kotlin/io/mayasoft/renpy/project/view/RenPyTreeStructureProvider.kt`: Updated multi-criteria node filtering.
- `src/main/kotlin/io/mayasoft/renpy/project/sdk/RenPyProjectSdkSettings.kt`: Settings model with extended filtering flags.
- `src/main/kotlin/io/mayasoft/renpy/project/sdk/RenPySdkConfigurable.kt`: UI checkboxes for filtering preferences.

### Architecture Diagram
```mermaid
graph TD
    A[RenPyBuiltInCatalog] -->|Supplies API metadata| B[RenPyDocumentationProvider]
    A -->|Supplies function/class/param signatures| C[RenPyBuiltInCompletionContributor]
    D[Editor Buffer] -->|Hex Color Regex| E[RenPyColorLineMarkerProvider]
    E -->|Renders Gutter Icons| F[IDE Color Picker]
    G[Project Explorer Tree] -->|Queries Settings| H[RenPyTreeStructureProvider]
    I[RenPyProjectSdkSettings] -->|hideCompiledFiles, hideRuntimeLogs, hideCacheAndSaves| H
    H -->|Filters Nodes| J[Clean Project Tree]
```

# Testing

### Validation Approach
Automated fixture tests will verify:
1. Built-in function and class parameter autocompletion (e.g. `Character(` offers `color=`, `image=`, `what_prefix=`, etc.).
2. Quick documentation generation for `Character`, `renpy.music.play`, `config.name`, etc.
3. Project tree filtering for `log.txt`, `traceback.txt`, `errors.txt`, `saves/`, `cache/`, and `*.rpyc` when enabled/disabled.
4. Color line marker detection for hex color codes.

### Test Files
- `src/test/kotlin/io/mayasoft/renpy/catalog/RenPyBuiltInCatalogTest.kt`
- `src/test/kotlin/io/mayasoft/renpy/doc/RenPyDocumentationProviderTest.kt`
- `src/test/kotlin/io/mayasoft/renpy/project/view/RenPyTreeStructureProviderTest.kt`
- `src/test/kotlin/io/mayasoft/renpy/colors/RenPyColorLineMarkerProviderTest.kt`

# Delivery Steps

### ✓ Step 1: Baseline Architecture, Parser, Project Wizard & Core Features (Sprint 1-7)
Core grammar, hybrid lexing, SDK run/lint, project wizard, store indexing, asset navigation, and story flow graph implemented.

### ✓ Step 2: Implement Built-in API Catalog, Character Parameter Completion & Enhanced Hover Documentation
Create a centralized Ren'Py API catalog and provide rich signature help, parameter autocompletion, and comprehensive documentation for built-in functions, classes, and configurations.

- Implement `RenPyBuiltInCatalog` with full definitions for `Character`, `renpy.*` API functions, `config.*`, `gui.*`, and standard transitions.
- Build `RenPyBuiltInCompletionContributor` supporting keyword parameter completion inside `Character(...)` calls and `renpy.*` calls.
- Extend `RenPyDocumentationProvider` to provide detailed documentation cards with parameters, return types, code samples, and official documentation links.
- Add fixture tests in `RenPyDocumentationProviderTest` and `RenPyBuiltInCatalogTest`.

### ✓ Step 3: Expand Project View Filtering for Runtime Logs, Dumps, Saves & Cache Folders
Hide all Ren'Py runtime artifacts from the Project View by default with configurable options in Settings.

- Extend `RenPyTreeStructureProvider` to filter runtime logs (`log.txt`, `traceback.txt`, `errors.txt`), save directories (`saves/`, `game/saves/`, `*.save`, `persistent`), and cache directories (`cache/`, `game/cache/`).
- Update `RenPyProjectSdkSettings` and `RenPySdkConfigurable` with dedicated checkboxes:
  - Hide compiled Ren'Py files (`*.rpyc`, `*.rpymc`, `*.rpyb`)
  - Hide runtime log & crash files (`log.txt`, `traceback.txt`, `errors.txt`)
  - Hide cache and save directories (`cache/`, `saves/`)
- Extend `RenPyTreeStructureProviderTest` and `RenPyProjectSdkSettingsTest` to validate filtering for all file and folder types.

### ✓ Step 4: Add In-Editor Color Gutter Previews & Color Picker Integration
Provide visual feedback and editing for color codes in scripts.

- Implement `RenPyColorLineMarkerProvider` to detect hex colors (`#rgb`, `#rrggbb`, `#rrggbbaa`) in `.rpy` scripts.
- Render gutter color badges and integrate with JetBrains color picker dialog to allow in-place color modification.
- Add fixture tests for color detection and replacement.