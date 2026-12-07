// AI Generated
import { test, expect } from "@playwright/test";

async function clickKeys(page, ...testIds) {
  for (const id of testIds) {
    await page.getByTestId(id).click();
  }
}

test.describe("SOLAR-CALC Vintage Scientific Calculator — UI & Accuracy Suite", () => {
  test.beforeEach(async ({ page }) => {
    await page.goto("/");
    // Reset solar light to healthy 88% LUX and clear calculator state before each test
    await page.request.post("/api/solar", { data: { level: 88 } });
    await page.request.post("/api/era", { data: { era: "80S" } });
    await page.reload();
    await page.getByTestId("key-ac").click();
    await expect(page.getByTestId("lcd-display")).toHaveText("0");
  });

  test("renders authentic 70s/80s/90s hardware controls, LCD indicators, and 4-cell solar panel", async ({ page }) => {
    await expect(page.getByTestId("calculator-shell")).toBeVisible();
    await expect(page.getByTestId("solar-panel")).toBeVisible();
    await expect(page.locator(".solar-cell")).toHaveCount(4);
    await expect(page.getByTestId("solar-lux")).toHaveText("88% LUX");
    await expect(page.getByTestId("ind-angle")).toHaveText("DEG");
    await expect(page.getByTestId("ind-solar")).toHaveClass(/active/);
  });

  test("evaluates arithmetic, PEMDAS parentheses, and IEEE-754 decimal precision accurately", async ({ page }) => {
    // 0.1 + 0.2 = 0.3 (clean BigDecimal rounding, no floating-point noise)
    await clickKeys(page, "key-0", "key-dot", "key-1", "key-add", "key-0", "key-dot", "key-2", "key-equals");
    await expect(page.getByTestId("lcd-display")).toHaveText("0.3");

    // (15 + 25) * 3 / 4 = 30
    await clickKeys(
      page,
      "key-ac",
      "key-open-paren",
      "key-1",
      "key-5",
      "key-add",
      "key-2",
      "key-5",
      "key-close-paren",
      "key-mul",
      "key-3",
      "key-div",
      "key-4",
      "key-equals"
    );
    await expect(page.getByTestId("lcd-display")).toHaveText("30");
  });

  test("verifies scientific functions, 2nd shift layer, and DRG angle modes", async ({ page }) => {
    // sin(30) + sqrt(144) = 12.5 in DEG
    await clickKeys(
      page,
      "key-sin",
      "key-3",
      "key-0",
      "key-close-paren",
      "key-add",
      "key-sqrt",
      "key-1",
      "key-4",
      "key-4",
      "key-equals"
    );
    await expect(page.getByTestId("lcd-display")).toHaveText("12.5");

    // Shifted factorial: 5 -> 2nd -> 1/x (n!) = 120
    await clickKeys(page, "key-ac", "key-5", "key-2nd", "key-inv");
    await expect(page.getByTestId("lcd-display")).toHaveText("120");

    // Switch DRG from DEG -> RAD and compute cos(pi) = -1
    await clickKeys(page, "key-ac", "key-drg");
    await expect(page.getByTestId("ind-angle")).toHaveText("RAD");
    await clickKeys(page, "key-cos", "key-pi", "key-equals");
    await expect(page.getByTestId("lcd-display")).toHaveText("-1");
  });

  test("supports memory registers (M+, MR, MC) and thermal paper history tape", async ({ page }) => {
    await clickKeys(page, "key-6", "key-mul", "key-7", "key-equals");
    await expect(page.getByTestId("lcd-display")).toHaveText("42");

    await clickKeys(page, "key-mplus");
    await expect(page.getByTestId("ind-mem")).toHaveClass(/active/);

    await clickKeys(page, "key-ac", "key-mr", "key-add", "key-8", "key-equals");
    await expect(page.getByTestId("lcd-display")).toHaveText("50");

    // Open thermal history tape and verify calculation log
    await page.getByTestId("btn-tape").click();
    await expect(page.getByTestId("history-tape")).toBeVisible();
    await expect(page.getByTestId("tape-list")).toContainText("50");

    await clickKeys(page, "key-mc");
    await expect(page.getByTestId("ind-mem")).not.toHaveClass(/active/);
  });

  test("displays clear error indicator on division by zero and recovers cleanly on AC", async ({ page }) => {
    await clickKeys(page, "key-9", "key-div", "key-0", "key-equals");
    await expect(page.getByTestId("lcd-display")).toHaveText("DIV BY 0 ERR");
    await expect(page.getByTestId("ind-err")).toHaveClass(/active/);

    await clickKeys(page, "key-ac");
    await expect(page.getByTestId("lcd-display")).toHaveText("0");
    await expect(page.getByTestId("ind-err")).not.toHaveClass(/active/);
  });

  test("simulates covering the photovoltaic solar cell (brownout < 10% LUX and recovery)", async ({ page }) => {
    await clickKeys(page, "key-8", "key-8");
    await expect(page.getByTestId("lcd-display")).toHaveText("88");

    // Cover solar cell with thumb (< 10% LUX)
    await page.getByTestId("btn-cover-solar").click();
    await expect(page.getByTestId("lcd-expression")).toContainText("LOW LIGHT");
    await expect(page.getByTestId("lcd-display")).toHaveText("");

    // Key press during brownout should be ignored
    await page.getByTestId("key-5").click();

    // Uncover solar cell and confirm 88 returns intact
    await page.getByTestId("btn-cover-solar").click();
    await expect(page.getByTestId("lcd-display")).toHaveText("88");
  });

  test("switches 70s/80s/90s hardware eras and handles physical keyboard input", async ({ page }) => {
    await page.getByTestId("era-70s").click();
    await expect(page.locator("body")).toHaveAttribute("data-era", "ERA_70S");

    await page.getByTestId("era-90s").click();
    await expect(page.locator("body")).toHaveAttribute("data-era", "ERA_90S");

    await page.keyboard.type("7*8");
    await page.keyboard.press("Enter");
    await expect(page.getByTestId("lcd-display")).toHaveText("56");
  });
});
