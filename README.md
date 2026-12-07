# Vintage Solar Scientific Calculator & GitHub Copilot Beginner Workshop

This repository contains two complementary parts:

1. **[`/sampleapp`](./sampleapp/README.md) — `SOLAR-CALC fx-85S` (Finished Reference Application)**
   - A **zero-external-dependency Java 21 scientific calculator** inspired by iconic pocket calculators of the **1970s, 1980s, and 1990s**.
   - Features an authentic olive-green reflective LCD display with faint `888888888888` ghost segments, a 4-cell copper photovoltaic solar panel with interactive ambient light / thumb-cover brownout simulation, 70s/80s/90s hardware era switching, optional piezo key-beep, thermal history tape, an embedded JDK HTTP server (`http://127.0.0.1:8080`) for browser/Playwright testing, an optional Java2D/Swing desktop UI, and a pure-Java unit & HTTP test suite.

2. **[`/workshop/Fundamentals`](./workshop/Fundamentals/README.md) — Beginner GitHub Copilot Workshop**
   - A complete **180-minute hands-on workshop** teaching beginners to GitHub Copilot how to configure **Agent mode**, the **Copilot harness**, and **Copilot Fusion**, author `.github/copilot-instructions.md`, build their own calculator under **`\app`**, and verify UI + calculation accuracy with **Java unit tests**, **Integrated Browser Control**, and **Playwright**.
   - Includes Student & Instructor Markdown guides, 3 sequential labs with recaps, non-destructive setup/catch-up scripts (`lab-kit`), reference solutions, editable PowerPoint decks, and narrated 1080p MP4 explainer videos with SRT/VTT captions.

## Quick Verification Commands

```powershell
# 1. Build and run all zero-dependency Java unit + HTTP tests for sampleapp
.\sampleapp\test.ps1

# 2. Launch sampleapp (starts http://127.0.0.1:8080 + desktop window)
.\sampleapp\run.ps1

# 3. Run Lab 3 Playwright E2E UI verification suite
Push-Location .\workshop\Fundamentals\solutions\lab-03\ui-tests
npx playwright test
Pop-Location
```
