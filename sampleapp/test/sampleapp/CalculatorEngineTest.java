// AI Generated
package sampleapp;

import static sampleapp.TestRunner.*;

/**
 * Comprehensive unit tests for CalculatorEngine:
 * arithmetic precedence, decimal precision, trig across DEG/RAD/GRAD,
 * shifted 2nd functions, logarithms, roots/powers, factorials, memory registers,
 * algebraic vs postfix key sequences, error states, and solar panel brownout.
 */
public class CalculatorEngineTest {

    public static void registerAll() {
        String suite = "CalculatorEngineTest";

        register(suite, "basicArithmeticAndDecimalPrecision", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            pressSequence(calc, "0", ".", "1", "+", "0", ".", "2", "=");
            assertEquals("0.3", calc.getSnapshot().display(), "0.1 + 0.2 should avoid IEEE-754 noise");

            pressSequence(calc, "AC", "2", "+", "3", "*", "4", "=");
            assertEquals("14", calc.getSnapshot().display(), "Operator precedence 2 + 3 * 4");

            pressSequence(calc, "AC", "(", "2", "+", "3", ")", "*", "4", "=");
            assertEquals("20", calc.getSnapshot().display(), "Parentheses override precedence");
        });

        register(suite, "trigonometryDegRadGradAndExactZeroes", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            // Algebraic prefix entry: sin -> 30 -> =
            pressSequence(calc, "SIN", "3", "0", "=");
            assertEquals("0.5", calc.getSnapshot().display(), "sin(30 DEG) via prefix entry");

            // Classic 80s postfix entry: 60 -> cos
            pressSequence(calc, "AC", "6", "0", "COS");
            assertEquals("0.5", calc.getSnapshot().display(), "cos(60 DEG) via postfix entry");

            // Exact zero snapping at 180 deg and 90 deg
            assertDoubleEquals(0.0, calc.evaluateExpression("sin(180)"), 1e-12, "sin(180 DEG) == 0");
            assertDoubleEquals(0.0, calc.evaluateExpression("cos(90)"), 1e-12, "cos(90 DEG) == 0");
            assertThrows(ArithmeticException.class, () -> calc.evaluateExpression("tan(90)"), "tan(90 DEG) must throw");

            // Switch DRG -> RAD -> GRAD
            calc.pressKey("DRG");
            assertEquals(CalculatorEngine.AngleMode.RAD, calc.getSnapshot().angleMode(), "First DRG switches to RAD");
            assertDoubleEquals(1.0, calc.evaluateExpression("sin(pi / 2)"), 1e-11, "sin(pi/2 RAD) == 1");

            calc.pressKey("DRG");
            assertEquals(CalculatorEngine.AngleMode.GRAD, calc.getSnapshot().angleMode(), "Second DRG switches to GRAD");
            assertDoubleEquals(1.0, calc.evaluateExpression("sin(100)"), 1e-11, "sin(100 GRAD) == 1");
        });

        register(suite, "secondShiftFunctionsAndInverseTrig", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            // 2nd + SIN -> ASIN(0.5) = 30 DEG
            pressSequence(calc, "2ND", "SIN", "0", ".", "5", "=");
            assertEquals("30", calc.getSnapshot().display(), "asin(0.5) in DEG == 30");

            // 2nd + LOG -> 10^3 = 1000
            pressSequence(calc, "AC", "3", "2ND", "LOG");
            assertEquals("1000", calc.getSnapshot().display(), "10^3 == 1000");

            // 2nd + INV -> 5! = 120
            pressSequence(calc, "AC", "5", "2ND", "INV");
            assertEquals("120", calc.getSnapshot().display(), "5! == 120");

            // 2nd + SQRT -> cbrt(27) = 3
            pressSequence(calc, "AC", "2", "7", "2ND", "SQRT");
            assertEquals("3", calc.getSnapshot().display(), "cbrt(27) == 3");

            // 2nd + POW -> 4th root of 81 = 3
            pressSequence(calc, "AC", "8", "1", "2ND", "POW", "4", "=");
            assertEquals("3", calc.getSnapshot().display(), "81 yroot 4 == 3");
        });

        register(suite, "logarithmsPowersRootsAndConstants", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            pressSequence(calc, "LOG", "1", "0", "0", "0", "0", "=");
            assertEquals("4", calc.getSnapshot().display(), "log10(10000) == 4");

            // ln(e) == 1 using 2nd + PI -> e
            pressSequence(calc, "AC", "LN", "2ND", "PI", "=");
            assertEquals("1", calc.getSnapshot().display(), "ln(e) == 1");

            // 2^10 = 1024
            pressSequence(calc, "AC", "2", "POW", "1", "0", "=");
            assertEquals("1024", calc.getSnapshot().display(), "2^10 == 1024");

            // Scientific notation mode (F-E)
            calc.pressKey("SCI");
            assertEquals("1.024E+03", calc.getSnapshot().display(), "1024 in SCI mode");
        });

        register(suite, "memoryRegistersAndAnsChaining", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            pressSequence(calc, "1", "2", "*", "3", "=");
            assertEquals("36", calc.getSnapshot().display(), "12 * 3 == 36");

            calc.pressKey("M+");
            assertTrue(calc.getSnapshot().memoryActive(), "M annunciator active after M+");

            pressSequence(calc, "AC", "1", "0", "M-");
            assertDoubleEquals(26.0, calc.getSnapshot().memoryValue(), 1e-9, "36 - 10 == 26 in memory");

            pressSequence(calc, "AC", "MR", "+", "4", "=");
            assertEquals("30", calc.getSnapshot().display(), "MR(26) + 4 == 30");

            // ANS register holds 30
            pressSequence(calc, "AC", "ANS", "/", "6", "=");
            assertEquals("5", calc.getSnapshot().display(), "ANS(30) / 6 == 5");

            calc.pressKey("MC");
            assertTrue(!calc.getSnapshot().memoryActive(), "Memory cleared after MC");
        });

        register(suite, "percentageSignToggleAndBackspace", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            // 200 + 15% = 230
            pressSequence(calc, "2", "0", "0", "+", "1", "5", "%", "=");
            assertEquals("230", calc.getSnapshot().display(), "200 + 15% == 230");

            pressSequence(calc, "AC", "4", "2", "5", "DEL", "+/-");
            assertEquals("-42", calc.getSnapshot().display(), "425 -> DEL -> +/- == -42");
        });

        register(suite, "errorHandlingAndRecovery", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            pressSequence(calc, "9", "/", "0", "=");
            assertTrue(calc.getSnapshot().error(), "Division by zero sets error flag");
            assertEquals("DIV BY 0 ERR", calc.getSnapshot().display(), "Division by zero message");

            // Typing a new digit or pressing AC recovers cleanly
            pressSequence(calc, "7", "+", "8", "=");
            assertTrue(!calc.getSnapshot().error(), "Error cleared on fresh calculation");
            assertEquals("15", calc.getSnapshot().display(), "7 + 8 == 15");

            // Negative square root domain error
            pressSequence(calc, "AC", "9", "+/-", "SQRT");
            assertTrue(calc.getSnapshot().error(), "sqrt(-9) sets error flag");
            assertEquals("MATH ERR", calc.getSnapshot().display(), "sqrt(-9) displays MATH ERR");
        });

        register(suite, "solarPanelLuxAndBrownoutBehavior", () -> {
            CalculatorEngine calc = new CalculatorEngine();
            pressSequence(calc, "8", "8");
            assertEquals("88", calc.getSnapshot().display(), "Initial display 88");

            // Cover solar cell completely (< 10% lux)
            CalculatorEngine.Snapshot dark = calc.setSolarLevel(4);
            assertTrue(dark.lowPower(), "4% lux triggers lowPower brownout");
            assertEquals("", dark.display(), "LCD blanks during brownout");

            // Key presses are ignored while starved of light
            calc.pressKey("5");
            CalculatorEngine.Snapshot restored = calc.setSolarLevel(85);
            assertTrue(!restored.lowPower(), "85% lux restores solar power");
            assertEquals("88", restored.display(), "Display recovers without phantom key press");
        });
    }

    private static void pressSequence(CalculatorEngine engine, String... keys) {
        for (String key : keys) {
            engine.pressKey(key);
        }
    }
}
