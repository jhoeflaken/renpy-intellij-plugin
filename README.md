# Ren'Py Plugin for JetBrains IDEs

[![JetBrains Platform](https://img.shields.io/badge/JetBrains%20Platform-Plugin-blue)][jb:platform]
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen)]()
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

Native Ren'Py language support and visual novel authoring toolkit for JetBrains IDEs (PyCharm, IntelliJ IDEA).

---

## 📖 Overview

The **Ren'Py Plugin** provides deep language intelligence, interactive story visualization, visual media previewing, and native project lifecycle integration for Ren'Py visual novels within JetBrains IDEs.

### ✨ Key Capabilities

- **New Project Wizard & Scaffolding:** Interactive project wizard (`DirectoryProjectGenerator` / `RenPyModuleBuilder`) supporting *Standard Visual Novel* and *Minimal Game* templates with complete folder scaffolding (`game/images/`, `game/audio/`, `game/gui/`, `game/tl/`) and initial configuration files (`options.rpy`, `screens.rpy`, `gui.rpy`, `script.rpy`, `README.md`, `.gitignore`).
- **Contextual New Menu & File Templates:** Direct creation of `.rpy` scripts, `.rpym` modules, `_ren.py` Python files, screens, and Markdown design documents (`Story Outline.md`, `Character Sheet.md`).
- **Two-Phase Hybrid Lexer & Parser:** Full logical line scanner, physical line reader, indentation processor (`INDENT`/`DEDENT` tokens), and token merger integrated with Grammar-Kit and JFlex.
- **Multi-Host Python Language Injection:** Seamless syntax highlighting, navigation, and type checking for inline `$ expression`, multi-line `python:` blocks, store assignments, condition expressions, and argument lists.
- **Full Ren'Py DSL Coverage:**
  - Control flow: `label` (with scoped local `.sub_label`), `menu`, `jump`, `call` (with `pass` and `from`), `return`, `if`/`elif`/`else`, `while`, `pass`.
  - Data & Stores: `define`, `default`, character declarations, `$`, and multi-line `python:` blocks.
  - Visuals & Media: `scene`, `show`, `hide`, `with`, `image`, `play`, `stop`, `queue`, `voice`.
  - UI & Animation: `screen <name>(...)` definitions with UI layouts and `transform <name>(...)` with ATL blocks.
  - Localization: `translate <lang> <target>:`, `translate strings:` with `old`/`new`, `translate style:`, and `translate python:`.
- **Project-Wide Indexes & Autocompletion:**
  - `RenPyLabelIndex` for project-wide label indexing, navigation, and completion.
  - `RenPyStoreIndex` for project-wide store/character/variable indexing, navigation, and completion.
  - `RenPyScreenIndex` and `RenPyTransformIndex` for screen and transform navigation and autocompletion.
  - `RenPyAssetUtil` for asset discovery (`images/`, `audio/`), cross-file asset resolving, and asset autocompletion.
- **Story Flow Graph Visualizer:** Interactive narrative flowchart dialog displaying branching story graphs with export options to Mermaid (`.md`/`.mmd`), Graphviz (`.dot`), and hierarchical text outlines.
- **Visuals & In-Editor Previews:** Gutter icons for images with clickable line markers and rich hover documentation cards with image previews, dimensions, and audio metadata.
- **Hover & Quick Documentation:** Full Quick Doc cards (`Ctrl+Q` / `F1`) for statements, built-in variables (`config.*`, `gui.*`, `renpy.*`, `Character`), and ATL properties with direct links to official Ren'Py documentation.
- **Structure View & Navigation:** Hierarchy tree in the Structure Tool Window for labels, screens, transforms, images, definitions, and translations.
- **Find Usages & Safe Rename Refactoring:** Project-wide usage discovery and safe renaming for labels, store declarations, screens, and transforms.
- **Proactive Inspections & Quick Fixes:** Real-time warnings for unresolved labels (with "Create label" quick fix), duplicate labels, unreachable labels (with "Safe delete label" quick fix), unresolved screens, and missing media assets.
- **SDK & Execution Integration:** Automatic SDK detection, persistent SDK settings, interactive Run Configurations (`run`, `lint`, `distribute`), and console hyperlinks.
- **Official Launcher Integration:** One-click generation of `.edit.py` integration files to open scripts and syntax errors from the Ren'Py Launcher directly in PyCharm/IntelliJ.
- **Editor Typing QoL:** Auto-closing paired quotes (`"`, `'`), line commenting (`#`), paired brace matching (`()`, `[]`, `{}`), smart Enter auto-indentation after colons (`:`), and intelligent code folding.

