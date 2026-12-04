---
sessionId: f9670e3a-101a-4dc8-80f2-0ddc177fc0b5
---

# Requirements

### Overview & Goals
The goal is to provide visual novel authors with immediate semantic validation and rich code completion for character dialogue speakers and store definitions (`define`, `default`, `$`), eliminating runtime crashes from undefined characters:
1. **Unresolved Dialogue Speaker & Store Reference Inspection:** Detect when an author uses a dialogue statement (e.g. `a "Say something"`) without defining the speaker `a` (via `define a = Character("...")`, `default a = ...`, or `$ a = ...`), highlighting it with an informative warning and a one-click Quick Fix to generate the definition.
2. **Context-Resilient Character & Store Autocompletion:** Ensure that pressing `Ctrl+Space` or typing at statement start immediately suggests all defined characters, `define`/`default` variables, and built-in speakers—even on fresh or incomplete lines where a full string has not yet been typed.
3. **Clarification of Engine & Interpreter Independence:** Ensure all character validation and autocompletion function autonomously via the plugin's dedicated indices (`RenPyStoreIndex`, `RenPyStorePsiReference`), with zero dependency on an external Python interpreter.

### Scope
- **In Scope:**
  - **`RenPyUnresolvedSpeakerInspection`:** Realtime editor inspection flagging undefined speakers in `sayStatement` (`storeReference`).
  - **Built-in Speaker Whitelist:** Automatically whitelist standard Ren'Py special speakers: `narrator`, `extend`, `centered`, `vcentered`, `name_only`, `adv`, `nvl`, and `alt`.
  - **Quick Fixes:**
    - *"Define character 'define <name> = Character(\"<Name>\")'"*: inserts character definition in `script.rpy` or the current file.
    - *"Define variable 'default <name> = False'"*: inserts default store variable.
  - **Expanded Completion Triggering (`RenPyStoreCompletionContributor`):** Broaden completion triggers beyond strictly formed `sayStatement` AST nodes to include statement starts, `otherStatement` fallbacks, menu choices, and Python store expressions.
  - **I18n & Inspection Metadata:** HTML inspection description and localized messages in `MessageBundle.properties`.
  - **Automated Fixture Tests:** Verification of unresolved speaker warnings, quick fixes, and completion triggers.

- **Out of Scope:**
  - Dynamic runtime character definition via external network payloads or binary C-extensions.

### User Stories
- **As a visual novel writer**, I want the IDE to warn me with a yellow underline if I type `a "Hello!"` without having defined `define a = Character("Alice")`, so that I don't encounter NameError crashes when playing the game.
- **As a developer**, I want a quick fix (`Alt+Enter`) on an undefined character that automatically adds `define a = Character("A")` for me.
- **As a writer**, I want pressing `Ctrl+Space` at the beginning of an indented line to immediately list all my defined characters (`Character`) and store variables (`define`/`default`) with their preview values, without requiring a Python virtualenv.

### Functional Requirements
1. **Unresolved Speaker & Store Inspection (`RenPyUnresolvedSpeakerInspection`):**
   - Inspects `sayStatement` elements containing a `storeReference`.
   - Resolves references using `RenPyStorePsiReference.multiResolve(false)`.
   - If no target declaration is found across the project and the identifier is not in the built-in speaker whitelist (`narrator`, `extend`, `centered`, `vcentered`, `name_only`, `adv`, `nvl`, `alt`), flags the reference with a warning.
   - Provides quick fixes to define as `Character` or `default` variable.
2. **Context-Resilient Autocompletion (`RenPyStoreCompletionContributor`):**
   - Extends completion to statement positions (indented blocks, statement heads, incomplete lines) rather than only inside fully-formed `sayStatement` PSI elements.
   - Offers distinct visual presentation for characters (`RenPyStoreKind.CHARACTER`), constants (`DEFINE`), variables (`DEFAULT`, `VARIABLE`), showing bold styling, types, and values (`= Character("...")`).
3. **Zero Python Interpreter Requirement:**
   - Functions 100% through the plugin's internal `RenPyStoreIndex` and AST cache without requiring Python SDK/interpreter configuration.

# Technical Design

### Current Implementation
- `RenPy.bnf` parses `sayStatement ::= storeReference? STRING NEWLINE`.
- `RenPyStoreReferenceMixin` provides `RenPyStorePsiReference` which searches `RenPyStoreIndex` across the project.
- The parser does not flag undefined characters because parsers in IntelliJ only enforce grammatical syntax; semantic resolution checks belong in a `LocalInspectionTool`.
- `RenPyStoreCompletionContributor` previously checked `PsiTreeUtil.getParentOfType(position, RenPySayStatement::class.java) != null`, which evaluated to `false` when typing on an incomplete line before the string literal existed.

