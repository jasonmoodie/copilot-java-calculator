# Lab 3 — Build & Run Unit Tests, Browser Control Checks & Playwright UI Tests

- **Allocated Time:** **45 minutes** *(40 minutes hands-on + 5 minutes instructor recap)*
- **Learning Goal:** Progress from fast **pure-Java unit tests** to interactive **VS Code Integrated Browser Control** inspection, and finally to a repeatable **Playwright end-to-end UI test suite** that verifies both visual hardware states (LCD & solar panel) and mathematical calculation accuracy.
- **Starting Checkpoint:** Completed Lab 2 with a working Java solar scientific calculator in `\app`. *(Need to catch up? Run `.\workshop\Fundamentals\lab-kit\catch-up.ps1 -Stage lab2`.)*
- **Six-Field Task Brief:**
  - **Outcome:** Expanded edge-case Java unit tests in `\app\test` + interactive Browser Control verification + a passing Playwright E2E test suite in `\app\ui-tests`.
  - **Allowed Files:** `\app\test\**` and `\app\ui-tests\**` *(plus bug fixes in `\app\src\**` if tests uncover real calculation or UI defects!)*
  - **Acceptance Criteria:** `.\app\test.ps1` passes all Java unit & HTTP tests (`0 failed`); Copilot verifies live calculations in the Integrated Browser; `npx playwright test` in `\app\ui-tests` passes 100% of UI & accuracy tests.
  - **Preserved Behavior:** `\app\src` remains **100% zero-external-dependency Java**; `\sampleapp` remains untouched.
  - **Out of Scope:** Cloud deployment or external third-party browser extensions.
  - **Validation:** CLI test outputs from `.\app\test.ps1` and `npx playwright test` showing zero failures.

---

## Prerequisites