---

## 🏛️ System Architecture

### 1. C4 Context Diagram (System in Environment)

The C4 Context diagram illustrates the high-level boundary of the Ren'Py IntelliJ Plugin and its interactions within the broader visual novel development environment:

```mermaid
C4Context
    title C4 Context Diagram - Ren'Py IntelliJ Plugin Ecosystem

    Person(developer, "Visual Novel Creator", "Writes story scripts, screens, logic, and organizes assets.")
    
    System(plugin, "Ren'Py IntelliJ Plugin", "Provides language intelligence, navigation, previews, inspections, and project workflows within JetBrains IDEs.")
    
    System_Ext(ide, "JetBrains IDE Platform", "IntelliJ IDEA / PyCharm (PSI, Virtual File System, Indexing, Run Manager, Editor UI).")
    System_Ext(sdk, "Ren'Py SDK", "Ren'Py runtime executable (renpy.exe / renpy.sh / renpy.py) for running, linting, and distributing visual novels.")
    System_Ext(launcher, "Ren'Py Launcher", "Official Ren'Py GUI launcher integrated via .edit.py command bridge.")
    SystemDb_Ext(filesystem, "Project Filesystem", "Visual novel directory structure (game/, audio/, images/, gui/, tl/, *.rpy, *.rpym, _ren.py).")

    Rel(developer, ide, "Writes code, navigates labels, triggers run/lint/graph actions")
    Rel(ide, plugin, "Delegates lexing, parsing, reference resolution, highlighting, and tooling")
    Rel(plugin, filesystem, "Scans media assets, reads/writes project files and templates")
    Rel(plugin, sdk, "Executes game, lint, and build commands via CLI process")
    Rel(launcher, ide, "Opens files at specific line numbers via .edit.py script bridge")
```

#### Diagram Explanation
- **Visual Novel Creator:** The primary actor interacting with IntelliJ IDEA / PyCharm to author story scripts, design interface screens, organize audio/visual assets, and debug branching dialogue.
- **Ren'Py IntelliJ Plugin & IDE Platform:** The core system running inside the JetBrains IDE host process. The IDE delegates file type detection, parsing, indexing, reference resolution, syntax highlighting, and execution configuration to the plugin.
- **Project Filesystem:** The standard Ren'Py directory tree (`game/`, `game/images/`, `game/audio/`, `game/gui/`, `game/tl/`). The plugin scans and indexes files within this hierarchy to provide cross-file symbol and asset intelligence.
- **Ren'Py SDK:** The external runtime engine. The plugin invokes CLI processes (`renpy <dir> run`, `renpy <dir> lint`, `renpy <dir> distribute`) to validate, execute, and package games without leaving the IDE.
- **Ren'Py Launcher Bridge (`.edit.py`):** An integration script allowing the official Ren'Py GUI launcher to open project files directly in the JetBrains IDE positioned at the exact line number of any reported syntax or runtime error.

---

### 2. C4 Container Diagram (Plugin Subsystems)

The C4 Container diagram shows the decomposition of the plugin into modular, decoupled subsystems and their internal dependencies within the IDE process:

