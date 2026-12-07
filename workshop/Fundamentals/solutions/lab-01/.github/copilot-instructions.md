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
