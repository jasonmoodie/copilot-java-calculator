# Student Guide — GitHub Copilot Fundamentals Workshop
## Building & Testing a Vintage 70s/80s/90s Solar Scientific Calculator

Welcome! Over the next **3 hours (180 minutes)**, you will learn how to partner with **GitHub Copilot** in Visual Studio Code to design, govern, build, and test a complete **zero-dependency Java 21 scientific calculator** inside the `\app` folder of this repository.

---

## 1. Prerequisites & 5-Minute Environment Check

Verify these tools are installed on your machine before starting Lab 1:
- **Java Development Kit (JDK) 21+ (Required):** Both `java` and `javac` (the compiler—not just a JRE) must be installed:
  ```powershell
  java -version
  javac -version
  ```
  - *Missing Java?* Install OpenJDK 21 and reopen your terminal:
    - **Windows:** `winget install --id Microsoft.OpenJDK.21 -e`
    - **macOS:** `brew install --cask microsoft-openjdk@21`
    - **Ubuntu/Debian:** `sudo apt-get update && sudo apt-get install -y openjdk-21-jdk`
- **Visual Studio Code** (latest release) with **GitHub Copilot** signed in and **Workspace Trust** enabled
- **Node.js 20+** (`node`, `npm`, `npx`) for running Lab 3's Playwright UI test suite

Run this quick preflight command from the repository root (`C:\repos\ghwkshoprcmp`):

**Windows (PowerShell):**
```powershell
.\sampleapp\test.ps1
```

**macOS / Linux (Bash):**
```bash
./sampleapp/test.sh
```

You should see **`Summary: 10 passed, 0 failed, 10 total`**.

---

## 2. Core GitHub Copilot Concepts Cheat-Sheet

| Control in VS Code Chat | What to Select Today | Why It Matters |
| :--- | :--- | :--- |
| **Session Target (Harness)** | **`Copilot`** | Runs on the shared GitHub Copilot SDK (`Agent Host`). Supports `.github/copilot-instructions.md`, built-in browser tools, and persistent sessions. *(Avoid `Local`, which is deprecated.)* |
| **Built-in Agent (Mode)** | **`Agent`** *(plus `Ask` for Q&A)* | `Ask` is read-only Q&A. `Plan` (`/plan`) drafts an implementation plan. **`Agent`** autonomously edits files, runs terminal builds/tests, reads compiler output, and iterates until green. |
| **Model Picker** | **`Copilot Fusion`** *(`Standard` or `High`; fallback: `Auto`)* | Dynamically routes each prompt using **Single**, **Cascade**, or multi-model **Critique** patterns instead of locking you to one static model. |
| **Permissions** | **`Manual permissions`** | Prompts before running terminal commands (**Allow Once** / **In this Session**). Workspace file edits apply directly so builds/tests can run—review diffs with **Keep** / **Undo** or **Restore Checkpoint**. |

---

## 3. Your Hands-On Lab Roadmap

> **Important Workspace Rule:** Throughout all three labs, your own calculator lives in **`\app`** (`<repo-root>/app`). Leave **`\sampleapp`** untouched so you can compare your UI and architecture against the finished reference anytime!

### [Lab 1 — Chat Setup & Repository Governance (`25 min`)](./labs/lab-01-setup-and-instructions.md)
- Configure `Session Target = Copilot`, `Agent` mode, `Manual permissions`, and `Copilot Fusion`.
- Create `.github/copilot-instructions.md` enforcing:
  1. Build strictly in `\app`
  2. Zero external Java dependencies (`java.*`, `javax.*`, `com.sun.net.httpserver.*` only)
  3. Always create unit tests and always run unit tests before completing work
  4. Tag all AI-generated code as **`AI Generated`** in code comments
  5. Proactively add authentic retro hardware controls + stable `data-testid` selectors
- **Checkpoint:** `.github/copilot-instructions.md` appears under **`References`** in a fresh chat response.

### [Lab 2 — Build the Vintage Solar Scientific Calculator in `\app` (`45 min`)](./labs/lab-02-build-vintage-calculator.md)
- Use a structured starting prompt in **Agent** mode to generate your complete Java 21 calculator in `\app` (segmented/ghosted olive-green LCD, 4-cell copper solar panel with lux/brownout simulation, scientific & memory keypad, embedded HTTP server + Swing UI, and initial unit tests).
- Send a follow-up prompt to add custom controls (`70s/80s/90s` Era Switcher, Piezo Beep toggle, Thermal Roll History Tape).
- **Checkpoint:** `.\app\test.ps1` passes and `http://127.0.0.1:8080` renders your interactive vintage calculator.

### [Lab 3 — Unit Tests, Browser Control & Playwright UI Tests (`45 min`)](./labs/lab-03-unit-and-ui-testing.md)
- **Step A (Unit Tests First):** Expand pure-Java unit tests in `\app\test` for PEMDAS, `0.1 + 0.2`, `DEG`/`RAD`/`GRAD`, shifted functions (`n!`, `asin`, `cbrt`), memory, division-by-zero recovery, and `< 10% LUX` solar brownout.
- **Step B (Integrated Browser Control):** Have Copilot launch `\app`, open `http://127.0.0.1:8080` in VS Code's Integrated Browser, click keys, and verify `sin(30) + sqrt(144) = 12.5`.
- **Step C (Playwright E2E Suite):** Have Copilot build and execute repeatable Playwright UI & calculation accuracy specs in `\app\ui-tests`.
- **Checkpoint:** Both `.\app\test.ps1` and `npx playwright test` pass with zero failures!

---

## 4. Need a Clean Catch-Up Checkpoint?

Fell behind or want to reset to the start of a lab? Use the non-destructive `catch-up` helper (pass `-Force` only when you intentionally want to replace your current `\app` files):

```powershell
# Catch up to the end of Lab 1 (.github/copilot-instructions.md installed)
.\workshop\Fundamentals\lab-kit\catch-up.ps1 -Stage lab1 -Force

# Catch up to the end of Lab 2 (complete working calculator in \app)
.\workshop\Fundamentals\lab-kit\catch-up.ps1 -Stage lab2 -Force

# Catch up to the end of Lab 3 (calculator + full unit & Playwright UI tests in \app)
.\workshop\Fundamentals\lab-kit\catch-up.ps1 -Stage lab3 -Force
```

*(macOS/Linux: `./workshop/Fundamentals/lab-kit/catch-up.sh --stage lab1|lab2|lab3 --force`)*

---

## 5. Key Takeaways to Bring Back to Your Team

1. **Set the Harness & Mode First:** `Copilot` harness + `Agent` mode + `Copilot Fusion` + `Manual permissions` gives beginners autonomous capability with clear human approval checkpoints.
2. **Put Team Standards in `.github/copilot-instructions.md`:** Architectural rules, zero-dependency policies, and mandatory test execution belong in versioned instructions—not copy-pasted in every prompt.
3. **Verify in Layers:** Fast unit tests catch math/domain edge cases in milliseconds; Integrated Browser Control gives instant visual feedback; committed Playwright E2E specs lock in UI & calculation accuracy permanently.