### Key Decisions
1. **Dedicated Inspection (`RenPyUnresolvedSpeakerInspection`):**
   - Create a `LocalInspectionTool` registered under `inspection.renpy.group.name`.
   - Checks `sayStatement.storeReference` and other store references in Ren'Py script blocks.
   - Respects Ren'Py built-in speaker symbols (`narrator`, `extend`, `centered`, `vcentered`, `name_only`, `adv`, `nvl`, `alt`).
2. **Quick Fix for Instant Definition (`RenPyDefineCharacterQuickFix`):**
   - `Alt+Enter` on an undefined speaker creates a `define <name> = Character("<Name>")` statement, placing it cleanly at the top of the file or after existing `define` blocks.
3. **Relaxed Completion Pattern in `RenPyStoreCompletionContributor`:**
   - Trigger completions whenever the cursor is in a Ren'Py file at statement level (not inside comments, string content, or keyword tokens).
   - Merge results from `RenPyStoreIndex` with active buffer edits via `storesIn(file)`.

### Components & File Structure
- `src/main/kotlin/io/mayasoft/renpy/inspections/RenPyUnresolvedSpeakerInspection.kt`: LocalInspectionTool checking unresolved speakers.
- `src/main/kotlin/io/mayasoft/renpy/quickfixes/RenPyDefineCharacterQuickFix.kt`: QuickFix adding character definitions.
- `src/main/kotlin/io/mayasoft/renpy/language/RenPyStoreCompletionContributor.kt`: Enhanced context-aware completion contributor.
- `src/main/resources/inspectionDescriptions/RenPyUnresolvedSpeaker.html`: Inspection documentation.
- `src/main/resources/messages/MessageBundle.properties`: Localized inspection and quick fix messages.
- `src/main/resources/META-INF/plugin.xml`: Registration of the inspection and completion contributor.

### Architecture Diagram
```mermaid
graph TD
    A[Editor Buffer: e 'Hello'] -->|sayStatement.storeReference| B[RenPyStorePsiReference]
    B -->|Query Project Index| C[RenPyStoreIndex]
    C -->|Found?| D{Resolved?}
    D -->|Yes| E[Normal Highlighting]
    D -->|No & Whitelisted?| E
    D -->|No & Not Whitelisted| F[RenPyUnresolvedSpeakerInspection]
    F -->|Warning Marker| G[Editor Warning Underline]
    G -->|Alt+Enter| H[RenPyDefineCharacterQuickFix]
    H -->|Inserts| I[define e = Character('Eileen')]

    J[Editor Typing: a<caret>] -->|Trigger Completion| K[RenPyStoreCompletionContributor]
    K -->|Fetches All Symbols| C
    K -->|Displays Suggestions| L[Completion Popup: Characters & Stores]
```

# Testing

### Validation Approach
Automated fixture tests will verify:
1. `RenPyUnresolvedSpeakerInspectionTest`:
   - Undefined speaker `a "Hello"` produces an inspection warning.
   - Defined speaker `define a = Character("Alice")` -> `a "Hello"` produces NO warning.
   - Whitelisted built-in speakers (`narrator "Text"`, `extend " more"`, `centered "Middle"`, etc.) produce NO warning.
   - Applying `RenPyDefineCharacterQuickFix` adds `define a = Character("A")` and resolves the warning.
2. `RenPyStoreCompletionTest`:
   - Autocompletion triggers on incomplete lines `a<caret>` and suggests defined characters and variables with icons and value previews.
   - Completion works seamlessly across multiple project files without a Python interpreter.

### Test Files
- `src/test/kotlin/io/mayasoft/renpy/inspections/RenPyUnresolvedSpeakerInspectionTest.kt`
- `src/test/kotlin/io/mayasoft/renpy/language/RenPyStoreCompletionTest.kt`

# Delivery Steps

### ✓ Step 1: Implement Unresolved Speaker Inspection and Quick Fixes
Provide realtime detection and quick fixes for undefined dialogue characters and store references.

- Implement `RenPyUnresolvedSpeakerInspection` extending `LocalInspectionTool` to check `sayStatement.storeReference` against `RenPyStoreIndex` and built-in speaker whitelist.
- Implement `RenPyDefineCharacterQuickFix` and `RenPyDefineVariableQuickFix` to generate definitions with `Alt+Enter`.
- Create `src/main/resources/inspectionDescriptions/RenPyUnresolvedSpeaker.html` and register in `plugin.xml` and `MessageBundle.properties`.
- Add automated test suite in `RenPyUnresolvedSpeakerInspectionTest`.

### ✓ Step 2: Broaden Store & Character Autocompletion at Statement Level
Ensure characters and `define`/`default` variables are suggested instantly upon typing at statement heads and incomplete lines.

- Update `RenPyStoreCompletionContributor` to trigger at all valid statement positions without requiring an existing `sayStatement` or `STRING` token.
- Ensure characters (`Character`), constants (`define`), and variables (`default`, `$`) display appropriate type indicators and value previews.
- Extend `RenPyStoreCompletionTest` with test cases for incomplete line completions and cross-file suggestions.