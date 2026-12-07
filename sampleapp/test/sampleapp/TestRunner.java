// AI Generated
package sampleapp;

import java.util.ArrayList;
import java.util.List;

/**
 * Zero-dependency Java unit test runner for sampleapp.
 * Runs all registered test cases, prints deterministic pass/fail counts,
 * and exits with status 1 if any assertion fails.
 */
public class TestRunner {

    @FunctionalInterface
    public interface TestCase {
        void run() throws Exception;
    }

    private record RegisteredTest(String suite, String name, TestCase body) {}

    private static final List<RegisteredTest> TESTS = new ArrayList<>();

    public static void register(String suite, String name, TestCase body) {
        TESTS.add(new RegisteredTest(suite, name, body));
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " | expected: <" + expected + "> but was: <" + actual + ">");
        }
    }

    public static void assertDoubleEquals(double expected, double actual, double delta, String message) {
        if (Double.isNaN(actual) || Math.abs(expected - actual) > delta) {
            throw new AssertionError(message + " | expected: <" + expected + "> (±" + delta + ") but was: <" + actual + ">");
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(message + " | threw wrong exception: " + t.getClass().getName(), t);
        }
        throw new AssertionError(message + " | expected " + expectedType.getSimpleName() + " to be thrown");
    }

    public static void main(String[] args) {
        CalculatorEngineTest.registerAll();
        CalculatorServerTest.registerAll();

        int passed = 0;
        int failed = 0;
        List<String> failures = new ArrayList<>();

        System.out.println("Running SOLAR-CALC FX-85S Zero-Dependency Java Test Suite...");
        System.out.println("------------------------------------------------------------");

        for (RegisteredTest test : TESTS) {
            try {
                test.body().run();
                passed++;
                System.out.printf("  [PASS] %s :: %s%n", test.suite(), test.name());
            } catch (Throwable t) {
                failed++;
                String detail = String.format("  [FAIL] %s :: %s -> %s", test.suite(), test.name(), t.getMessage());
                failures.add(detail);
                System.out.println(detail);
            }
        }

        System.out.println("------------------------------------------------------------");
        System.out.printf("Summary: %d passed, %d failed, %d total%n", passed, failed, TESTS.size());

        if (failed > 0) {
            System.err.println("\nFailures:");
            failures.forEach(System.err::println);
            System.exit(1);
        }
        System.exit(0);
    }
}
