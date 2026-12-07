# Instructor Facilitation Guide — GitHub Copilot Fundamentals Workshop

> **Audience:** Developers new to GitHub Copilot (familiar with basic Java/web concepts, zero prior AI agent customization experience assumed).
> **Format:** Presentation-first **180-minute** hands-on workshop (`5 + 45 + 25 + 45 + 10 + 45 + 5 = 180 min`).

---

## 1. Pre-Delivery Instructor Checklist (T-15 Minutes)

1. **Validate Repository Customizations & Git Hygiene:**
   ```powershell
   node .\.github\skills\workshop-verify\scripts\validate-customizations.mjs .
   .\sampleapp\test.ps1
   ```
2. **Start `\sampleapp` on Port `8090` for Your Opening Show-and-Tell:**
   ```powershell
   .\sampleapp\run.ps1 --headless --port 8090
   ```
   Open `http://127.0.0.1:8090` so learners immediately see the finished **CASI-SOLAR fx-85S** 1980s calculator—drag the solar slider below `10% LUX` to show the LCD brownout live! (Stop port `8090` before Labs begin.)
3. **Confirm Clean Root State on Learner Machines:**
   - Ensure `.github\copilot-instructions.md` and `\app` do **not** exist yet at the start of Lab 1 (or run `.\workshop\Fundamentals\lab-kit\setup-lab.ps1 -Target <practice-folder>` to create a fresh practice workspace).
4. **Verify Network / Browser Readiness for Lab 3:**
   - If venue Wi-Fi is slow, pre-warm Playwright browsers or remind Windows attendees they can configure `channel: 'msedge'` in `playwright.config.mjs` to use pre-installed Microsoft Edge.

---

## 2. Minute-by-Minute Run-of-Show (180 Minutes)

### `0:00 – 0:05` (5 min) — Welcome, Preflight & The Vintage Calculator Hook
- Show `http://127.0.0.1:8090` (`\sampleapp`): press `sin` → `3` → `0` → `+` → `√x` → `1` → `4` → `4` → `=` (`12.5`), flip `70s LED` / `80s LCD` / `90s VPAM`, and cover the solar cell!
- Have every student run `.\sampleapp\test.ps1` (`./sampleapp/test.sh`) and confirm Workspace Trust is accepted.

### `0:05 – 0:50` (45 min) — Uninterrupted Initial Presentation & Live Demo
Deliver the entire conceptual foundation **before** opening Lab 1 so learners understand *why* each control exists:
- **0:05 – 0:15 (10m) — The Copilot Mental Model & Chat Modes:**
  - Inline ghost text vs. **Inline Chat** (`Ctrl+I`) vs. **`Ask`** (read-only) vs. **`Plan`** (`/plan`) vs. **`Agent`** (autonomous perceive → plan → edit → execute → verify loop).
  - *Live Demo Cue:* Run one `Ask` prompt on `\sampleapp` and point out zero files changed.
- **0:15 – 0:27 (12m) — Harnesses, Permissions & Copilot Fusion:**
  - **`Session Target = Copilot`** (GitHub Copilot SDK in Agent Host) vs. deprecated **`Local`** harness (retiring Feb 2027) and provider harnesses (`Claude`/`Codex`). Emphasize: *pick the harness before sending message 1*.
  - **`Copilot Fusion`** (GA): Explain **Single**, **Cascade**, and **Critique** multi-model routing (`Standard` on all plans; `High`/`Max` on Pro+/Max/Business/Enterprise; fallback to **`Auto`** when org policies restrict pool models).
  - **`Manual permissions` & Checkpoints:** Clarify the #1 beginner surprise—*Manual permissions prompts on terminal commands, NOT every workspace file save*. Demo **Keep** / **Undo** and **Restore Checkpoint**.
- **0:27 – 0:38 (11m) — Governing Copilot with `.github/copilot-instructions.md`:**
  - Show how `.github/copilot-instructions.md` acts as persistent team engineering standards: target folder (`\app`), zero external Java dependencies, mandatory unit test creation & execution, anti-tampering test rules, **`AI Generated` code comment attribution**, and `data-testid` hooks.
  - Show **`Chat: Open Customizations → Instructions`** and the **`References`** dropdown on a chat reply.
- **0:38 – 0:50 (12m) — Designing for Zero-Dependency Testability (Unit → Browser Control → Playwright):**
  - Walk through the architecture diagram from [`docs/reflection-and-architecture.md`](./docs/reflection-and-architecture.md): why pairing `CalculatorEngine` with JDK's built-in `HttpServer` preserves 100% zero Java dependencies *and* unlocks Integrated Browser Control + Playwright UI verification.

### `0:50 – 1:15` (25 min) — Lab 1: Setup, Fusion & `copilot-instructions.md`
- **0:50 – 1:10 (20m):** Student work on [Lab 1](./labs/lab-01-setup-and-instructions.md). Circulate to check `Session Target = Copilot` and exact filename `.github/copilot-instructions.md`.
- **1:10 – 1:15 (5m):** **Lab 1 Recap** (use Answer Key below). Rescue stragglers with `catch-up.ps1 -Stage lab1 -Force`.

