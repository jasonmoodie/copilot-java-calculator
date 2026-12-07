# Lab 2 — Build the Vintage 70s/80s/90s Solar Scientific Calculator in `\app`

- **Allocated Time:** **45 minutes** *(40 minutes hands-on + 5 minutes instructor recap)*
- **Learning Goal:** Use **GitHub Copilot Agent mode** (with the **Copilot harness**, **Copilot Fusion**, and your `.github/copilot-instructions.md` guardrails) to scaffold, compile, refine, and verify a complete zero-dependency Java 21 solar scientific calculator in `\app`.
- **Starting Checkpoint:** Completed Lab 1 (`.github/copilot-instructions.md` saved and verified in **References**). *(Need to catch up? Run `.\workshop\Fundamentals\lab-kit\catch-up.ps1 -Stage lab1`.)*
- **Six-Field Task Brief:**
  - **Outcome:** A working, zero-external-dependency Java 21 vintage scientific calculator under `\app` featuring a reflective LCD display, interactive photovoltaic solar panel, scientific & memory keys, extra hardware controls, embedded HTTP server (`http://127.0.0.1:8080`), optional Swing desktop UI, and passing initial unit tests.
  - **Allowed Files:** Everything under `\app\` (`C:\repos\ghwkshoprcmp\app\**`)
  - **Acceptance Criteria:** `.\app\test.ps1` compiles with JDK 21 and exits `0`; `.\app\run.ps1 --headless --port 8080` serves the interactive retro calculator at `http://127.0.0.1:8080`; generated files carry `AI Generated` code comments per `.github/copilot-instructions.md`; zero external `.jar` or runtime npm dependencies exist in `\app`.
  - **Preserved Behavior:** `\sampleapp` and `.github/copilot-instructions.md` remain intact.
  - **Out of Scope:** Automated Playwright E2E test suites *(covered in Lab 3)*.
  - **Validation:** Run `.\app\test.ps1` (or `./app/test.sh`), launch `.\app\run.ps1`, and visually test the LCD, solar dimmer, and scientific functions.

---

## Prerequisites

