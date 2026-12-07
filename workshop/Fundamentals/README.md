# GitHub Copilot Fundamentals Workshop
## Build & Verify a Vintage 70s/80s/90s Java Solar Scientific Calculator

A complete, hands-on **180-minute beginner workshop** teaching developers how to go from zero GitHub Copilot experience to confidently building, governing, and testing a **zero-dependency Java 21 vintage scientific calculator** (`\app`) modeled after [`\sampleapp`](../../sampleapp/README.md).

## Student Prerequisites

- **Java Development Kit (JDK 21+):** Ensure `java -version` and `javac -version` report **21+** (`winget install --id Microsoft.OpenJDK.21 -e` on Windows; `brew install --cask microsoft-openjdk@21` on macOS; `openjdk-21-jdk` on Linux).
- **Visual Studio Code** with **GitHub Copilot** signed in and **Workspace Trust** accepted.
- **Node.js 20+** (`node` / `npx`) for Lab 3 Playwright UI verification.

---

## Learning Objectives & Observable Checkpoints

| # | Learning Objective | Hands-On Exercise | Observable Pass/Fail Checkpoint |
| :- | :--- | :--- | :--- |
| **1** | Configure GitHub Copilot Chat for autonomous development using **Agent mode**, the **Copilot harness**, and **Copilot Fusion** model routing. | **Lab 1 (Part A):** Set Session Target = `Copilot`, Built-in Agent = `Agent`, Permissions = `Manual permissions`, and Model = `Copilot Fusion` (`Standard`/`High`, or `Auto` fallback). Compare `Ask` vs `Agent`. | Chat header/watermark confirms **Copilot** harness; `Ask` performs zero file writes; response footer displays routed Fusion model(s). |
| **2** | Govern repository-wide AI behavior with `.github/copilot-instructions.md`. | **Lab 1 (Part B):** Author `.github/copilot-instructions.md` enforcing `\app` workspace scope, zero external Java dependencies, mandatory unit test creation/execution, `AI Generated` code comment tags, and extra retro controls. | **Chat: Open Customizations → Instructions** lists `.github/copilot-instructions.md`; fresh chat response **References** attaches the file automatically. |
| **3** | Prompt Agent mode to build a multi-file, zero-dependency Java application with rich retro UI controls. | **Lab 2:** Run a structured starting prompt to build the solar scientific calculator in `\app`, iterate to add custom hardware controls, and inspect diffs (**Keep** / **Undo** / **Restore Checkpoint**). | `\app\build.ps1` compiles cleanly with JDK 21+; `http://127.0.0.1:8080` renders the vintage LCD + 4-cell solar panel + extra controls with zero external `.jar` dependencies. |
| **4** | Verify calculation accuracy and UI behavior with **Java unit tests**, **Integrated Browser Control**, and **Playwright**. | **Lab 3:** Expand & run pure-Java unit tests first, inspect live UI via Copilot **Browser Control**, then generate & execute repeatable **Playwright** E2E UI tests. | `\app\test.ps1` passes 100% of unit tests; Browser Control clicks & verifies live LCD math; `npx playwright test` passes all UI & calculation accuracy specs. |

---

## 180-Minute Workshop Agenda (Presentation-First Delivery)

Every minute is accounted for (`5 + 45 + 25 + 45 + 10 + 45 + 5 = 180 minutes`), with a 5-minute instructor recap built inside each lab block:

| Time | Duration | Block | Focus |
| :--- | :---: | :--- | :--- |
| `0:00 – 0:05` | **5 min** | **Welcome & Preflight** | Verify JDK 21+, Node.js 20+, VS Code Workspace Trust, and tour finished `\sampleapp` |
| `0:05 – 0:50` | **45 min** | **Continuous Presentation & Live Demo** | Copilot mental model: Ask vs Plan vs Agent, Copilot Harness, Copilot Fusion routing, `.github/copilot-instructions.md`, Zero-Dependency Java architecture, and Unit + Browser/Playwright verification |
| `0:50 – 1:15` | **25 min** | **[Lab 1](./labs/lab-01-setup-and-instructions.md)** *(20m work + 5m recap)* | Set Agent mode, Copilot harness, & Fusion model; author & verify `.github/copilot-instructions.md` |
| `1:15 – 2:00` | **45 min** | **[Lab 2](./labs/lab-02-build-vintage-calculator.md)** *(40m work + 5m recap)* | Prompt Copilot to build the vintage 70s/80s/90s solar scientific calculator in `\app` & add custom controls |
| `2:00 – 2:10` | **10 min** | **Break** | Stretch break & catch-up checkpoint support |
| `2:10 – 2:55` | **45 min** | **[Lab 3](./labs/lab-03-unit-and-ui-testing.md)** *(40m work + 5m recap)* | Build & run comprehensive Java unit tests first, then UI & accuracy tests via Browser Control & Playwright |
| `2:55 – 3:00` | **5 min** | **Close & Next Steps** | Review key habits, clean up running servers, and share take-home challenges |