### `1:15 – 2:00` (45 min) — Lab 2: Build the Vintage Solar Calculator in `\app`
- **1:15 – 1:55 (40m):** Student work on [Lab 2](./labs/lab-02-build-vintage-calculator.md). Encourage students who finish Step 2 early to get creative in Step 3 (`70s/80s/90s` eras, piezo beep, `ENG` mode, thermal tape).
- **1:55 – 2:00 (5m):** **Lab 2 Recap** (show 2 student calculator designs on projector!).

### `2:00 – 2:10` (10 min) — Break & Mid-Workshop Catch-Up
- Anyone whose `\app` isn't compiling cleanly runs `.\workshop\Fundamentals\lab-kit\catch-up.ps1 -Stage lab2 -Force` so everyone enters Lab 3 with a working calculator.

### `2:10 – 2:55` (45 min) — Lab 3: Unit Tests, Browser Control & Playwright UI Tests
- **2:10 – 2:50 (40m):** Student work on [Lab 3](./labs/lab-03-unit-and-ui-testing.md) (15m pure-Java unit tests → 10m Integrated Browser Control → 15m Playwright E2E specs).
- **2:50 – 2:55 (5m):** **Lab 3 Recap** (discuss Testing Pyramid + Browser Control vs. committed Playwright suites).

### `2:55 – 3:00` (5 min) — Wrap-Up, Server Cleanup & Next Steps
- Remind students to stop any background Java servers (`Ctrl+C`) and share how to apply `.github/copilot-instructions.md` + Agent testing loops to their production repos Monday morning.

---

## 3. Common Beginner Pitfalls & Coaching Interventions

| Pitfall Observed | Instructor Coaching Cue |
| :--- | :--- |
| Student puts `copilot-instructions.md` in repo root instead of `.github/` | Show **`Chat: Open Customizations → Instructions`**. If it isn't listed there, move it into `.github\copilot-instructions.md` and click **`+` New Chat**. |
| Student forgets to switch from `Ask` to `Agent` in Lab 2 | Copilot prints giant code blocks in chat instead of creating `\app` files. Have them switch the picker to **`Agent`** and resend the prompt. |
| Student clicks **Allow** blindly or panics when 8 files change | Pause and celebrate the learning moment: demonstrate clicking a file in the Chat Working Set to view the inline diff, and show **Restore Checkpoint**. |
| Rapid Playwright button clicks race async `fetch('/api/press')` calls | Coach them to prompt Copilot: *"Serialize client `/api/press` requests through a sequential Promise queue in `app.js` and use Playwright `await expect(locator).toHaveText(...)` assertions."* |
| Running short on time (15 minutes behind schedule) | **Safe Time Cut:** Keep Lab 3 Part 1 (Java unit tests) and Part 2 (Integrated Browser Control) hands-on, then demonstrate Part 3 (`solutions/lab-03/ui-tests`) live or have students copy the config via `catch-up.ps1 -Stage lab3`. |

---

## 4. Recap Question Answer Keys

### Lab 1 Answer Key
1. **Why choose `Copilot` harness before message 1?** Session Target locks the runtime SDK/tool/instruction semantics for that session; switching `Ask`/`Agent` or models later never changes the harness, and `Local` is deprecated.
2. **How does `Copilot Fusion` route requests?** Dynamically chooses **Single**, **Cascade**, or multi-model **Critique** per turn (`Auto` is the fallback when org policy disables Fusion pool models).
3. **Is `.github/copilot-instructions.md` hard enforcement?** No—it is persistent model context. Pair it with `Manual permissions`, diff review, and executable test scripts.

### Lab 2 Answer Key
1. **Why split `CalculatorEngine` from `CalculatorServer` / `CalculatorDesktopApp`?** Enables sub-second pure-Java unit testing *and* browser/Playwright testing without external dependencies.
2. **What if an intermediate Fusion draft left unwanted file edits?** Review the Chat Working Set; use **Undo** per file or **Restore Checkpoint** (workspace edits are not auto-reverted when a draft is discarded).
3. **Why require `data-testid` in Lab 2?** Decouples Lab 3 UI automation from visual CSS/era label changes.

### Lab 3 Answer Key
1. **Why unit tests before UI tests?** Unit tests pinpoint math/rounding/trig-pole defects in milliseconds; UI tests verify DOM wiring, solar contrast physics, keyboard events, and HTTP integration.
2. **Browser Control vs. Playwright `.spec.mjs`?** Browser Control is interactive & ephemeral during coding turns; committed Playwright specs provide repeatable regression protection on every future change.
3. **Why `await expect(locator).toHaveText(...)`?** Auto-retries across async `fetch` roundtrips without brittle `setTimeout` sleeps.