- **Java (JDK 21+) Installed:** Ensure both `java -version` and `javac -version` report **21+** before asking Copilot to compile `\app`. *(If Java is not installed yet, run `winget install --id Microsoft.OpenJDK.21 -e` on Windows or see [Lab 1 Prerequisites](./lab-01-setup-and-instructions.md#prerequisites--ensure-java-jdk-21-is-installed), then reopen your terminal.)*
- **Lab 1 Completed:** `.github/copilot-instructions.md` saved and verified in **References**.

---

## Step 1 — Start a Fresh Agent Session & Review Your Setup (3 minutes)

1. In VS Code Chat (`Ctrl+Alt+I` / `⌃⌘I`), click **`+` (New Chat)** so your session starts with a clean context window.
2. Confirm your four toolbar settings from Lab 1:
   - **Session Target:** `Copilot`
   - **Built-in Agent:** `Agent`
   - **Model:** `Copilot Fusion` (`Standard` or `High`; `Auto` if restricted by org policy)
   - **Permissions:** `Manual permissions`

---

## Step 2 — Launch the Build with a Structured Starting Prompt (20 minutes)

A great Agent-mode prompt states **what to build**, **how users interact with it**, **key edge cases**, and **how Copilot must verify its work**—while letting `.github/copilot-instructions.md` enforce your repo-wide rules.

Copy and send the following **Starting Prompt** into Chat:

```text
Create a complete, zero-external-dependency Java 21 scientific calculator application named `app` inside the `\app` folder off the repository root, following all rules in `.github/copilot-instructions.md`.

### Aesthetic & Hardware Design (1970s, 1980s & 1990s Pocket Calculator)
Make it look truly authentic—like an iconic 1970s/1980s/1990s pocket scientific calculator (such as a Casio fx-82/fx-85, Sharp EL-506, or TI-30 Solar):
1. **Faceplate & Chassis**: Brushed aluminum upper faceplate, recessed corner screws, retro model badging, and 3D beveled tactile keycaps with amber/gold secondary `2nd` legends above scientific keys.
2. **Vintage LCD Display**: Recessed olive-green reflective TN-LCD display featuring:
   - Top status annunciator row (`2nd`, `DEG`/`RAD`/`GRAD`, `M`, `SCI`, `ERR`, `SOLAR`)
   - Secondary upper expression/formula line (e.g., `sin(30) + sqrt(144) =`)
   - 12-digit main readout layered over faint `888888888888` unlit ghost segments
3. **Photovoltaic Solar Panel**: A realistic 4-cell copper-brown amorphous-silicon solar strip with silver busbars, specular glass glare, an interactive ambient light slider (`0–100% LUX`), and a `Thumb Cover` button:
   - Above 35% LUX: crisp LCD contrast
   - 10%–34% LUX: LCD segments progressively fade as light drops
   - Below 10% LUX: enters `LOW LIGHT` brownout (display blanks and ignores key presses until uncovered, preserving the previous value!)

### Architecture & Dual Presentation (Zero External Dependencies)
Use ONLY standard JDK 21 APIs (`java.*`, `javax.swing.*`, `java.awt.*`, `com.sun.net.httpserver.*`):
- `CalculatorEngine.java`: Thread-safe scientific engine supporting both algebraic prefix entry (`sin` -> `30` -> `=`) and classic 80s postfix entry (`30` -> `sin`), PEMDAS parentheses, `sin`/`cos`/`tan` + shifted `asin`/`acos`/`atan` in `DEG`/`RAD`/`GRAD`, `ln`/`e^x`, `log`/`10^x`, `x^y`/`yroot`, `sqrt`/`cbrt`, `x^2`/`x^3`, `1/x`/`n!`, `pi`/`e`, `%`, `+/-`, `EXP`, `DEL`, `C`, `AC`, `SCI` (`F↔E`), and memory registers (`MC`, `MR`, `M+`, `M-`, `MS`, `ANS`). Format numbers with `BigDecimal` (12 significant digits) so `0.1 + 0.2 = 0.3`, and return clear `DIV BY 0 ERR` / `MATH ERR` states.
- `CalculatorServer.java`: Embedded `com.sun.net.httpserver.HttpServer` serving the skeuomorphic HTML/CSS/JS calculator at `http://127.0.0.1:<port>` plus JSON endpoints (`GET /api/health`, `GET /api/state`, `POST /api/press`, `POST /api/evaluate`, `POST /api/solar`, `POST /api/era`).
- `CalculatorDesktopApp.java` & `Main.java`: Supports `--port <N>` (default `8080`), `--headless` (runs HTTP server only for CI/Playwright), and default desktop+server mode.
- Build, run, and test scripts for both Windows PowerShell (`\app\build.ps1`, `\app\run.ps1`, `\app\test.ps1` with automatic JDK 21 discovery) and Bash (`build.sh`, `run.sh`, `test.sh`).
- Initial pure-Java `TestRunner.java` + unit tests in `\app\test` that exit `0` on pass and `1` on failure.

Compile the project and run `.\app\test.ps1` to verify everything builds and passes before finishing.
```

### What to Watch While Agent Mode Works
1. **Check References:** Notice `.github/copilot-instructions.md` is automatically attached at the top of the turn.
2. **Approve Terminal Commands Safely:** When Copilot asks to run `javac` or `.\app\test.ps1`, inspect the command and click **Allow Once** (or **Allow in this Session** for `\app\test.ps1`).
3. **Self-Healing Loop:** If `javac` reports a syntax error or a unit test fails, watch how Agent mode reads the terminal output, edits the file, and re-runs `.\app\test.ps1` automatically!
4. **Steer or Recover Anytime:**
   - Need to nudge Copilot mid-run? Click the arrow next to **Send** and choose **Steer with Message**.
   - Don't like an edit? Use **Undo** on an individual file or hover your prompt and click **Restore Checkpoint**.

---

## Step 3 — Add Custom Retro Controls via Follow-Up Prompting (12 minutes)

Once the core calculator compiles and passes baseline unit tests, practice iterative Agent-mode development by adding **additional hardware controls** (or refining any missing ones):

Send this follow-up prompt in the **same** chat session:

```text
Enhance our calculator in `\app` with three additional retro hardware controls, keeping zero external dependencies and stable `data-testid` attributes:
1. **Hardware Era Switcher (`data-testid="era-70s"`, `era-80s`, `era-90s`)**: Switch live between a 1970s glowing crimson LED display, the 1980s olive reflective TN-LCD, and a 1990s cool teal two-line dot-matrix theme.
2. **Piezo Key-Click Beep Toggle (`data-testid="btn-sound"`)**: Optional retro square-wave piezo key beep synthesized with the browser's built-in Web Audio API (default OFF so automated tests run silently).
3. **Collapsible Thermal Roll History Tape (`data-testid="btn-tape"`, `data-testid="history-tape"`)**: Shows recent expressions and results, allowing a user to click a past result to load it back onto the LCD.

Add unit tests for the new state/history behavior and run `.\app\test.ps1` to confirm all tests pass.
```

---

## Step 4 — Launch & Manually Inspect Your Calculator (5 minutes)

1. Run your test suite to confirm a clean build:
   ```powershell
   .\app\test.ps1
   ```
   *(macOS/Linux: `./app/test.sh`)*
2. Launch your calculator:
   ```powershell
   .\app\run.ps1
   ```
   *(Or headless server mode: `.\app\run.ps1 --headless --port 8080`)*
3. Open **`http://127.0.0.1:8080`** in your browser (and inspect the Swing window if running desktop mode!):
   - Compute `sin(30) + sqrt(144) =` → confirm the LCD reads **`12.5`**.
   - Click **`Thumb Cover`** or drag the solar slider below `10%` → confirm the LCD dims into **`LOW LIGHT`** brownout, then recovers cleanly when uncovered!
   - Switch between **`70s LED`**, **`80s LCD`**, and **`90s VPAM`**, and open **`TAPE`**.
4. Stop the running terminal process with `Ctrl+C` when finished inspecting, then click **Keep** in Chat once satisfied with your file diffs.

---

## Troubleshooting

| Symptom | Likely Cause & Fix |
| :--- | :--- |
| `.\app\test.ps1` passes all tests but hangs ~30 seconds before exiting | `com.sun.net.httpserver.HttpServer` keeps an idle timer thread alive. Prompt Agent: *"Update `TestRunner.java` to call `System.exit(0)` after printing the summary when 0 tests fail, and `System.exit(1)` when any fail."* |
| Port `8080` is already in use (`BindException`) | Pass a custom port (`.\app\run.ps1 --headless --port 8085`) or stop any earlier server process in your terminal (`Ctrl+C`). |
| `0.1 + 0.2` shows `0.30000000000000004` | Prompt Agent: *"Format LCD numbers in `CalculatorEngine` using `BigDecimal.valueOf(val).round(new MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()` and add a unit test for `0.1 + 0.2`."* |

## Stretch Goal
Add an **`ENG` (Engineering Notation)** button (`data-testid="key-eng"`) that formats exponents in multiples of 3 (`10³`, `10⁶`, `10⁻³` — kilo, mega, milli) just like 1980s electrical-engineering calculators, complete with unit tests!

---

## 5-Minute Lab 2 Recap (Questions & Answer Landing Points)

1. **Q: Why did our starting prompt separate `CalculatorEngine` from `CalculatorServer` and `CalculatorDesktopApp`?**
   - *Answer Landing Point:* Separating pure domain math/state from HTTP and Swing adapters lets fast zero-dependency Java unit tests exercise 100% of calculation logic in milliseconds while giving Browser Control and Playwright a clean HTTP/DOM surface.
2. **Q: What should you do if Copilot Fusion's intermediate draft modified an extra file you didn't want?**
   - *Answer Landing Point:* Because workspace file edits happen directly on disk (and discarded Fusion drafts do not auto-revert disk edits), always inspect the Chat file list and click **Undo** on unwanted files or **Restore Checkpoint** to rewind cleanly.
3. **Q: Why did we put `data-testid` attributes into our Lab 2 build *before* writing UI tests in Lab 3?**
   - *Answer Landing Point:* Designing for testability upfront prevents brittle CSS/text-selector breakage when tweaking visual themes (`70s`/`80s`/`90s`) or button labels (`×` vs `*`).