- **Java (JDK 21+) Installed:** Confirm `java -version` and `javac -version` report **21+** so unit tests and the headless Java server can compile and run. *(If Java is missing, install via `winget install --id Microsoft.OpenJDK.21 -e` on Windows or see [Lab 1 Prerequisites](./lab-01-setup-and-instructions.md#prerequisites--ensure-java-jdk-21-is-installed).)*
- **Node.js 20+ Installed:** Confirm `node --version` and `npx --version` succeed for Part 3's Playwright E2E test runner.
- **Lab 2 Completed:** Working Java solar scientific calculator inside `\app`.

---

## Part 1 — Expand & Run Pure-Java Unit Tests First (15 minutes)

Unit tests are your fastest, cheapest feedback loop—they test dozens of mathematical edge cases in under 2 seconds without spinning up a browser.

1. Start a **New Chat (`+`)** in VS Code (`Session Target = Copilot`, `Agent`, `Copilot Fusion`, `Manual permissions`).
2. Send this unit-testing prompt:

   ```text
   Audit `\app\src` and `\app\test` against `.github/copilot-instructions.md` and expand our zero-dependency Java unit test suite so every critical scientific calculator behavior is verified:

   1. **Arithmetic & Precision**: `0.1 + 0.2 = 0.3`, operator precedence `2 + 3 * 4 = 14`, nested parentheses `(2 + 3) * (10 - 4) = 30`, percentage `200 + 15% = 230`, sign toggle `+/-`, and `DEL` backspace.
   2. **Trigonometry & Angle Modes**: `sin(30) = 0.5` and `cos(60) = 0.5` in `DEG`; exact zeroes `sin(180) = 0` and `cos(90) = 0`; `DRG` switching to `RAD` (`sin(pi / 2) = 1`) and `GRAD` (`sin(100) = 1`).
   3. **2nd / Shift Scientific Functions**: `asin(0.5) = 30` (in `DEG`), `10^3 = 1000`, `ln(e) = 1`, `sqrt(144) = 12`, `cbrt(27) = 3`, `2^10 = 1024`, and factorial `5! = 120`.
   4. **Memory & ANS Chaining**: `M+`, `M-`, `MR`, `MC`, `MS`, and `ANS` reuse across calculations.
   5. **Error States & Clean Recovery**: Division by zero (`9 / 0 =` -> error state), `tan(90)` in `DEG` -> error state, `sqrt(-9)` -> error state, and clean recovery after pressing `AC` or starting a new calculation.
   6. **Solar Panel Brownout**: Setting solar level below `10%` activates `lowPower`, blanks the display, ignores key presses while dark, and restores the prior number cleanly when solar lux returns to `85%`.

   If any unit test uncovers a real bug in `CalculatorEngine` or `CalculatorServer`, fix the bug in `\app\src` (never weaken the test!). Run `.\app\test.ps1` and report the final pass/fail summary.
   ```

3. Approve `.\app\test.ps1` when prompted and verify **0 failures** in the terminal output!

---

## Part 2 — Interactive UI Inspection with Copilot Browser Control (10 minutes)

Before writing permanent E2E test code, let Copilot **see and click** your running calculator using VS Code's built-in **Integrated Browser** tools (`openBrowserPage`, `readPage`, `clickElement`, `screenshotPage`, `runPlaywrightCode`).

1. **Verify Browser Tools Are Enabled:**
   - Click the **Configure Tools** icon in the Chat input bar (or run **`Chat: Open Customizations` → `Tools`**) and ensure the built-in **Browser / Integrated Browser** tools are checked. *(VS Code setting `workbench.browser.enableChatTools` is `true` by default.)*
2. Send this interactive **Browser Control** prompt in Chat:

   ```text
   Start our Java calculator server in `\app` in headless mode on port 8080 (`.\app\run.ps1 --headless --port 8080`), then use your built-in Browser Control tools to open `http://127.0.0.1:8080` and verify both the UI and calculation accuracy:

   1. Inspect the page to confirm the vintage faceplate, 4-cell solar panel, LCD ghost segments, status indicators (`DEG`, `SOLAR`), and scientific keypad render with zero console errors.
   2. Click keys in the browser to calculate `sin(30) + sqrt(144) =` and verify the LCD displays `12.5`.
   3. Trigger the solar panel `Thumb Cover` (or set solar light < 10% LUX), confirm the LCD enters low-light brownout, then uncover the solar panel and confirm `12.5` returns.
   4. Switch the Era control (`70s LED` -> `80s LCD` -> `90s VPAM`) and open the history `TAPE` to verify `12.5` is logged.
   5. Capture a screenshot and report a pass/fail table for all 4 checks. If you spot any visual clipping or calculation mismatch, fix it, reload the browser page, and re-verify!
   ```

3. Watch Copilot open the Integrated Browser right inside VS Code, click buttons on your vintage calculator, inspect DOM state, and report the live check table!
   > **Pro Tip — Collaborative Debugging:** In the Integrated Browser toolbar, you can also click **`Add to Chat`** to attach a specific **Page element**, **Screenshot**, or **Console log** directly to your next prompt!

---

## Part 3 — Build & Run Repeatable Playwright E2E UI Tests (15 minutes)

Interactive Browser Control is fantastic for exploratory checks, **but it is ephemeral**—once the chat ends, those clicks aren't saved for future regressions. Now let's have Copilot generate a committed, repeatable **Playwright** suite inside `\app\ui-tests` (keeping your Java code in `\app\src` 100% dependency-free!).

1. Send this **Playwright UI Test** prompt in Agent mode:

   ```text
   Create a repeatable Playwright end-to-end UI test suite in `\app\ui-tests` (keeping the Java application in `\app\src` completely free of external dependencies):

   1. Create `\app\ui-tests\package.json` (`"type": "module"`, devDependency `@playwright/test`) and `\app\ui-tests\playwright.config.mjs` configured for headless Chromium with a `webServer` block that automatically starts our Java calculator on port `18080` (`powershell -ExecutionPolicy Bypass -File ../run.ps1 --headless --port 18080` on Windows, `../run.sh --headless --port 18080` on macOS/Linux) and waits for `http://127.0.0.1:18080/api/health`.
   2. Create `\app\ui-tests\tests\calculator-ui.spec.mjs` using `data-testid` locators to verify:
      - **Retro Hardware UI Presence**: Faceplate, 4-cell solar panel (`solar-panel`), solar slider (`solar-slider`), LCD readout (`lcd-display`), ghost segments, and `DEG` + `SOLAR` annunciators are visible.
      - **Arithmetic & PEMDAS Accuracy**: `( 15 + 25 ) × 3 ÷ 4 =` displays `30`, and `0.1 + 0.2 =` displays `0.3`.
      - **Scientific & Shifted Accuracy**: `sin(30) + sqrt(144) =` displays `12.5`; `5` -> `2nd` -> `1/x` (`n!`) displays `120`; switching `DRG` to `RAD` and computing `cos(π) =` displays `-1`.
      - **Memory & History Tape**: Storing with `M+`, clearing with `AC`, recalling with `MR`, and verifying entries appear in `history-tape`.
      - **Error Handling & Recovery**: `8 ÷ 0 =` shows `ERR` annunciator and `DIV BY 0 ERR`, and pressing `AC` clears the error cleanly.
      - **Solar Panel Thumb-Cover Physics**: Clicking `btn-cover-solar` (or setting lux < 10%) triggers low-light brownout and ignores key presses until uncovered, then restores the previous display value.
      - **Era Theme Switcher & Keyboard Input**: Switching `70s` / `80s` / `90s` updates `body[data-era]`, and typing `7*8` + `Enter` on the keyboard displays `56`.
   3. Install Playwright in `\app\ui-tests` if needed, run `npx playwright test`, fix any selector or timing issues without weakening assertions, and report the passing test results!
   ```

2. Approve the `npm install` (scoped strictly inside `\app\ui-tests`) and `npx playwright test` commands when prompted.
3. **Pass Checkpoint:**
   - `.\app\test.ps1` passes 100% of pure-Java unit & HTTP API tests.
   - `npx playwright test` (inside `\app\ui-tests`) passes 100% of browser UI & calculation accuracy specs!

---

## Troubleshooting

| Symptom | Likely Cause & Fix |
| :--- | :--- |
| `npx playwright test` says Chromium executable doesn't exist | Run `npx playwright install chromium` inside `\app\ui-tests`, or set `channel: 'msedge'` in `playwright.config.mjs` on Windows where Microsoft Edge is pre-installed! |
| Playwright `webServer` times out waiting for port `18080` | Confirm `\app\build.ps1` has already compiled `\app\out\main`, and verify `/api/health` returns HTTP `200`. |
| Clicks happen faster than async `/api/press` responses | Ensure clicks `await` response completion or assert final state with Playwright's auto-retrying `await expect(page.getByTestId('lcd-display')).toHaveText('12.5')` instead of one-shot `.textContent()`. |

## Stretch Goal
Use Playwright's `await expect(page.getByTestId('calculator-shell')).toHaveScreenshot()` visual regression assertion across all three eras (`70s LED`, `80s LCD`, `90s VPAM`) to catch unintended CSS layout shifts!

---

## 5-Minute Lab 3 Recap (Questions & Answer Landing Points)

1. **Q: Why did we run Java unit tests *before* Browser Control and Playwright UI tests?**
   - *Answer Landing Point:* The **Testing Pyramid**—pure Java unit tests isolate math/parser bugs in milliseconds, whereas UI tests validate DOM wiring, CSS contrast/era state, keyboard handling, and end-to-end HTTP integration.
2. **Q: When should you use Copilot's Integrated Browser Control vs. committed Playwright `.spec.mjs` files?**
   - *Answer Landing Point:* Use **Browser Control** during development for fast visual inspection and interactive debugging; commit **Playwright specs** so every future edit (by a human or AI agent!) is regression-tested automatically in CI and locally.
3. **Q: Why did we use Playwright's `expect(locator).toHaveText(...)` instead of reading `textContent()` immediately after `.click()`?**
   - *Answer Landing Point:* Because button clicks trigger asynchronous `fetch('/api/press')` calls to the Java backend; Playwright web-first assertions automatically retry until the DOM updates, eliminating flaky `sleep` timers.
