// AI Generated
package sampleapp;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Pure Java zero-dependency scientific calculator engine modeled after
 * late-1970s, 1980s, and 1990s solar-powered scientific calculators.
 *
 * Supports:
 * - Both algebraic prefix entry (sin -> 30 -> =) and classic postfix unary entry (30 -> sin)
 * - Full PEMDAS expression evaluation with parentheses, powers, roots, factorials, and constants
 * - Angle modes: DEG, RAD, GRAD
 * - Memory register: MC, MR, M+, M-, MS and ANS register
 * - 2nd (SHIFT) secondary function layer and SCI (F-E) notation toggle
 * - Photovoltaic solar cell lux level simulation (brownout below 10% ambient light)
 */
public class CalculatorEngine {

    public enum AngleMode {
        DEG, RAD, GRAD
    }

    public enum EraTheme {
        ERA_70S, ERA_80S, ERA_90S
    }

    public record HistoryEntry(String expression, String result) {}

    public record Snapshot(
            String display,
            String expression,
            AngleMode angleMode,
            boolean secondActive,
            boolean sciNotation,
            boolean memoryActive,
            double memoryValue,
            double ansValue,
            boolean error,
            int solarLevel,
            boolean lowPower,
            EraTheme eraTheme,
            List<HistoryEntry> history
    ) {}

    private static final MathContext DISPLAY_CONTEXT = new MathContext(12, RoundingMode.HALF_UP);
    private static final int MAX_INPUT_DIGITS = 12;
    private static final int MAX_HISTORY = 25;
    private static final int SOLAR_BROWNOUT_THRESHOLD = 10;

    private String currentInput = "0";
    private final StringBuilder expressionBuffer = new StringBuilder();
    private boolean enteringNumber = false;
    private boolean hasResult = false;
    private boolean errorState = false;
    private String errorMessage = "";

    private AngleMode angleMode = AngleMode.DEG;
    private EraTheme eraTheme = EraTheme.ERA_80S;
    private boolean secondActive = false;
    private boolean sciNotation = false;
    private double memoryRegister = 0.0;
    private double ansRegister = 0.0;
    private int solarLevel = 88;
    private final List<HistoryEntry> history = new ArrayList<>();

    public synchronized Snapshot getSnapshot() {
        boolean lowPower = solarLevel < SOLAR_BROWNOUT_THRESHOLD;
        String shownDisplay;
        String shownExpr;
        if (lowPower) {
            shownDisplay = "";
            shownExpr = "LOW LIGHT - UNCOVER SOLAR CELL";
        } else if (errorState) {
            shownDisplay = errorMessage;
            shownExpr = expressionBuffer.toString();
        } else {
            shownDisplay = formatCurrentDisplay();
            if (hasResult) {
                shownExpr = expressionBuffer.toString();
            } else if (enteringNumber && !expressionBuffer.isEmpty()) {
                shownExpr = expressionBuffer + currentInput;
            } else {
                shownExpr = expressionBuffer.toString();
            }
        }
        return new Snapshot(
                shownDisplay,
                shownExpr.trim(),
                angleMode,
                secondActive,
                sciNotation,
                Math.abs(memoryRegister) > 1e-15,
                memoryRegister,
                ansRegister,
                errorState,
                solarLevel,
                lowPower,
                eraTheme,
                Collections.unmodifiableList(new ArrayList<>(history))
        );
    }

    public synchronized Snapshot setSolarLevel(int level) {
        this.solarLevel = Math.max(0, Math.min(100, level));
        return getSnapshot();
    }

    public synchronized int getSolarLevel() {
        return solarLevel;
    }

    public synchronized AngleMode getAngleMode() {
        return angleMode;
    }

    public synchronized void setAngleMode(AngleMode mode) {
        if (mode != null) {
            this.angleMode = mode;
        }
    }

    public synchronized Snapshot setEraTheme(String era) {
        if (era != null) {
            String norm = era.trim().toUpperCase(Locale.ROOT);
            switch (norm) {
                case "70S", "ERA_70S", "1970S" -> this.eraTheme = EraTheme.ERA_70S;
                case "90S", "ERA_90S", "1990S" -> this.eraTheme = EraTheme.ERA_90S;
                default -> this.eraTheme = EraTheme.ERA_80S;
            }
        }
        return getSnapshot();
    }

