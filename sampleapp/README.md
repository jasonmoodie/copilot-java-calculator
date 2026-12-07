# SOLAR-CALC fx-85S (`sampleapp`)

A **zero-dependency Java 21 vintage scientific calculator** inspired by iconic pocket calculators of the **1970s, 1980s, and 1990s** (`Casio fx-82 / fx-85`, `Sharp EL-506`, and `TI-30 / TI-36X Solar`).

## Highlights

- **Zero External Dependencies**: Built strictly with standard JDK 21 APIs (`java.math`, `com.sun.net.httpserver`, `java.net.http`, `java.awt`, `javax.swing`). No Maven/Gradle third-party libraries or external test frameworks.
- **Authentic Retro Hardware Experience**:
  - **4-Cell Amorphous Silicon Photovoltaic Solar Panel** with interactive ambient light (`0–100% LUX`) and **Thumb Cover** simulation—watch the LCD contrast fade and enter low-light brownout below `10% LUX` just like real 80s solar calculators.
  - **Recessed Reflective LCD Display** with 12-digit readout, faint `888888888888` ghost segments, expression line, and status annunciators (`2nd`, `DEG`/`RAD`/`GRAD`, `M`, `SCI`, `ERR`, `SOLAR`).
  - **Three Classic Era Aesthetics**: Switch live between **1970s Red Bubble LED**, **1980s Olive TN-LCD** (default), and **1990s Cool Teal VPAM**.
  - **Optional Piezo Key-Click Beep** & **Collapsible Thermal Roll History Tape**.
- **Dual Interface Sharing One Live Java Engine**:
  1. **Embedded Local Web UI + JSON API** (`http://127.0.0.1:8080`) for browser interaction, VS Code Integrated Browser Control, and Playwright E2E testing.
  2. **Native Java2D/Swing Desktop Window** (`CalculatorDesktopApp`) with custom-painted brushed aluminum faceplate, solar cells, and 3D beveled keycaps.
- **Full Scientific Feature Set**:
  - Supports **both** 90s algebraic prefix entry (`sin` → `30` → `=`) **and** 80s immediate postfix unary entry (`30` → `sin`).
  - Trigonometry (`sin`, `cos`, `tan`) & shifted inverse trig (`asin`, `acos`, `atan`) in `DEG`, `RAD`, and `GRAD`.
  - Logarithms & exponentials (`ln`, `eˣ`, `log`, `10ˣ`), powers & roots (`xʸ`, `ʸ√x`, `√x`, `∛x`, `x²`, `x³`), `1/x`, factorials (`n!`), constants (`π`, `e`), `%`, `±`, `EXP`, parentheses, and memory registers (`MC`, `MR`, `M+`, `M-`, `MS`, `ANS`).

## Quick Start

### Windows (PowerShell)

```powershell
# Compile and run all zero-dependency Java unit + HTTP API tests
.\sampleapp\test.ps1

# Launch calculator (starts http://127.0.0.1:8080 + desktop Swing window)
.\sampleapp\run.ps1

# Headless server mode (ideal for Playwright / Integrated Browser testing)
.\sampleapp\run.ps1 --headless --port 8080
```

### macOS / Linux (Bash)

```bash
./sampleapp/test.sh
./sampleapp/run.sh --headless --port 8080
```

## REST API Endpoints

| Method | Path | Example Body | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/health` | — | Health check (`{"status":"ok"}`) |
| `GET` | `/api/state` | — | Full snapshot of LCD, expression, angle mode, memory, solar lux, and history |
| `POST` | `/api/press` | `{"key":"SIN"}` | Presses a calculator button and returns the updated snapshot |
| `POST` | `/api/evaluate` | `{"expression":"sin(30)+sqrt(144)","angleMode":"DEG"}` | Evaluates an arbitrary expression directly |
| `POST` | `/api/solar` | `{"level":18}` | Sets ambient light level (`0–100`) on the photovoltaic panel |
| `POST` | `/api/era` | `{"era":"80S"}` | Switches hardware era (`70S`, `80S`, `90S`) |