---

## Audience Entry Points & Media Artifacts

| Audience | Markdown Guide | Editable PowerPoint Deck | Narrated 1080p Video & Script |
| :--- | :--- | :--- | :--- |
| **Main Lesson / Concepts** | [`README.md`](./README.md) & [`docs/reflection-and-architecture.md`](./docs/reflection-and-architecture.md) | [`deck/Fundamentals-Copilot-Workshop.pptx`](./deck/Fundamentals-Copilot-Workshop.pptx) | [`video/Fundamentals-Copilot-Explainer.mp4`](./video/Fundamentals-Copilot-Explainer.mp4) • [`script-main.md`](./video/script-main.md) |
| **Student** | [`STUDENT.md`](./STUDENT.md) & [`labs/`](./labs/) | [`deck/Student-Guide.pptx`](./deck/Student-Guide.pptx) | [`video/Student-Guide.mp4`](./video/Student-Guide.mp4) • [`script-student.md`](./video/script-student.md) |
| **Instructor** | [`INSTRUCTOR.md`](./INSTRUCTOR.md) & [`solutions/`](./solutions/) | [`deck/Instructor-Guide.pptx`](./deck/Instructor-Guide.pptx) | [`video/Instructor-Guide.mp4`](./video/Instructor-Guide.mp4) • [`script-instructor.md`](./video/script-instructor.md) |

---

## Verified First-Party Documentation Sources (Verified `2026-12-02`)

All product terminology, UI selectors, and preview/plan labels in this workshop were verified against official VS Code and GitHub documentation on **December 2, 2026**:

- **Agents Quickstart & Built-in Agents (`Ask`, `Plan`, `Agent`, `Inline Chat`):**
  - <https://code.visualstudio.com/docs/agents/quickstart>
  - <https://code.visualstudio.com/docs/agents/reference/ai-features-cheat-sheet>
- **Agent Harnesses (`Session Target = Copilot` vs. deprecated `Local`, `Claude`, `Codex`, `Cloud` *(Experimental)*):**
  - <https://code.visualstudio.com/docs/agents/run/agent-harnesses>
  - <https://code.visualstudio.com/docs/agents/run/move-to-copilot>
- **Copilot Fusion Multi-Model Routing (GA; `Standard` on all plans, `High`/`Max` on Pro+/Max/Business/Enterprise; `Auto` fallback if restricted by org policy):**
  - <https://docs.github.com/en/copilot/concepts/models/copilot-fusion>
  - <https://code.visualstudio.com/docs/agent-customization/automatic-model-selection>
  - <https://code.visualstudio.com/docs/agents/guides/choose-a-model>
- **Permissions & Approvals (`Manual permissions`, `Assisted`, `Allow all`):**
  - <https://code.visualstudio.com/docs/agents/run/approvals>
- **Repository Custom Instructions (`.github/copilot-instructions.md`):**
  - <https://code.visualstudio.com/docs/agent-customization/custom-instructions>
  - <https://docs.github.com/en/copilot/how-tos/copilot-in-your-ide/customize-copilot/configure-custom-instructions/add-repository-instructions-in-your-ide>
- **Integrated Browser Control & Playwright Testing with AI:**
  - <https://code.visualstudio.com/docs/agents/run/browser-tools>
  - <https://code.visualstudio.com/docs/agents/guides/browser-agent-testing-guide>
  - <https://code.visualstudio.com/docs/agents/guides/test-code-with-ai>