    /**
     * Processes a calculator button press and returns the updated state snapshot.
     */
    public synchronized Snapshot pressKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return getSnapshot();
        }
        String key = rawKey.trim();

        if (solarLevel < SOLAR_BROWNOUT_THRESHOLD) {
            return getSnapshot();
        }

        if ("AC".equalsIgnoreCase(key) || "ON".equalsIgnoreCase(key)) {
            clearAll();
            return getSnapshot();
        }

        if ("C".equalsIgnoreCase(key) || "CE".equalsIgnoreCase(key)) {
            clearEntry();
            return getSnapshot();
        }

        if (errorState) {
            // Require AC or C to clear error, unless user starts typing a brand-new digit
            if (isDigitKey(key)) {
                clearAll();
            } else {
                return getSnapshot();
            }
        }

        String upper = key.toUpperCase(Locale.ROOT);

        // Mode & modifier keys (do not consume 2nd unless mapped)
        switch (upper) {
            case "2ND", "SHIFT" -> {
                secondActive = !secondActive;
                return getSnapshot();
            }
            case "DRG" -> {
                angleMode = switch (angleMode) {
                    case DEG -> AngleMode.RAD;
                    case RAD -> AngleMode.GRAD;
                    case GRAD -> AngleMode.DEG;
                };
                secondActive = false;
                return getSnapshot();
            }
            case "DEG" -> {
                angleMode = AngleMode.DEG;
                return getSnapshot();
            }
            case "RAD" -> {
                angleMode = AngleMode.RAD;
                return getSnapshot();
            }
            case "GRAD" -> {
                angleMode = AngleMode.GRAD;
                return getSnapshot();
            }
            case "SCI", "FE", "F-E" -> {
                sciNotation = !sciNotation;
                secondActive = false;
                return getSnapshot();
            }
            case "ERA" -> {
                eraTheme = switch (eraTheme) {
                    case ERA_70S -> EraTheme.ERA_80S;
                    case ERA_80S -> EraTheme.ERA_90S;
                    case ERA_90S -> EraTheme.ERA_70S;
                };
                return getSnapshot();
            }
            case "MC" -> {
                memoryRegister = 0.0;
                secondActive = false;
                return getSnapshot();
            }
            case "MR" -> {
                recallValue(memoryRegister);
                secondActive = false;
                return getSnapshot();
            }
            case "MS" -> {
                memoryRegister = parseCurrentDisplayedNumber();
                enteringNumber = false;
                secondActive = false;
                return getSnapshot();
            }
            case "M+" -> {
                memoryRegister += parseCurrentDisplayedNumber();
                enteringNumber = false;
                secondActive = false;
                return getSnapshot();
            }
            case "M-" -> {
                memoryRegister -= parseCurrentDisplayedNumber();
                enteringNumber = false;
                secondActive = false;
                return getSnapshot();
            }
            case "ANS" -> {
                recallValue(ansRegister);
                secondActive = false;
                return getSnapshot();
            }
            case "BACKSPACE", "DEL", "BS" -> {
                handleBackspace();
                secondActive = false;
                return getSnapshot();
            }
            default -> {
                // continue
            }
        }

        // Resolve 2nd-shifted primary keys if 2nd is active
        String effectiveKey = resolveShiftedKey(upper, secondActive);
        secondActive = false;

        try {
            if (isDigitKey(effectiveKey)) {
                appendDigit(effectiveKey);
            } else if (".".equals(effectiveKey) || "DOT".equals(effectiveKey)) {
                appendDecimalPoint();
            } else if ("EXP".equals(effectiveKey) || "EE".equals(effectiveKey)) {
                appendExponentIndicator();
            } else if ("+/-".equals(effectiveKey) || "NEG".equals(effectiveKey)) {
                toggleSign();
            } else if ("(".equals(effectiveKey)) {
                handleOpenParen();
            } else if (")".equals(effectiveKey)) {
                handleCloseParen();
            } else if ("PI".equals(effectiveKey) || "Π".equals(effectiveKey)) {
                insertConstant("π", Math.PI);
            } else if ("E".equals(effectiveKey)) {
                insertConstant("e", Math.E);
            } else if (isBinaryOperator(effectiveKey)) {
                handleBinaryOperator(effectiveKey);
            } else if ("%".equals(effectiveKey) || "PCT".equals(effectiveKey)) {
                handlePercent();
            } else if (isUnaryFunction(effectiveKey)) {
                handleUnaryFunction(effectiveKey);
            } else if ("=".equals(effectiveKey) || "EQUALS".equals(effectiveKey) || "ENTER".equals(effectiveKey)) {
                handleEquals();
            }
        } catch (ArithmeticException | IllegalArgumentException ex) {
            triggerError(ex.getMessage());
        }

        return getSnapshot();
    }

    /**
     * Evaluates an arbitrary mathematical expression using the engine's current angle mode
     * and ANS register, updating ANS and history on success.
     */
    public synchronized double evaluateExpression(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Empty expression");
        }
        String balanced = autoCloseParentheses(expression.trim());
        Parser parser = new Parser(balanced, angleMode, ansRegister);
        double value = parser.parse();
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new ArithmeticException("MATH ERR");
        }
        return normalizeNumericNoise(value);
    }

    public synchronized String formatNumber(double value) {
        return formatValue(value, this.sciNotation);
    }

    public static String formatValue(double value, boolean forceSci) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "MATH ERR";
        }
        double clean = normalizeNumericNoise(value);
        if (clean == 0.0) {
            return forceSci ? "0E+00" : "0";
        }
        BigDecimal bd = BigDecimal.valueOf(clean).round(DISPLAY_CONTEXT).stripTrailingZeros();
        double abs = Math.abs(bd.doubleValue());
        if (forceSci || abs >= 1e12 || (abs > 0 && abs < 1e-9)) {
            String formatted = String.format(Locale.US, "%.8E", bd.doubleValue());
            // Trim trailing zeros in mantissa before 'E'
            int eIdx = formatted.indexOf('E');
            String mantissa = formatted.substring(0, eIdx).replaceAll("0+$", "").replaceAll("\\.$", "");
            String exponent = formatted.substring(eIdx);
            return mantissa + exponent;
        }
        return bd.toPlainString();
    }

    private String formatCurrentDisplay() {
        if (enteringNumber) {
            return currentInput;
        }
        try {
            double val = Double.parseDouble(currentInput);
            return formatValue(val, sciNotation);
        } catch (NumberFormatException ex) {
            return currentInput;
        }
    }

    private void clearAll() {
        currentInput = "0";
        expressionBuffer.setLength(0);
        enteringNumber = false;
        hasResult = false;
        errorState = false;
        errorMessage = "";
        secondActive = false;
    }

    private void clearEntry() {
        if (errorState) {
            clearAll();
            return;
        }
        if (hasResult) {
            clearAll();
            return;
        }
        currentInput = "0";
        enteringNumber = false;
        secondActive = false;
    }

    private void triggerError(String reason) {
        errorState = true;
        if (reason != null && reason.toUpperCase(Locale.ROOT).contains("DIV")) {
            errorMessage = "DIV BY 0 ERR";
        } else if (reason != null && reason.toUpperCase(Locale.ROOT).contains("OVERFLOW")) {
            errorMessage = "OVERFLOW ERR";
        } else {
            errorMessage = "MATH ERR";
        }
        enteringNumber = false;
        hasResult = false;
    }

    private static boolean isDigitKey(String k) {
        return k.length() == 1 && k.charAt(0) >= '0' && k.charAt(0) <= '9';
    }

    private static String resolveShiftedKey(String upperKey, boolean shifted) {
        if (!shifted) {
            return upperKey;
        }
        return switch (upperKey) {
            case "SIN" -> "ASIN";
            case "COS" -> "ACOS";
            case "TAN" -> "ATAN";
            case "LN" -> "EXP_FN";
            case "LOG" -> "POW10";
            case "SQRT", "√" -> "CBRT";
            case "SQ", "X2", "X^2" -> "CUBE";
            case "INV", "1/X" -> "FACT";
            case "POW", "X^Y", "^" -> "YROOT";
            case "PI", "Π" -> "E";
            default -> upperKey;
        };
    }

    private static boolean isBinaryOperator(String k) {
        return switch (k) {
            case "+", "-", "*", "×", "X", "/", "÷", "^", "POW", "X^Y", "YROOT" -> true;
            default -> false;
        };
    }

    private static boolean isUnaryFunction(String k) {
        return switch (k) {
            case "SIN", "COS", "TAN", "ASIN", "ACOS", "ATAN",
                 "SINH", "COSH", "TANH",
                 "LN", "LOG", "EXP_FN", "POW10",
                 "SQRT", "√", "CBRT", "SQ", "X2", "X^2", "CUBE", "X3", "X^3",
                 "INV", "1/X", "FACT", "N!", "!", "ABS" -> true;
            default -> false;
        };
    }

    private void appendDigit(String digit) {
        if (hasResult) {
            expressionBuffer.setLength(0);
            hasResult = false;
            currentInput = digit;
            enteringNumber = true;
            return;
        }
        if (!enteringNumber) {
            currentInput = digit;
            enteringNumber = true;
            return;
        }
        if (countDigits(currentInput) >= MAX_INPUT_DIGITS) {
            return;
        }
        if ("0".equals(currentInput)) {
            currentInput = digit;
        } else if ("-0".equals(currentInput)) {
            currentInput = "-" + digit;
        } else {
            currentInput = currentInput + digit;
        }
    }

    private void appendDecimalPoint() {
        if (hasResult) {
            expressionBuffer.setLength(0);
            hasResult = false;
            currentInput = "0.";
            enteringNumber = true;
            return;
        }
        if (!enteringNumber) {
            currentInput = "0.";
            enteringNumber = true;
            return;
        }
        if (currentInput.contains("E") || currentInput.contains("e")) {
            return;
        }
        if (!currentInput.contains(".")) {
            currentInput = currentInput + ".";
        }
    }

    private void appendExponentIndicator() {
        if (hasResult) {
            String base = formatValue(parseCurrentDisplayedNumber(), false);
            expressionBuffer.setLength(0);
            hasResult = false;
            currentInput = base + "E";
            enteringNumber = true;
            return;
        }
        if (!enteringNumber) {
            currentInput = "1E";
            enteringNumber = true;
            return;
        }
        if (!currentInput.contains("E") && !currentInput.contains("e")) {
            if (currentInput.endsWith(".")) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
            }
            currentInput = currentInput + "E";
        }
    }

    private void toggleSign() {
        if (hasResult) {
            double val = -parseCurrentDisplayedNumber();
            ansRegister = val;
            currentInput = formatValue(val, false);
            expressionBuffer.setLength(0);
            expressionBuffer.append(currentInput);
            hasResult = true;
            return;
        }
        if (enteringNumber && (currentInput.endsWith("E") || currentInput.contains("E-") || currentInput.contains("E+"))) {
            int ePos = currentInput.indexOf('E');
            String prefix = currentInput.substring(0, ePos + 1);
            String expPart = currentInput.substring(ePos + 1);
            if (expPart.startsWith("-")) {
                currentInput = prefix + expPart.substring(1);
            } else if (expPart.startsWith("+")) {
                currentInput = prefix + "-" + expPart.substring(1);
            } else {
                currentInput = prefix + "-" + expPart;
            }
            return;
        }
        if (!enteringNumber) {
            double v = parseCurrentDisplayedNumber();
            if (v != 0.0) {
                currentInput = formatValue(-v, false);
                enteringNumber = true;
            } else {
                currentInput = "-0";
                enteringNumber = true;
            }
            return;
        }
        if (currentInput.startsWith("-")) {
            currentInput = currentInput.substring(1);
        } else {
            currentInput = "-" + currentInput;
        }
    }

    private void handleBackspace() {
        if (hasResult) {
            expressionBuffer.setLength(0);
            hasResult = false;
            return;
        }
        if (enteringNumber) {
            if (currentInput.length() <= 1 || (currentInput.length() == 2 && currentInput.startsWith("-"))) {
                currentInput = "0";
                enteringNumber = false;
            } else {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
            }
        } else if (!expressionBuffer.isEmpty()) {
            // Trim trailing token/operator from expression buffer
            String trimmed = expressionBuffer.toString().stripTrailing();
            if (!trimmed.isEmpty()) {
                expressionBuffer.setLength(0);
                expressionBuffer.append(trimmed, 0, trimmed.length() - 1);
            }
        }
    }

    private void recallValue(double val) {
        if (hasResult) {
            expressionBuffer.setLength(0);
            hasResult = false;
        }
        currentInput = formatValue(val, false);
        enteringNumber = true;
    }

    private void insertConstant(String symbol, double value) {
        if (hasResult) {
            expressionBuffer.setLength(0);
            hasResult = false;
        }
        if (enteringNumber) {
            // Implicit multiplication: e.g. typing 2 then pi -> "2 * " then currentInput = pi
            expressionBuffer.append(sanitizePendingNumber(currentInput)).append(" * ");
        } else if (endsWithClosedGroup(expressionBuffer)) {
            expressionBuffer.append(" * ");
        }
        currentInput = formatValue(value, false);
        enteringNumber = true;
    }

    private void handleOpenParen() {
        if (hasResult) {
            expressionBuffer.setLength(0);
            hasResult = false;
        }
        if (enteringNumber) {
            expressionBuffer.append(sanitizePendingNumber(currentInput)).append(" * (");
            currentInput = "0";
            enteringNumber = false;
        } else if (endsWithClosedGroup(expressionBuffer)) {
            expressionBuffer.append(" * (");
        } else {
            expressionBuffer.append("(");
        }
    }

    private void handleCloseParen() {
        if (countUnclosedParens(expressionBuffer.toString()) <= 0) {
            return;
        }
        if (enteringNumber) {
            expressionBuffer.append(sanitizePendingNumber(currentInput)).append(")");
            enteringNumber = false;
        } else if (endsWithClosedGroup(expressionBuffer)) {
            expressionBuffer.append(")");
        } else {
            expressionBuffer.append(sanitizePendingNumber(currentInput)).append(")");
        }
        // Preview value inside closed group if balanced or evaluable
        try {
            double preview = evaluateExpression(expressionBuffer.toString());
            currentInput = formatValue(preview, false);
        } catch (RuntimeException ignored) {
            // Leave currentInput unchanged if outer operators still pending
        }
    }

    private void handleBinaryOperator(String opKey) {
        String canonicalOp = switch (opKey) {
            case "*", "×", "X" -> " * ";
            case "/", "÷" -> " / ";
            case "^", "POW", "X^Y" -> " ^ ";
            case "YROOT" -> " yroot ";
            case "-" -> " - ";
            default -> " + ";
        };

        if (hasResult) {
            String base = formatValue(parseCurrentDisplayedNumber(), false);
            expressionBuffer.setLength(0);
            expressionBuffer.append(base).append(canonicalOp);
            hasResult = false;
            enteringNumber = false;
            return;
        }

        if (enteringNumber) {
            expressionBuffer.append(sanitizePendingNumber(currentInput)).append(canonicalOp);
            enteringNumber = false;
        } else if (endsWithClosedGroup(expressionBuffer)) {
            expressionBuffer.append(canonicalOp);
        } else if (expressionBuffer.isEmpty()) {
            expressionBuffer.append(sanitizePendingNumber(currentInput)).append(canonicalOp);
        } else {
            // Replace trailing binary operator if user changes mind (+ then -)
            String existing = expressionBuffer.toString();
            String replaced = existing.replaceFirst("\\s*(\\+|-|\\*|/|\\^|yroot)\\s*$", "");
            if (replaced.endsWith("(")) {
                if (" - ".equals(canonicalOp)) {
                    currentInput = "-0";
                    enteringNumber = true;
                }
                return;
            }
            expressionBuffer.setLength(0);
            expressionBuffer.append(replaced).append(canonicalOp);
        }
    }

    private void handlePercent() {
        double current = parseCurrentDisplayedNumber();
        String expr = expressionBuffer.toString().trim();
        if (expr.isEmpty() || hasResult) {
            double result = normalizeNumericNoise(current / 100.0);
            String label = formatValue(current, false) + "% =";
            commitImmediateResult(label, result);
            return;
        }
        // Classic pocket calculator behavior: A + B% = A + (A * B / 100), A * B% = A * (B / 100)
        if (expr.endsWith("+") || expr.endsWith("-")) {
            String baseExpr = expr.substring(0, expr.length() - 1).trim();
            double baseVal = evaluateExpression(baseExpr);
            double pctPortion = normalizeNumericNoise(baseVal * (current / 100.0));
            currentInput = formatValue(pctPortion, false);
            enteringNumber = true;
        } else {
            double pctPortion = normalizeNumericNoise(current / 100.0);
            currentInput = formatValue(pctPortion, false);
            enteringNumber = true;
        }
    }

    private void handleUnaryFunction(String fnKey) {
        String funcName = canonicalFunctionName(fnKey);
        boolean isAlwaysImmediatePostfix = switch (fnKey) {
            case "SQ", "X2", "X^2", "CUBE", "X3", "X^3", "INV", "1/X", "FACT", "N!", "!" -> true;
            default -> false;
        };

        // Case 1: Immediate unary evaluation when a number was just entered or a result is on screen,
        // or when pressing postfix keys like x^2, 1/x, n!
        if (enteringNumber || hasResult || isAlwaysImmediatePostfix) {
            double operand = parseCurrentDisplayedNumber();
            if (expressionBuffer.isEmpty() || hasResult) {
                String singleExpr = funcName + "(" + formatValue(operand, false) + ")";
                double result = evaluateExpression(singleExpr);
                commitImmediateResult(prettyFunctionLabel(fnKey, formatValue(operand, false)) + " =", result);
            } else if (endsWithClosedGroup(expressionBuffer) && !enteringNumber) {
                // Wrap entire closed expression or trailing group
                String wrapped = funcName + "(" + expressionBuffer + ")";
                expressionBuffer.setLength(0);
                expressionBuffer.append(wrapped);
                double preview = evaluateExpression(wrapped);
                currentInput = formatValue(preview, false);
            } else {
                // Mid-expression operand: e.g., "2 + " and user typed "30" then pressed "sin"
                String subExpr = funcName + "(" + sanitizePendingNumber(currentInput) + ")";
                double subVal = evaluateExpression(subExpr);
                currentInput = formatValue(subVal, false);
                enteringNumber = true;
            }
            return;
        }

        // Case 2: Algebraic prefix entry! (e.g., fresh calculator or right after '+' / '(', user presses 'sin' -> '30' -> '=')
        if (endsWithClosedGroup(expressionBuffer)) {
            expressionBuffer.append(" * ");
        }
        expressionBuffer.append(funcName).append("(");
    }

    private void handleEquals() {
        if (hasResult && expressionBuffer.toString().endsWith("=")) {
            return;
        }
        String fullExpr;
        if (enteringNumber) {
            fullExpr = expressionBuffer + sanitizePendingNumber(currentInput);
        } else if (expressionBuffer.isEmpty()) {
            fullExpr = sanitizePendingNumber(currentInput);
        } else if (endsWithClosedGroup(expressionBuffer)) {
            fullExpr = expressionBuffer.toString();
        } else {
            // Trailing operator or open function paren like "sin(" with currentInput "0"
            fullExpr = expressionBuffer + sanitizePendingNumber(currentInput);
        }

        String balanced = autoCloseParentheses(fullExpr.trim());
        double result = evaluateExpression(balanced);
        commitImmediateResult(balanced + " =", result);
    }

    private void commitImmediateResult(String exprWithEquals, double result) {
        this.ansRegister = result;
        this.currentInput = formatValue(result, false);
        this.expressionBuffer.setLength(0);
        this.expressionBuffer.append(exprWithEquals);
        this.enteringNumber = false;
        this.hasResult = true;

        String cleanExpr = exprWithEquals.endsWith("=")
                ? exprWithEquals.substring(0, exprWithEquals.length() - 1).trim()
                : exprWithEquals.trim();
        addHistory(cleanExpr, formatValue(result, sciNotation));
    }

    private void addHistory(String expr, String res) {
        if (history.size() >= MAX_HISTORY) {
            history.remove(0);
        }
        history.add(new HistoryEntry(expr, res));
    }

    private double parseCurrentDisplayedNumber() {
        String s = sanitizePendingNumber(currentInput);
        return Double.parseDouble(s);
    }

    private static String sanitizePendingNumber(String raw) {
        if (raw == null || raw.isBlank() || "-0".equals(raw)) {
            return "0";
        }
        String s = raw.trim();
        if (s.endsWith("E") || s.endsWith("E-") || s.endsWith("E+")) {
            s = s + "0";
        }
        if (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        return s.isEmpty() || "-".equals(s) ? "0" : s;
    }

    private static int countDigits(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    private static boolean endsWithClosedGroup(CharSequence sb) {
        String s = sb.toString().stripTrailing();
        return !s.isEmpty() && s.endsWith(")");
    }

    private static int countUnclosedParens(String s) {
        int depth = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') depth++;
            else if (c == ')') depth = Math.max(0, depth - 1);
        }
        return depth;
    }

    private static String autoCloseParentheses(String expr) {
        int open = countUnclosedParens(expr);
        if (open <= 0) {
            return expr;
        }
        return expr + ")".repeat(open);
    }

    private static String canonicalFunctionName(String fnKey) {
        return switch (fnKey) {
            case "SIN" -> "sin";
            case "COS" -> "cos";
            case "TAN" -> "tan";
            case "ASIN" -> "asin";
            case "ACOS" -> "acos";
            case "ATAN" -> "atan";
            case "SINH" -> "sinh";
            case "COSH" -> "cosh";
            case "TANH" -> "tanh";
            case "LN" -> "ln";
            case "LOG" -> "log";
            case "EXP_FN" -> "exp";
            case "POW10" -> "pow10";
            case "SQRT", "√" -> "sqrt";
            case "CBRT" -> "cbrt";
            case "SQ", "X2", "X^2" -> "sq";
            case "CUBE", "X3", "X^3" -> "cube";
            case "INV", "1/X" -> "inv";
            case "FACT", "N!", "!" -> "fact";
            case "ABS" -> "abs";
            default -> fnKey.toLowerCase(Locale.ROOT);
        };
    }

    private static String prettyFunctionLabel(String fnKey, String arg) {
        return switch (fnKey) {
            case "SQ", "X2", "X^2" -> "(" + arg + ")^2";
            case "CUBE", "X3", "X^3" -> "(" + arg + ")^3";
            case "INV", "1/X" -> "1/(" + arg + ")";
            case "FACT", "N!", "!" -> "(" + arg + ")!";
            case "SQRT", "√" -> "sqrt(" + arg + ")";
            case "CBRT" -> "cbrt(" + arg + ")";
            case "EXP_FN" -> "e^(" + arg + ")";
            case "POW10" -> "10^(" + arg + ")";
            default -> canonicalFunctionName(fnKey) + "(" + arg + ")";
        };
    }

    private static double normalizeNumericNoise(double value) {
        if (Math.abs(value) < 1e-14) {
            return 0.0;
        }
        return value;
    }

    /**
     * Recursive-descent scientific expression parser with zero external dependencies.
     */
    private static final class Parser {
        private final String input;
        private final AngleMode angleMode;
        private final double ansValue;
        private int pos = 0;

        Parser(String input, AngleMode angleMode, double ansValue) {
            this.input = input;
            this.angleMode = angleMode;
            this.ansValue = ansValue;
        }

        double parse() {
            double result = parseAddSub();
            skipWhitespace();
            if (pos < input.length()) {
                throw new IllegalArgumentException("Unexpected token near '" + input.substring(pos) + "'");
            }
            return result;
        }

        private double parseAddSub() {
            double left = parseMulDiv();
            while (true) {
                skipWhitespace();
                if (match('+')) {
                    left += parseMulDiv();
                } else if (match('-')) {
                    left -= parseMulDiv();
                } else if (match('−')) {
                    left -= parseMulDiv();
                } else {
                    return left;
                }
            }
        }

        private double parseMulDiv() {
            double left = parsePower();
            while (true) {
                skipWhitespace();
                if (match('*') || match('×')) {
                    left *= parsePower();
                } else if (match('/') || match('÷')) {
                    double divisor = parsePower();
                    if (Math.abs(divisor) < 1e-15) {
                        throw new ArithmeticException("DIV BY 0");
                    }
                    left /= divisor;
                } else if (startsImplicitMultiplication()) {
                    left *= parsePower();
                } else {
                    return left;
                }
            }
        }

        private boolean startsImplicitMultiplication() {
            if (pos >= input.length()) {
                return false;
            }
            char c = input.charAt(pos);
            if (c == '(' || c == 'π' || c == '√') {
                return true;
            }
            if (Character.isLetter(c)) {
                int saved = pos;
                String ident = readIdentifier().toLowerCase(Locale.ROOT);
                pos = saved;
                return !"yroot".equals(ident);
            }
            return false;
        }

        private double parsePower() {
            double base = parseUnary();
            skipWhitespace();
            if (match('^')) {
                // Right-associative exponentiation: 2^3^2 = 2^(3^2) = 512
                double exponent = parsePower();
                double res = Math.pow(base, exponent);
                if (Double.isNaN(res) || Double.isInfinite(res)) {
                    throw new ArithmeticException("OVERFLOW");
                }
                return res;
            }
            int saved = pos;
            if ( pos < input.length() && Character.isLetter(input.charAt(pos)) ) {
                String word = readIdentifier().toLowerCase(Locale.ROOT);
                if ("yroot".equals(word)) {
                    double degree = parsePower();
                    return evalNthRoot(base, degree);
                }
                pos = saved;
            }
            return base;
        }

        private double parseUnary() {
            skipWhitespace();
            if (match('+')) {
                return parseUnary();
            }
            if (match('-') || match('−')) {
                return -parseUnary();
            }
            if (match('√')) {
                double v = parseUnary();
                if (v < 0) throw new ArithmeticException("MATH ERR");
                return Math.sqrt(v);
            }
            return parsePostfix();
        }

        private double parsePostfix() {
            double val = parsePrimary();
            while (true) {
                skipWhitespace();
                if (match('!')) {
                    val = evalFactorial(val);
                } else if (match('%')) {
                    val = val / 100.0;
                } else {
                    return val;
                }
            }
        }

        private double parsePrimary() {
            skipWhitespace();
            if (pos >= input.length()) {
                throw new IllegalArgumentException("Unexpected end of expression");
            }
            if (match('(')) {
                double inside = parseAddSub();
                skipWhitespace();
                if (!match(')')) {
                    throw new IllegalArgumentException("Missing closing parenthesis");
                }
                return inside;
            }
            if (match('π')) {
                return Math.PI;
            }

            char ch = input.charAt(pos);
            if (Character.isDigit(ch) || ch == '.') {
                return readNumber();
            }
            if (Character.isLetter(ch)) {
                String ident = readIdentifier().toLowerCase(Locale.ROOT);
                skipWhitespace();
                if ("pi".equals(ident)) {
                    return Math.PI;
                }
                if ("e".equals(ident) && !peek('(')) {
                    return Math.E;
                }
                if ("ans".equals(ident)) {
                    return ansValue;
                }
                if (match('(')) {
                    double arg1 = parseAddSub();
                    skipWhitespace();
                    if (match(',')) {
                        double arg2 = parseAddSub();
                        skipWhitespace();
                        if (!match(')')) {
                            throw new IllegalArgumentException("Missing ')'");
                        }
                        return applyBinaryFunction(ident, arg1, arg2);
                    }
                    if (!match(')')) {
                        throw new IllegalArgumentException("Missing ')'");
                    }
                    return applyFunction(ident, arg1);
                }
                throw new IllegalArgumentException("Unknown identifier: " + ident);
            }
            throw new IllegalArgumentException("Unexpected character: " + ch);
        }

        private double readNumber() {
            int start = pos;
            boolean seenDot = false;
            while (pos < input.length()) {
                char c = input.charAt(pos);
                if (Character.isDigit(c)) {
                    pos++;
                } else if (c == '.' && !seenDot) {
                    seenDot = true;
                    pos++;
                } else {
                    break;
                }
            }
            // Scientific notation exponent part (e.g. 1.5E-4 or 6.02E23)
            if (pos < input.length() && (input.charAt(pos) == 'E' || input.charAt(pos) == 'e')) {
                int expStart = pos;
                pos++;
                if (pos < input.length() && (input.charAt(pos) == '+' || input.charAt(pos) == '-')) {
                    pos++;
                }
                int digitsStart = pos;
                while (pos < input.length() && Character.isDigit(input.charAt(pos))) {
                    pos++;
                }
                if (pos == digitsStart) {
                    // 'e' was actually Euler's constant (e.g. 2e -> 2 * e), rewind
                    pos = expStart;
                }
            }
            String token = input.substring(start, pos);
            return Double.parseDouble(token);
        }

        private String readIdentifier() {
            int start = pos;
            while (pos < input.length() && (Character.isLetterOrDigit(input.charAt(pos)) || input.charAt(pos) == '_')) {
                pos++;
            }
            return input.substring(start, pos);
        }

        private double applyFunction(String fn, double x) {
            return switch (fn) {
                case "sin" -> evalSin(x);
                case "cos" -> evalCos(x);
                case "tan" -> evalTan(x);
                case "asin" -> {
                    if (x < -1.0 || x > 1.0) throw new ArithmeticException("MATH ERR");
                    yield fromRadians(Math.asin(x));
                }
                case "acos" -> {
                    if (x < -1.0 || x > 1.0) throw new ArithmeticException("MATH ERR");
                    yield fromRadians(Math.acos(x));
                }
                case "atan" -> fromRadians(Math.atan(x));
                case "sinh" -> Math.sinh(x);
                case "cosh" -> Math.cosh(x);
                case "tanh" -> Math.tanh(x);
                case "ln" -> {
                    if (x <= 0.0) throw new ArithmeticException("MATH ERR");
                    yield Math.log(x);
                }
                case "log", "log10" -> {
                    if (x <= 0.0) throw new ArithmeticException("MATH ERR");
                    yield Math.log10(x);
                }
                case "exp" -> {
                    double r = Math.exp(x);
                    if (Double.isInfinite(r)) throw new ArithmeticException("OVERFLOW");
                    yield r;
                }
                case "pow10" -> {
                    double r = Math.pow(10.0, x);
                    if (Double.isInfinite(r)) throw new ArithmeticException("OVERFLOW");
                    yield r;
                }
                case "sqrt" -> {
                    if (x < 0.0) throw new ArithmeticException("MATH ERR");
                    yield Math.sqrt(x);
                }
                case "cbrt" -> Math.cbrt(x);
                case "sq" -> x * x;
                case "cube" -> x * x * x;
                case "inv" -> {
                    if (Math.abs(x) < 1e-15) throw new ArithmeticException("DIV BY 0");
                    yield 1.0 / x;
                }
                case "fact" -> evalFactorial(x);
                case "abs" -> Math.abs(x);
                default -> throw new IllegalArgumentException("Unknown function: " + fn);
            };
        }

        private double applyBinaryFunction(String fn, double a, double b) {
            return switch (fn) {
                case "pow" -> Math.pow(a, b);
                case "root", "yroot" -> evalNthRoot(a, b);
                default -> throw new IllegalArgumentException("Unknown binary function: " + fn);
            };
        }

        private double evalSin(double angle) {
            if (angleMode == AngleMode.DEG) {
                double mod = ((angle % 360.0) + 360.0) % 360.0;
                if (Math.abs(mod) < 1e-12 || Math.abs(mod - 180.0) < 1e-12 || Math.abs(mod - 360.0) < 1e-12) {
                    return 0.0;
                }
            } else if (angleMode == AngleMode.GRAD) {
                double mod = ((angle % 400.0) + 400.0) % 400.0;
                if (Math.abs(mod) < 1e-12 || Math.abs(mod - 200.0) < 1e-12 || Math.abs(mod - 400.0) < 1e-12) {
                    return 0.0;
                }
            }
            double v = Math.sin(toRadians(angle));
            return Math.abs(v) < 1e-15 ? 0.0 : v;
        }

        private double evalCos(double angle) {
            if (angleMode == AngleMode.DEG) {
                double mod = ((angle % 360.0) + 360.0) % 360.0;
                if (Math.abs(mod - 90.0) < 1e-12 || Math.abs(mod - 270.0) < 1e-12) {
                    return 0.0;
                }
            } else if (angleMode == AngleMode.GRAD) {
                double mod = ((angle % 400.0) + 400.0) % 400.0;
                if (Math.abs(mod - 100.0) < 1e-12 || Math.abs(mod - 300.0) < 1e-12) {
                    return 0.0;
                }
            }
            double v = Math.cos(toRadians(angle));
            return Math.abs(v) < 1e-15 ? 0.0 : v;
        }

        private double evalTan(double angle) {
            double cos = evalCos(angle);
            if (Math.abs(cos) < 1e-14) {
                throw new ArithmeticException("MATH ERR");
            }
            return evalSin(angle) / cos;
        }

        private double toRadians(double angle) {
            return switch (angleMode) {
                case DEG -> Math.toRadians(angle);
                case RAD -> angle;
                case GRAD -> angle * (Math.PI / 200.0);
            };
        }

        private double fromRadians(double rad) {
            return switch (angleMode) {
                case DEG -> Math.toDegrees(rad);
                case RAD -> rad;
                case GRAD -> rad * (200.0 / Math.PI);
            };
        }

        private static double evalFactorial(double n) {
            long rounded = Math.round(n);
            if (n < 0 || Math.abs(n - rounded) > 1e-9) {
                throw new ArithmeticException("MATH ERR");
            }
            if (rounded > 170) {
                throw new ArithmeticException("OVERFLOW");
            }
            double acc = 1.0;
            for (long i = 2; i <= rounded; i++) {
                acc *= i;
            }
            return acc;
        }

        private static double evalNthRoot(double radicand, double degree) {
            if (Math.abs(degree) < 1e-15) {
                throw new ArithmeticException("DIV BY 0");
            }
            if (radicand < 0) {
                long intDeg = Math.round(degree);
                if (Math.abs(degree - intDeg) < 1e-9 && Math.abs(intDeg % 2) == 1) {
                    return -Math.pow(-radicand, 1.0 / degree);
                }
                throw new ArithmeticException("MATH ERR");
            }
            return Math.pow(radicand, 1.0 / degree);
        }

        private void skipWhitespace() {
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }
        }

        private boolean match(char expected) {
            if (pos < input.length() && input.charAt(pos) == expected) {
                pos++;
                return true;
            }
            return false;
        }

        private boolean peek(char expected) {
            return pos < input.length() && input.charAt(pos) == expected;
        }
    }
}
