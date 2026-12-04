# Ren'Py Plugin: Local Development, Testing & Marketplace Publishing Guide

This guide provides step-by-step instructions on:
1. **Current Status & What is Left:** Review of feature completeness and final preparation steps for publication.
2. **Local Development & Fast Testing:** How to run, test, and update the plugin in PyCharm during development.
3. **Local Installation:** How to build the `.zip` archive and install it directly into your daily PyCharm IDE.
4. **Publishing to JetBrains Marketplace:** Manual and automated deployment workflows.

---

## 1. 📊 Current Status: What is Done vs. What is Left

### ✅ What is Complete (Version 1.0.0 Feature Set)
The plugin has achieved full feature parity and exceeds the capabilities of standard Ren'Py editor extensions:
- **Two-Phase Hybrid Lexer & Parser:** Full indentation-aware parsing (`INDENT`/`DEDENT`), physical line reader, and token merger.
- **Language Intelligence & DSL Coverage:** Support for all control flow (`label`, `.local_label`, `jump`, `call`, `menu`, `return`), data (`define`, `default`, `$`, `python:`), display/audio (`scene`, `show`, `hide`, `with`, `image`, `play`, `stop`, `queue`, `voice`), UI/ATL (`screen`, `transform`), and translations (`translate`, `old`/`new`, `strings`, `style`).
- **Multi-Host Python Language Injection:** Native Python code completion, syntax highlighting, and inspections inside expressions, `$`, and `python:` blocks.
- **Project-Wide Indexes & Autocompletion:** Fast indices for labels (`RenPyLabelIndex`), store variables and characters (`RenPyStoreIndex`), screens (`RenPyScreenIndex`), transforms (`RenPyTransformIndex`), and assets (`RenPyAssetUtil`).
- **New Project Wizard & Color Theming:** Wizard supporting Standard VN and Minimal templates, 15+ color scheme presets, Dark/Light backgrounds, accent color pickers, and dynamic pixel-tinting for all GUI buttons and assets.
- **SDK Execution & Diagnostics:** Automatic SDK detection, persistent settings, Run & Lint configurations, clickable console hyperlinks (`RenPyLintConsoleFilter`), live in-editor compiler error & traceback annotator (`errors.txt`, `traceback.txt`), and `.edit.py` launcher bridge.
- **Visual Tools & QoL:** Interactive Story Flow visual diagram (`RenPyStoryFlowDialog`), hover Quick Documentation with rendered Base64 image previews, color swatches and color picker in the editor gutter, and Structure View.
- **Validation:** 287 unit and integration tests passing with 100% success; zero DevKit or Kotlin analysis warnings.

