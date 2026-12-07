# Lab 1 — Configure Agent Mode, Copilot Harness, Fusion Model & `copilot-instructions.md`

- **Allocated Time:** **25 minutes** *(20 minutes hands-on + 5 minutes instructor recap)*
- **Learning Goal:** Configure GitHub Copilot Chat for autonomous coding using the **Copilot harness**, **Agent mode**, and **Copilot Fusion** model routing, then create a repository-wide `.github/copilot-instructions.md` file that governs architecture, zero dependencies, mandatory unit testing, and custom calculator controls.
- **Starting Checkpoint:** Repository cloned locally (`C:\repos\ghwkshoprcmp` or your local path), JDK 21+ and VS Code installed, `\sampleapp` available for reference, and no `\app` folder created yet.
- **Six-Field Task Brief:**
  - **Outcome:** Active Copilot Chat session configured (`Copilot` harness + `Agent` + `Copilot Fusion`) and a verified `.github/copilot-instructions.md` file discovered automatically by Copilot.
  - **Allowed Files:** `.github/copilot-instructions.md` *(do not edit `\sampleapp`)*
  - **Acceptance Criteria:** **Chat: Open Customizations → Instructions** shows `.github/copilot-instructions.md`, and a test prompt in a brand-new chat automatically attaches `.github/copilot-instructions.md` in **References**.
  - **Preserved Behavior:** Existing `\sampleapp` code, `.github/agents`, and `.github/skills` remain untouched.
  - **Out of Scope:** Writing Java application code in `\app` *(that happens in Lab 2)*.
  - **Validation:** Run `\sampleapp\test.ps1` (`./sampleapp/test.sh` on macOS/Linux) to confirm JDK 21 works, verify customization discovery in VS Code, and confirm zero unintended file edits.

---

## Prerequisites — Ensure Java (JDK 21+) Is Installed

Before starting the labs, confirm you have a **Java Development Kit (JDK 21 or newer)** installed—including **both** the runtime (`java`) and compiler (`javac`), not just a JRE:

1. Check your installed Java version in a terminal:
   ```powershell
   java -version
   javac -version
   ```
   Confirm both commands succeed and report version **`21`** (or higher).
2. **If `java` or `javac` is missing (or older than 21), install OpenJDK 21:**
   - **Windows (winget):**
     ```powershell
     winget install --id Microsoft.OpenJDK.21 -e
     ```
   - **macOS (Homebrew):**
     ```bash
     brew install --cask microsoft-openjdk@21
     ```
   - **Linux (Ubuntu / Debian):**
     ```bash
     sudo apt-get update && sudo apt-get install -y openjdk-21-jdk
     ```
3. Close and reopen your VS Code terminal (or restart VS Code) so your updated `PATH` and `JAVA_HOME` take effect.

---

## Step 1 — Preflight & Workspace Trust (3 minutes)

1. Open this repository root folder in **Visual Studio Code** (`File → Open Folder...`).
2. If VS Code asks **"Do you trust the authors of the files in this folder?"**, click **Yes, I trust the authors**.
   > **Why this matters:** Restricted Mode disables GitHub Copilot tool execution, terminal runs, and workspace customization loading.