```mermaid
C4Container
    title C4 Container Diagram - Plugin Subsystems Architecture

    Container_Boundary(c1, "Ren'Py Plugin Subsystems") {
        Component(lexer_parser, "Lexer & Parser Subsystem", "RenPyParserLexer, JFlex, LogicalLineScanner, IndentationProcessor, Grammar-Kit", "Transforms raw text into indentation-aware Ren'Py AST/PSI tree.")
        Component(python_injector, "Multi-Host Python Injector", "RenPyPythonInjector, RenPyPythonHostMixin", "Injects native Python language support into inline '$', 'python:' blocks, and expressions.")
        Component(index_engine, "Indexing & Reference Engine", "RenPyLabelIndex, RenPyStoreIndex, RenPyScreenIndex, RenPyTransformIndex", "Fast file-based indexing and cached poly-variant reference resolution.")
        Component(asset_subsystem, "Asset Discovery & Preview Engine", "RenPyAssetUtil, LineMarkerProvider, DocumentationProvider", "Discovers images/audio, provides gutter icons, image thumbnails, and audio metadata.")
        Component(story_flow, "Story Flow Analyzer", "RenPyStoryFlowBuilder, RenPyStoryFlowDialog", "Extracts branching narrative graph and renders Mermaid/DOT/Outline visual diagrams.")
        Component(code_insight, "Code Insight & Refactoring", "RenPyStructureView, FindUsages, RenameHandler, Inspections, QuickFixes", "Provides structure views, safe renaming, and static analysis warnings.")
        Component(project_exec, "Project Lifecycle & Execution", "RenPyProjectGenerator, RenPyRunConfiguration, RenPySdkUtil, LauncherIntegration", "Project wizard, folder scaffolding, SDK configuration, and run/lint runners.")
    }

    Rel(lexer_parser, python_injector, "Provides host PSI elements for injection")
    Rel(lexer_parser, index_engine, "Provides declarations & references for indexing")
    Rel(index_engine, code_insight, "Supplies cross-file resolution and usage targets")
    Rel(index_engine, story_flow, "Supplies label definitions and jumps")
    Rel(asset_subsystem, code_insight, "Supplies asset references and preview icons")
    Rel(project_exec, index_engine, "Creates standard project layouts and files")
```

#### Diagram Explanation
- **Lexer & Parser Subsystem:** Ingests raw source text and produces an indentation-accurate AST and PSI tree representation of Ren'Py statements, blocks, dialogue, screens, and transforms.
- **Multi-Host Python Injector:** Bridges Ren'Py's Python execution blocks (`$`, `python:`, conditionals) into IntelliJ's native Python plugin ecosystem using `MultiHostInjector`, granting full Python syntax checking, autocompletion, and inspection within `.rpy` files.
- **Indexing & Reference Engine:** Uses high-throughput file-based indices (`ScalarIndexExtension`) and `CachedValuesManager` to store and query labels, store variables (`define`, `default`), screens, and transforms without performing full-AST scans on every keystroke.
- **Asset Discovery & Preview Engine:** Discovers project images and audio files, resolving asset references and rendering gutter icons, hover thumbnail previews, and audio duration metadata.
- **Story Flow Analyzer:** Traverses the PSI tree across all script files to construct an in-memory graph of labels, jumps, calls, and menu choices, rendering interactive Mermaid, Graphviz DOT, and outline diagrams.
- **Code Insight & Refactoring:** Provides structure tree views, project-wide Find Usages, safe Rename refactoring for labels and variables, and static code inspections with quick fixes.
- **Project Lifecycle & Execution:** Implements the New Project Wizard (`DirectoryProjectGenerator` / `ModuleBuilder`), folder scaffolding actions, persistent SDK settings, and Run/Lint configurations with clickable console stack traces.

---

### 3. C4 Component Diagram: Lexing & Parsing Subsystem

The Ren'Py language uses Python-like significant indentation (`INDENT`/`DEDENT`) alongside multi-line bracket expressions and explicit line continuations (`\`). Standard lexers cannot emit indentation tokens without state explosion. The plugin solves this with a **Two-Phase Hybrid Lexing Pipeline**:

```mermaid
graph TD
    subgraph Raw_Source ["Raw Source"]
        A["Source Text / Document"]
    end

    subgraph Phase_1 ["Phase 1: Lexical Scan"]
        B["RenPyFlexLexer (JFlex)"] -->|"Basic Tokens: IDENTIFIER, STRING, SYMBOLS"| C["Lexical Token Stream"]
    end

    subgraph Phase_2 ["Phase 2: Logical Line Scanner"]
        D["PhysicalLineReader"] -->|"CRLF/LF normalized lines"| E["RenPyLogicalLineScanner"]
        E -->|"Tracks brackets (), [], {}, strings & continuations"| F["Logical Lines with Column Indent"]
    end

    subgraph Phase_3 ["Phase 3: Indentation Processing"]
        F --> G["RenPyIndentationProcessor"]
        G -->|"Maintains Indentation Stack"| H["INDENT, DEDENT, NEWLINE Events"]
    end

    subgraph Phase_4 ["Phase 4: Token Merging & PSI Parsing"]
        C --> I["RenPyTokenMerger"]
        H --> I
        I --> J["Synthetic Token Stream"]
        J --> K["RenPyParser (Grammar-Kit BNF)"]
        K --> L["Ren'Py AST / PSI Tree"]
    end

    A --> B
    A --> D
```