### 📋 What is Left for Marketplace Release (Checklist)
1. **Version Finalization:** Change `version=1.0.0-SNAPSHOT` to `version=1.0.0` in `gradle.properties` when preparing the first public release.
2. **Marketplace Account & Vendor Profile:** Create or log into your JetBrains account at [plugins.jetbrains.com](https://plugins.jetbrains.com) and register your vendor name (e.g., *MayaSoft*).
3. **Generate Marketplace Permanent Token:** Create an upload token in your JetBrains Marketplace profile for automated publishing.
4. **Marketplace Listing Metadata:** Ensure `plugin.xml` contains accurate description text, change notes, tags (`Languages`, `Frameworks`, `Python`), and screenshots/icons for the marketplace page.

---

## 2. 💻 Local Development & Iterative Testing

There are two primary methods for developing and testing the plugin on your local machine:

### Method A: Hot-Reload Sandbox IDE (`runIde`) — Recommended for Active Development
The fastest way to test new features or bug fixes without modifying your primary PyCharm installation is to launch the Gradle sandbox instance:

```powershell
.\gradlew.bat runIde
```

**Why use `runIde`?**
- **Zero Installation Overhead:** Gradle automatically launches an isolated PyCharm instance with the latest compiled plugin code pre-installed.
- **Isolated Sandbox:** Projects, settings, and logs created inside the sandbox are stored in `build/idea-sandbox` and never pollute your main IDE configuration.
- **Full Debugger Support:** You can place breakpoints in Kotlin code and run the `runIde` Gradle task with the IntelliJ debugger attached (`Debug 'runIde'`).

---

## 3. 📦 Building and Installing Locally into your PyCharm IDE

If you want to use the plugin in your daily PyCharm installation for real projects and update it as you build new features:

### Step 1: Build the Plugin Distribution ZIP Archive
Run the `buildPlugin` Gradle task:

```powershell
.\gradlew.bat buildPlugin
```

The compiled and packaged plugin archive is generated at:
```
build/distributions/renpy-intellij-plugin-1.0.0-SNAPSHOT.zip
```
*(or `build/distributions/renpy-intellij-plugin-1.0.0.zip` if version is updated)*

### Step 2: Install from Disk in PyCharm
1. Open your regular **PyCharm** IDE.
2. Go to **Settings** (`Ctrl+Alt+S` on Windows/Linux, `Cmd+,` on macOS) -> **Plugins**.
3. Click the **Gear icon (⚙)** in the top-right corner of the Plugins window.
4. Select **Install Plugin from Disk...**.
5. Navigate to your project folder and select:
   `C:\Users\jhoef\IdeaProjects\plugins\renpy-intellij-plugin\build\distributions\renpy-intellij-plugin-*.zip`
6. Click **OK** and restart PyCharm when prompted.

### Step 3: Updating after Developing a New Feature
Whenever you add a new feature or fix an issue:
1. Re-build the archive: `.\gradlew.bat buildPlugin`.
2. In PyCharm: **Settings** -> **Plugins** -> **Gear icon (⚙)** -> **Install Plugin from Disk...** -> re-select the generated `.zip`.
3. Restart PyCharm to apply the update.

---

## 4. 🚀 Publishing to JetBrains Marketplace

### Option A: Manual Upload (First-time release or Web UI)
1. Build the release archive:
   ```powershell
   .\gradlew.bat buildPlugin
   ```
2. Navigate to [JetBrains Marketplace](https://plugins.jetbrains.com).
3. Log in with your JetBrains account.
4. Click your avatar in the top-right -> **Upload Plugin**.
5. Upload the `.zip` file located in `build/distributions/`.
6. Fill in the initial details:
   - **Plugin Name:** `Ren'Py Language Support & Authoring Toolkit`
   - **License:** Apache 2.0
   - **Tags:** `Languages`, `Frameworks`, `Python`, `Games`, `Visual Novel`
7. Submit for review. JetBrains typically reviews and approves new plugin submissions within 1–2 business days.

---

### Option B: Automated Publishing via Gradle (`publishPlugin`)
Once your plugin is registered on the Marketplace, you can deploy updates with a single command.

#### 1. Generate a Marketplace API Token
1. Go to [plugins.jetbrains.com/profile/tokens](https://plugins.jetbrains.com/profile/tokens).
2. Click **Generate Token**.
3. Name the token (e.g. `RenPy Plugin CI Token`) and select your vendor / plugin scope.
4. Copy the generated token.

#### 2. Set the Environment Variable
In PowerShell:
```powershell
$env:JETBRAINS_MARKETPLACE_TOKEN = "your-marketplace-token-here"
```

#### 3. Publish via Gradle
Run:
```powershell
.\gradlew.bat publishPlugin -PintellijPlatform.publishing.token=$env:JETBRAINS_MARKETPLACE_TOKEN
```

---

### Option C: Automated CI/CD with GitHub Actions

You can automate building, testing, verifying, and publishing on every Git tag release using GitHub Actions.

Create `.github/workflows/release.yml`:

```yaml
name: Release & Publish Plugin

on:
  push:
    tags:
      - 'v*'

jobs:
  publish:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout Repository
        uses: actions/checkout@v4

      - name: Set up Java
        uses: actions/setup-java@v4
        with:
          distribution: 'zulu'
          java-version: '21'

      - name: Validate Gradle Wrapper
        uses: gradle/actions/wrapper-validation@v3

      - name: Run Tests & Verification
        run: ./gradlew check verifyPluginStructure

      - name: Publish to JetBrains Marketplace
        env:
          PUBLISH_TOKEN: ${{ secrets.JETBRAINS_MARKETPLACE_TOKEN }}
        run: ./gradlew publishPlugin -PintellijPlatform.publishing.token=$PUBLISH_TOKEN
```

---

## 5. 🛠️ Useful Gradle Commands Reference

| Command | Purpose |
|---|---|
| `.\gradlew.bat test` | Runs all 287 automated unit, parser, and IDE fixture tests |
| `.\gradlew.bat check` | Executes all quality checks, tests, and structural verifications |
| `.\gradlew.bat verifyPluginStructure` | Validates plugin descriptor, class references, and extension points |
| `.\gradlew.bat runIde` | Starts an isolated sandbox PyCharm instance with the plugin preloaded |
| `.\gradlew.bat buildPlugin` | Assembles the distributable `.zip` archive in `build/distributions/` |
| `.\gradlew.bat publishPlugin` | Deploys the built plugin to JetBrains Marketplace |
