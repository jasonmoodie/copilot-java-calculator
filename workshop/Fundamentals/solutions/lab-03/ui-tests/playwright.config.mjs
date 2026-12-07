// AI Generated
import { defineConfig } from "@playwright/test";
import { existsSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const port = Number(process.env.CALC_TEST_PORT || 18080);
const isWindows = process.platform === "win32";

// Auto-resolve target app directory:
// 1. Explicit CALC_APP_DIR env var
// 2. Parent folder when installed at <repo>/app/ui-tests
// 3. Repository /sampleapp when executed directly from workshop/Fundamentals/solutions/lab-03/ui-tests
const candidateParent = resolve(here, "..");
const candidateSample = resolve(here, "..", "..", "..", "..", "..", "sampleapp");
const appDir = process.env.CALC_APP_DIR
  ? resolve(process.env.CALC_APP_DIR)
  : existsSync(resolve(candidateParent, isWindows ? "run.ps1" : "run.sh"))
    ? candidateParent
    : candidateSample;

const startCmd = isWindows
  ? `powershell -ExecutionPolicy Bypass -File "${resolve(appDir, "run.ps1")}" --headless --port ${port}`
  : `"${resolve(appDir, "run.sh")}" --headless --port ${port}`;

// Use pre-installed Microsoft Edge on Windows unless PLAYWRIGHT_CHANNEL overrides it,
// avoiding multi-hundred-MB browser downloads in classroom Wi-Fi environments.
const edgeInstalled =
  isWindows &&
  (existsSync("C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe") ||
    existsSync("C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe"));

const channel = process.env.PLAYWRIGHT_CHANNEL ?? (edgeInstalled ? "msedge" : undefined);

export default defineConfig({
  testDir: "./tests",
  timeout: 30_000,
  expect: {
    timeout: 5_000,
  },
  fullyParallel: false,
  workers: 1,
  reporter: "list",
  use: {
    baseURL: `http://127.0.0.1:${port}`,
    headless: true,
    ...(channel ? { channel } : {}),
  },
  webServer: {
    command: startCmd,
    url: `http://127.0.0.1:${port}/api/health`,
    reuseExistingServer: false,
    timeout: 30_000,
  },
});