#### Diagram Explanation
1. **Raw Source Ingestion:** The source document is processed in parallel by two synchronized scanners without mutating source character offsets.
2. **Phase 1 (Lexical Scan):** `RenPyFlexLexer` (generated by JFlex) scans basic lexical tokens (keywords, identifiers, numbers, string literals, and operators) strictly based on regular expressions.
3. **Phase 2 (Logical Line Scanner):** `RenPyLogicalLineScanner` reads normalized physical lines, keeping track of bracket nesting depth (`()`, `[]`, `{}`), multi-line triple-quoted strings, and trailing backslash (`\`) continuations to group multiple physical lines into a single logical line.
4. **Phase 3 (Indentation Processing):** `RenPyIndentationProcessor` maintains an indentation level stack based on the column offset of each logical line's first non-whitespace character, generating synthetic `INDENT`, `DEDENT`, and `NEWLINE` boundary events.
5. **Phase 4 (Token Merging & PSI Parsing):** `RenPyTokenMerger` interleaves the JFlex lexical token stream with the synthetic indentation tokens. The resulting merged token stream is fed into `RenPyParser` (generated from `RenPy.bnf` via Grammar-Kit), building a rich AST and PSI tree.

---

## 🧩 Class Diagrams

### 1. PSI & Reference Architecture

The class diagram below illustrates the relationship between the PSI elements, reference mixins, file-based indices, and resolution mechanisms:

```mermaid
classDiagram
    class PsiElement {
        <<IntelliJ Platform>>
        +getProject() Project
        +getContainingFile() PsiFile
    }

    class RenPyFile {
        +getFileType() RenpyFileType
    }

    class RenPyNamedElementMixin {
        <<abstract>>
        +getName() String
        +setName(newName: String) PsiElement
        +getNameIdentifier() PsiElement
    }

    class RenPyLabelStatement {
        +getLabelDeclaration() RenPyLabelDeclaration
    }

    class RenPyLabelDeclaration {
        +getName() String
    }

    class RenPyLabelReferenceMixin {
        <<abstract>>
        +getReference() PsiReference
        +getReferences() Array~PsiReference~
    }

    class RenPyStoreDeclaration {
        +getName() String
    }

    class RenPyStoreReferenceMixin {
        <<abstract>>
        +getReference() PsiReference
    }

    class RenPyLabelIndex {
        <<FileBasedIndex>>
        +NAME ID~String, Void~
        +indexer: DataIndexer
    }

    class RenPyStoreIndex {
        <<FileBasedIndex>>
        +NAME ID~String, Void~
        +indexer: DataIndexer
    }

    PsiElement <|-- RenPyFile
    PsiElement <|-- RenPyNamedElementMixin
    RenPyNamedElementMixin <|-- RenPyLabelDeclaration
    RenPyNamedElementMixin <|-- RenPyStoreDeclaration
    PsiElement <|-- RenPyLabelStatement
    PsiElement <|-- RenPyLabelReferenceMixin
    PsiElement <|-- RenPyStoreReferenceMixin

    RenPyLabelReferenceMixin ..> RenPyLabelIndex : queries cross-file candidates
    RenPyStoreReferenceMixin ..> RenPyStoreIndex : queries cross-file candidates
    RenPyLabelStatement *-- RenPyLabelDeclaration
```

#### Diagram Explanation
- **`PsiElement` & `RenPyFile`:** The foundational IntelliJ PSI node representing the file root for `.rpy` and `.rpym` scripts.
- **`RenPyNamedElementMixin`:** An abstract PSI base implementing IntelliJ's `PsiNamedElement` contract (`getName()`, `setName()`, `getNameIdentifier()`). It serves as the common denominator for all renameable declarations (labels, store variables, characters).
- **`RenPyLabelDeclaration` & `RenPyStoreDeclaration`:** Concrete named element implementations that represent target symbols (e.g. `label start:`, `define e = Character(...)`, `default score = 0`).
- **`RenPyLabelReferenceMixin` & `RenPyStoreReferenceMixin`:** Reference mixins attached to calling AST nodes (such as `jump`, `call`, and dialogue speaker identifiers). They implement `PsiPolyVariantReference` to resolve targets dynamically across the file or project.
- **`RenPyLabelIndex` & `RenPyStoreIndex`:** High-speed `FileBasedIndex` instances that extract symbol names during IDE background indexing. The reference mixins query these indices to quickly locate target candidate files across thousands of scripts without loading or parsing entire ASTs into memory.

---

### 2. Execution, SDK & Project Creation Architecture

The class diagram below depicts the project creation wizard, SDK detection services, and execution runtime models:

```mermaid
classDiagram
    class DirectoryProjectGenerator~T~ {
        <<IntelliJ Platform>>
        +generateProject(project, baseDir, settings, module)
    }

    class ModuleBuilder {
        <<IntelliJ Platform>>
        +setupRootModel(modifiableRootModel)
    }

    class RenPyProjectGenerator {
        +getName() String
        +generateProject(project, baseDir, settings, module)
    }

    class RenPyModuleBuilder {
        +setupRootModel(modifiableRootModel)
    }

    class RenPyProjectSettings {
        +gameTitle: String
        +author: String
        +template: RenPyProjectTemplate
        +sdkPath: String
    }

    class RenPySdkUtil {
        <<object>>
        +detectSdkPath() String?
        +findExecutable(sdkPath: String) File?
        +isValidSdk(sdkPath: String) Boolean
    }

    class RenPyRunConfiguration {
        +sdkPath: String
        +gameDirectory: String
        +command: String
        +getState(executor, environment) RunProfileState
    }

    class RenPyRunProfileState {
        +execute(executor, runner) ExecutionResult
    }

    class RenPyLintConsoleFilter {
        +applyFilter(line, entireLength) Result
    }

    DirectoryProjectGenerator <|-- RenPyProjectGenerator
    ModuleBuilder <|-- RenPyModuleBuilder
    RenPyProjectGenerator ..> RenPyProjectSettings
    RenPyProjectGenerator ..> RenPySdkUtil
    RenPyRunConfiguration ..> RenPyRunProfileState
    RenPyRunProfileState ..> RenPyLintConsoleFilter
```

#### Diagram Explanation
- **`RenPyProjectGenerator` & `RenPyModuleBuilder`:** Dual-platform project wizard integrations. `RenPyProjectGenerator` implements IntelliJ's `DirectoryProjectGenerator` (used by PyCharm and WebStorm), while `RenPyModuleBuilder` provides the `ModuleBuilder` workflow in IntelliJ IDEA.
- **`RenPyProjectSettings`:** A data model capturing wizard inputs: game title, author name, selected project template (*Standard Visual Novel* vs. *Minimal Game*), and target SDK location.
- **`RenPySdkUtil`:** A utility singleton responsible for auto-detecting installed Ren'Py SDKs across standard operating system paths (Windows `Program Files`, macOS `/Applications`, Linux `/opt`), discovering executables (`renpy.exe`, `renpy.sh`, `renpy.py`), and validating directory integrity.
- **`RenPyRunConfiguration` & `RenPyRunProfileState`:** Implements IntelliJ's execution lifecycle. It constructs process arguments (`<sdkPath>/renpy.exe <gameDir> run` / `lint`) and sets up console logging streams.
- **`RenPyLintConsoleFilter`:** An interactive console output filter attached to execution profiles. It parses Ren'Py linter and runtime error lines (e.g. `game/script.rpy:42 ...`), converting them into instant, clickable editor hyperlinks.

---

## 🔄 Sequence Diagrams

### 1. Code Completion & Reference Resolution Flow

This sequence diagram depicts how a developer writing a `jump` statement or dialogue speaker receives instant, project-wide autocompletion and navigates to the definition:

```mermaid
sequenceDiagram
    autonumber
    actor Dev as Developer
    participant Editor as IDE Editor
    participant CC as RenPyLabelCompletionContributor
    participant Scope as CachedValuesManager / labelsIn
    participant Index as RenPyLabelIndex (FileBasedIndex)
    participant Mixin as RenPyLabelReferenceMixin

    Dev->>Editor: Types 'jump target_'
    Editor->>CC: fillCompletionVariants(parameters, result)
    CC->>Index: getAllKeys(project)
    Index-->>CC: Returns indexed label names across all files
    CC->>Scope: labelsIn(currentFile)
    Scope-->>CC: Returns local & scoped .sub_labels
    CC-->>Editor: Displays sorted completion popup items
    Dev->>Editor: Selects 'chapter_1' & presses Ctrl+Click
    Editor->>Mixin: multiResolve(incompleteCode = false)
    Mixin->>Scope: labelsIn(currentFile)
    alt Found in current file
        Scope-->>Mixin: Target RenPyLabelDeclaration
    else Cross-file declaration
        Mixin->>Index: getContainingFiles('chapter_1', projectScope)
        Index-->>Mixin: [script.rpy, chapter1.rpy]
        Mixin->>Scope: labelsIn(otherFile)
        Scope-->>Mixin: Target RenPyLabelDeclaration
    end
    Mixin-->>Editor: Navigate cursor to definition
```

#### Sequence Explanation
1. **Completion Trigger (Steps 1–2):** As the developer types a `jump` or `call` destination, the editor invokes `RenPyLabelCompletionContributor.fillCompletionVariants()`.
2. **Project Index Query (Steps 3–4):** The completion contributor queries `RenPyLabelIndex.getAllKeys(project)` to retrieve global labels defined across all project files.
3. **Local Scope Calculation (Steps 5–6):** The contributor queries `labelsIn(currentFile)` to calculate context-aware local labels (`.sub_label`) scoped under the active global label.
4. **Popup Display (Step 7):** Filtered, sorted completion variants are rendered in the editor with visual label icons.
5. **Reference Navigation Trigger (Steps 8–9):** When the developer clicks or presses `Ctrl+B` / `Ctrl+Click` on a label, the IDE invokes `RenPyLabelReferenceMixin.multiResolve()`.
6. **Local Scope Resolution (Step 10):** The reference mixin first checks `labelsIn(currentFile)` for matching local or file-level definitions.
7. **Cross-File Resolution (Steps 11–14):** If the declaration is not in the current file, the mixin queries `RenPyLabelIndex` for containing files and retrieves the target `RenPyLabelDeclaration` from the matching file's cached PSI.
8. **Cursor Positioning (Step 15):** The IDE opens the target file and moves the editor caret directly to the target label declaration.

---

### 2. Multi-Host Python Injection Flow

This sequence diagram illustrates how embedded Python statements (`$`, `python:`, condition expressions) are transparently injected with native Python language support:

```mermaid
sequenceDiagram
    autonumber
    participant Parser as RenPyParser
    participant AST as RenPy AST (RenPyPythonStatement)
    participant Injector as RenPyPythonInjector
    participant Registrar as MultiHostRegistrar
    participant PyParser as Python Language Plugin

    Parser->>AST: Builds RenPyPythonStatement ('python:\n    x = 10\n    y = 20')
    AST->>Injector: getLanguagesToInject(registrar, context)
    Injector->>Injector: pythonBlockRanges(text)
    Note over Injector: Calculates common body indentation (4 spaces)<br/>and strips leading block spaces per physical line
    Injector->>Registrar: startInjecting(PythonLanguage, "py")
    loop For each physical line in block
        Injector->>Registrar: addPlace(prefix=null, suffix=null, host, textRange)
    end
    Injector->>Registrar: doneInjecting()
    Registrar->>PyParser: Parses injected ranges as Python file
    PyParser-->>AST: Highlights variables, resolves imports & provides Python completions
```

#### Sequence Explanation
1. **Host AST Construction (Step 1):** The Ren'Py parser recognizes an inline Python line (`$ var = 1`) or multi-line block (`python:`) and constructs a `RenPyPythonStatement` host PSI element.
2. **Injection Discovery (Step 2):** IntelliJ's language injection subsystem calls `RenPyPythonInjector.getLanguagesToInject()`.
3. **Indentation Normalization (Step 3):** `RenPyPythonInjector` inspects the physical lines, calculates the baseline indentation (e.g. 4 leading spaces under `python:`), and computes accurate text ranges for the code body while skipping block indent whitespace.
4. **Registration (Steps 4–6):** Slices of Python code from each physical line are passed to `MultiHostRegistrar.addPlace()`, assembling a continuous virtual Python document.
5. **Python PSI Generation (Steps 7–8):** The native Python plugin parses the virtual document, providing rich syntax highlighting, code completion, variable inspections, and import resolution directly inside the `.rpy` editor buffer.

---

### 3. Story Flow Graph Extraction & Visualization Flow

The sequence diagram below illustrates how the plugin traverses project scripts to extract and render narrative branching diagrams:

```mermaid
sequenceDiagram
    autonumber
    actor Dev as Developer
    participant Action as RenPyStoryFlowAction
    participant Builder as RenPyStoryFlowBuilder
    participant PSI as PsiManager / RenPyFile
    participant Dialog as RenPyStoryFlowDialog

    Dev->>Action: Clicks 'Visualize Story Flow...'
    Action->>Builder: buildFromProject(project)
    Builder->>PSI: Scans all RenPyFiles in project
    loop For each RenPyFile
        Builder->>Builder: Collects RenPyLabelStatement -> FlowNode(LABEL)
        Builder->>Builder: Collects RenPyJumpStatement -> FlowEdge(JUMP)
        Builder->>Builder: Collects RenPyCallStatement -> FlowEdge(CALL)
        Builder->>Builder: Collects RenPyMenuStatement & choices -> FlowEdge(CHOICE)
    end
    Builder-->>Action: Returns StoryFlowGraph(nodes, edges)
    Action->>Dialog: Creates and displays RenPyStoryFlowDialog
    Dialog->>Dialog: graph.toMermaid() / toDot() / toOutline()
    Dialog-->>Dev: Displays interactive diagram & offers file export
```

#### Sequence Explanation
1. **User Invocation (Step 1):** The developer clicks the **Visualize Story Flow...** action in the Tools menu or editor context menu.
2. **Project Traversal (Steps 2–3):** `RenPyStoryFlowBuilder` queries `PsiManager` for all `.rpy` and `.rpym` files within the project scope.
3. **PSI AST Analysis (Steps 4–8):** For each script file, the builder scans:
   - `RenPyLabelStatement` nodes to create `FlowNode` objects (with labels, line coordinates, and file paths).
   - `RenPyJumpStatement` nodes to create `FlowEdge` objects representing unconditional transitions.
   - `RenPyCallStatement` nodes to create subroutine call edges.
   - `RenPyMenuStatement` nodes and choice items to create branching choice edges.
4. **Graph Construction (Step 9):** A cohesive `StoryFlowGraph` containing all nodes, edges, and unreachable orphan labels is returned.
5. **UI Rendering & Export (Steps 10–12):** `RenPyStoryFlowDialog` formats the graph into Mermaid flowchart syntax (`toMermaid()`), Graphviz DOT format (`toDot()`), or hierarchical text outlines (`toOutline()`), displaying the diagram and enabling one-click file exports.

---

## 🛠️ Detailed Architectural Mechanisms

### 1. Significant Indentation Handling
Ren'Py relies on indentation for code blocks. Rather than forcing complex lookahead states into JFlex, the lexer pipeline is decoupled:
- `RenPyFlexLexer`: Operates purely on regexes to classify keywords, strings, numbers, and identifiers.
- `RenPyLogicalLineScanner`: Distinguishes physical vs. logical lines by tracking bracket depth (`(`, `[`, `{`), triple quotes, and line continuation backslashes (`\`).
- `RenPyIndentationProcessor`: Maintains an indentation column stack. When indentation increases, it generates `INDENT`. When indentation decreases, it pops matching levels and emits corresponding `DEDENT` tokens.
- `RenPyTokenMerger`: Emits a single coherent token stream for Grammar-Kit without modifying user source code offsets.

### 2. Scoped Label Resolution
In Ren'Py, labels starting with a period (`.`) are local to the preceding global label (e.g. `label .choice_1:` inside `label intro:` has the qualified name `intro.choice_1`).
- `labelsIn(file)` maintains a context-aware tree traversal that tracks the current global label scope.
- Jumps to `.choice_1` inside `intro` automatically qualify to `intro.choice_1`.
- Safe Rename refactoring updates both local references (`jump .choice_1`) and qualified external references (`jump intro.choice_1`) synchronously.

### 3. High-Performance Indexing & Cache Invalidation
- File-based indices (`RenPyLabelIndex`, `RenPyStoreIndex`, `RenPyScreenIndex`, `RenPyTransformIndex`) index declarations on background threads.
- AST queries are wrapped with IntelliJ's `CachedValuesManager` tied to `PsiModificationTracker.MODIFICATION_COUNT`, guaranteeing sub-millisecond query responses in open editor buffers while updating instantly upon typing.

---

## 🚀 Building and Testing

Run all unit and integration fixture tests (250+ tests covering parser, indexes, reference navigation, flow diagrams, inspections, and wizard generation):

```bash
./gradlew test
```

Build the plugin distribution package:

```bash
./gradlew buildPlugin
```

Verify plugin structure and IntelliJ API compatibility:

```bash
./gradlew verifyPluginStructure check
```

Launch an interactive sandbox IDE instance with the plugin pre-installed:

```bash
./gradlew runIde
```

---

## 🗺️ Roadmap & Documentation

For detailed guides, milestone planning, and publishing workflows, see the [Documentation](docs/):
- [Publishing, Local Development & Testing Guide](docs/publishing-and-local-development-guide.md)
- [Implementatieplan (Complete Sprint Roadmap)](docs/implementatieplan-volledige-renpy-plugin.md)
- [Versiematrix & Testproject](docs/versiematrix.md)
- [Scanner & Lexer Architectuur](docs/scanner-vergelijking.md)
- [Parser & Python-injectie Ontwerp](docs/jflex-grammar-kit-proef.md)

---

## 📄 License

This project is licensed under the **Apache License, Version 2.0**.

Copyright © 2024–2026 **MayaSoft** and **Jacob Hoeflaken**.

See the full [LICENSE](LICENSE) file for terms and conditions.

[jb:platform]: https://platform.jetbrains.com/