3. Open an integrated terminal (`Ctrl+\`` on Windows/Linux, ``⌃` `` on macOS) and verify your Java 21 toolchain works against the finished reference app:

   **Windows (PowerShell):**
   ```powershell
   .\sampleapp\test.ps1
   ```

   **macOS / Linux (Bash):**
   ```bash
   ./sampleapp/test.sh
   ```

   **Expected Result:** `Summary: 10 passed, 0 failed, 10 total`.

---

## Step 2 — Set the Copilot Harness, Agent Mode & Permissions (6 minutes)

Beginners often start typing into Chat without checking *which mode*, *which harness*, or *which model* is active. Configure these four controls in order:

1. **Open GitHub Copilot Chat:**
   - Press `Ctrl+Alt+I` (Windows/Linux) or `⌃⌘I` (macOS), or open the **Agents** window, then click **`+` (New Chat)** (`Ctrl+N` / `⌘N`).
2. **Select the `Copilot` Harness (`Session Target`):**
   - *Before sending your first message*, locate the **Session Target** selector at the top/bottom of the new chat session and select **`Copilot`**.
   - Confirm the chat header or input watermark displays **`Copilot`**.
   > **What is a Harness?** The harness is the runtime engine that connects the AI model to your files, terminal, browser, and instructions. Always choose **`Copilot`** (powered by the GitHub Copilot SDK) rather than **`Local`** *(Deprecated — scheduled for removal by Feb 2027)* or provider-specific harnesses (`Claude` / `Codex`), so your `.github/copilot-instructions.md` and built-in browser tools behave consistently.
3. **Set Chat Mode (Built-in Agent Picker) to `Agent`:**
   - Open the built-in agent dropdown in the chat input box. Notice the options:
     - **`Ask`**: Read-only Q&A. Great for exploring code without changing any files.
     - **`Plan`** *(or `/plan`)*: Researches your codebase and drafts a step-by-step plan before coding.
     - **`Agent`**: Autonomous coding loop—plans, creates/edits multiple files, runs terminal build/test commands, reads compiler errors, and iterates until the task passes.
   - Select **`Agent`**.
4. **Set Permissions to `Manual permissions`:**
   - Open the **Permissions** picker in the chat input bar and choose **`Manual permissions`** (recommended default for beginners).
   > **Beginner Safety Tip:** Under **Manual permissions**, Copilot asks your approval before running terminal commands (**Allow Once** / **In this Session**), *but it writes workspace file edits directly to disk so it can compile and test them*. Always review file diffs in Chat using **Keep** / **Undo**, or hover an earlier prompt and click **Restore Checkpoint** to roll back unwanted changes!

---

## Step 3 — Pick `Copilot Fusion` in the Model Picker (4 minutes)

1. Click the **Model Picker** dropdown in the Chat input toolbar.
2. Select **`Copilot Fusion`** (often labeled **`Copilot Fusion`** or **`Fusion`**):
   - Choose **`Standard`** (available on all Copilot plans: Free, Student, Pro, Pro+, Max, Business, Enterprise) or **`High`** (available on Pro+, Max, Business, and Enterprise for multi-model critique/cascade).
   > **What is Copilot Fusion?** Instead of locking you to a single static LLM, **Copilot Fusion** (GA) is an intelligent multi-model router and orchestrator. Depending on prompt complexity, it dynamically runs a fast **Single** model, escalates via **Cascade**, or cross-checks drafts with multi-model **Critique**.
   >
   > **Account / Org Policy Fallback:** Ensure VS Code setting `chat.copilot.dynamicAutoTiers.enabled` is enabled (default). If your organization's admin policy restricts the underlying Fusion model pool so **Copilot Fusion** is hidden, select **`Auto`** (with *Optimize for: Balance* or *Intelligence*) or the highest-capability coding model enabled by your org.
3. **Quick Sanity Check (`Ask` vs `Agent`):**
   - Temporarily switch to **`Ask`**, send:
     ```text
     In 3 bullet points, summarize how /sampleapp structures its Java engine, HTTP server, and unit tests. Do not modify any files.
     ```
   - Hover over the effort/model badge beneath Copilot's reply to see which underlying model **Fusion** routed your question to, then switch the picker back to **`Agent`**.

---

## Step 4 — Create `.github/copilot-instructions.md` to Govern All Work (7 minutes)

Instead of repeating rules in every single prompt, `.github/copilot-instructions.md` gives GitHub Copilot persistent repository rules on every chat turn.

1. In VS Code Explorer, create the file **`.github\copilot-instructions.md`** (`<repo-root>/.github/copilot-instructions.md` — plain Markdown, **no YAML frontmatter needed**).
   *(Note: Do **not** toggle legacy settings like `github.copilot.chat.codeGeneration.useInstructionFiles`; those belong to the deprecated Local harness. The `Copilot` harness loads `.github/copilot-instructions.md` automatically as soon as you save it!)*
2. Populate `.github/copilot-instructions.md` with clear, concrete engineering rules covering all five workshop pillars:
   - **Target folder**: Create and modify learner application code strictly under `\app` off the repository root (`<repo-root>/app`). Never modify `\sampleapp` unless explicitly asked to compare.
   - **Zero external dependencies**: Build the Java application using **only** standard JDK 21 packages (`java.*`, `javax.*`, `com.sun.net.httpserver.*`). Never add Maven/Gradle external dependencies, third-party `.jar` downloads, or external Java test frameworks.
   - **Mandatory unit tests**: Always create unit tests alongside any new or modified calculator logic, and **always run the unit test suite** (`.\app\test.ps1` on Windows or `./app/test.sh` on macOS/Linux) to verify work before finishing. Never delete, skip, or weaken assertions just to make tests pass.
   - **AI-generated code tagging**: Require all AI-generated code (Java classes/tests, HTML/CSS/JS web files, and build/test scripts) to be explicitly tagged as **`AI Generated`** in code comments (`// AI Generated`, `/* AI Generated */`, `<!-- AI Generated -->`, or `# AI Generated`).
   - **Encourage additional controls & UI testability**: Design an authentic 1970s/1980s/1990s solar scientific calculator aesthetic and proactively include additional interactive hardware controls (such as an ambient light / thumb-cover solar panel dimmer, `DRG` degree/radian/gradian toggle, `2nd` shift functions, memory keys `MC`/`MR`/`M+`/`M-`/`MS`/`ANS`, era theme switcher, piezo key-beep toggle, or history paper tape). Attach deterministic `data-testid` attributes to every button, display line, and solar control so Browser Control and Playwright UI tests can target them reliably.

   **Starter Template You Can Paste & Customize (`.github/copilot-instructions.md`):**
   ```markdown
   # Repository Custom Instructions — Vintage Solar Scientific Calculator

   ## Workspace & Folder Boundaries
   - Build all new application code, scripts, and tests inside the `app/` folder at the repository root (`\app` on Windows).
   - Treat `sampleapp/` as a read-only reference implementation; never overwrite or delete files in `sampleapp/`.

   ## Zero-Dependency Java Architecture
   - Target Java 21+ using ONLY built-in JDK standard library packages (`java.lang`, `java.math`, `java.util`, `java.io`, `java.nio`, `java.net.http`, `com.sun.net.httpserver`, `java.awt`, `javax.swing`).
   - Do NOT introduce Maven, Gradle, npm runtime packages inside the Java app, or external `.jar` libraries (no external JUnit, Gson, Jackson, or Spring jars).
   - Separate pure math/state logic (`CalculatorEngine`) from presentation (`CalculatorServer` embedded HTTP server on `127.0.0.1` + optional Swing desktop UI) so both unit tests and browser/Playwright UI tests can verify the exact same engine.
   - Normalize floating-point display output with `BigDecimal` (12 significant digits) so `0.1 + 0.2` renders as `0.3` and trig poles like `tan(90)` in `DEG` report `MATH ERR`.

   ## Mandatory Unit Testing Policy
   - Always create or update pure-Java unit tests in `app/test/` whenever adding or changing calculator features.
   - Always compile and run the unit test script (`.\app\test.ps1` on Windows; `./app/test.sh` on macOS/Linux) before completing a task, and report exact pass/fail counts.
   - Ensure the custom Java `TestRunner` exits with code `0` when all tests pass and `1` when any assertion fails.
   - Never delete, skip, or weaken test assertions to force a green run.

   ## AI-Generated Code Tagging
   - All AI-generated source files, tests, web assets, and scripts MUST be explicitly tagged as **`AI Generated`** in code comments (for example: `// AI Generated` at the top of Java/JS files and new AI-authored classes/methods, `/* AI Generated */` in CSS, `<!-- AI Generated -->` in HTML, and `# AI Generated` in PowerShell/Bash scripts).
   - Preserve `AI Generated` comment tags when refactoring or extending AI-authored code so reviewers can easily audit provenance.

   ## Retro UX, Additional Controls & UI Testability
   - Style the calculator after iconic 1970s, 1980s, and 1990s pocket scientific calculators with a recessed segmented/ghosted LCD display and a multi-cell copper photovoltaic solar panel.
   - Include rich, interactive additional controls beyond basic digits:
     - Interactive solar panel lux slider & thumb-cover simulation (fading LCD contrast in low light and entering brownout below 10% lux)
     - `2nd` (`SHIFT`) secondary function layer (`asin`, `acos`, `atan`, `e^x`, `10^x`, `cbrt`, `n!`)
     - `DRG` (`DEG` / `RAD` / `GRAD`) angle mode selector and `SCI` (`F↔E`) notation toggle
     - Memory register keys (`MC`, `MR`, `M+`, `M-`, `MS`, `ANS`)
     - Creative hardware extras such as a `70s / 80s / 90s` Era Switcher, optional Web Audio piezo key-beep toggle, and a collapsible calculation history tape
   - Every interactive button, slider, indicator, and LCD readout in the Web UI MUST expose a stable `data-testid` attribute (for example `data-testid="lcd-display"`, `data-testid="lcd-expression"`, `data-testid="solar-slider"`, `data-testid="key-sin"`, `data-testid="key-equals"`).
   ```

3. Save `.github\copilot-instructions.md` (`Ctrl+S` / `⌘S`).

---

## Step 5 — Verify Instruction Discovery & Pass Checkpoint (Included in Step 4 time)

1. Press `Ctrl+Shift+P` (`⇧⌘P` on macOS) and run **`Chat: Open Customizations`**.
2. Click the **`Instructions`** tab and verify `.github/copilot-instructions.md` is listed with zero errors.
3. Click **`+` (New Chat)** in the Chat view (confirm **`Copilot`** harness + **`Agent`** + **`Copilot Fusion`**) and send this verification prompt:
   ```text
   Without creating any files yet, tell me which folder our application must be built in, our dependency policy, our unit testing policy, and how AI-generated code must be tagged in comments.
   ```
4. Expand the **`References`** dropdown at the top of Copilot's reply:
   - **Pass Checkpoint:** `.github/copilot-instructions.md` appears in **References**, and Copilot accurately cites `\app`, zero external dependencies, mandatory unit test creation/execution, **`AI Generated`** code comment tagging, and additional retro controls!

---

## Troubleshooting

| Symptom | Likely Cause & Fix |
| :--- | :--- |
| `.github/copilot-instructions.md` is missing from **References** | Check exact spelling and folder location (`.github\copilot-instructions.md` at repo root, not inside `workshop\`), ensure Workspace Trust is enabled, and start a **New Chat (`+`)** with Session Target = **`Copilot`**. |
| **`Copilot Fusion`** does not appear in the Model Picker | Verify Session Target is **`Copilot`** (not `Local`), check VS Code setting `chat.copilot.dynamicAutoTiers.enabled: true`, or select **`Auto`** if your organization admin restricts Fusion pool models. |
| `javac` not found when running `.\sampleapp\test.ps1` | Install OpenJDK 21+ (e.g., Eclipse Temurin or Microsoft Build of OpenJDK 21) or set `$env:JAVA_HOME` to your JDK installation folder. |

## Stretch Goal (If You Finish Early)
Add a rule to `.github/copilot-instructions.md` specifying keyboard shortcut mappings (`0-9`, `+`, `-`, `*`, `/`, `Enter` for `=`, `Escape` for `AC`, `Backspace` for `DEL`) so Lab 2 automatically includes full keyboard accessibility!

---

## 5-Minute Lab 1 Recap (Questions & Answer Landing Points)

1. **Q: Why must we choose the `Copilot` harness *before* sending the first message in a chat session?**
   - *Answer Landing Point:* The harness (`Session Target = Copilot`) controls how instructions, tools, permissions, and session persistence work—changing the model or switching `Ask`/`Agent` later never changes an active session's harness, and the legacy `Local` harness is deprecated.
2. **Q: How does `Copilot Fusion` differ from picking a single static model?**
   - *Answer Landing Point:* `Copilot Fusion` dynamically routes each prompt using **Single**, **Cascade**, or multi-model **Critique** patterns, balancing speed on simple edits with deep reasoning on complex multi-file architecture.
3. **Q: Are rules in `.github/copilot-instructions.md` hard security barriers or model guidance?**
   - *Answer Landing Point:* They are **persistent guidance** injected into every turn—not hard OS sandboxes. We pair them with `Manual permissions`, diff reviews (**Keep**/**Undo**), and executable unit tests (`test.ps1`) for real verification.
