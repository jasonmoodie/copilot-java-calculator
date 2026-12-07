// AI Generated
package sampleapp;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Zero-dependency embedded HTTP server powered by jdk.httpserver (com.sun.net.httpserver).
 * Serves the vintage 70s/80s/90s Solar Scientific Calculator web UI and JSON API endpoints:
 * - GET  /api/health   -> server health status
 * - GET  /api/state    -> current calculator LCD, expression, indicators, solar lux, and history
 * - POST /api/press    -> {"key":"sin"} presses a calculator button
 * - POST /api/evaluate -> {"expression":"sin(30)+sqrt(144)","angleMode":"DEG"} evaluates expression
 * - POST /api/solar    -> {"level":85} updates ambient light hitting the solar panel (0..100)
 * - POST /api/era      -> {"era":"80s"} switches display/chassis era (70s, 80s, 90s)
 */
public class CalculatorServer {

    private final CalculatorEngine engine;
    private final HttpServer server;
    private final ExecutorService executor;

    public CalculatorServer(CalculatorEngine engine, int port) throws IOException {
        this.engine = engine;
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.executor = Executors.newVirtualThreadPerTaskExecutor();
        this.server.setExecutor(this.executor);
        registerRoutes();
    }

    public void start() {
        server.start();
    }

    public void stop(int delaySeconds) {
        server.stop(delaySeconds);
        executor.close();
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    private void registerRoutes() {
        server.createContext("/api/health", this::handleHealth);
        server.createContext("/api/state", this::handleState);
        server.createContext("/api/press", this::handlePress);
        server.createContext("/api/evaluate", this::handleEvaluate);
        server.createContext("/api/solar", this::handleSolar);
        server.createContext("/api/era", this::handleEra);
        server.createContext("/", this::handleStatic);
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        sendJson(exchange, 200, "{\"status\":\"ok\",\"app\":\"SOLAR-CALC FX-85S\"}");
    }

    private void handleState(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        sendJson(exchange, 200, snapshotToJson(engine.getSnapshot()));
    }

    private void handlePress(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String body = readBody(exchange);
        String key = extractJsonString(body, "key");
        if (key == null || key.isBlank()) {
            sendJson(exchange, 400, "{\"error\":\"Missing 'key' field\"}");
            return;
        }
        CalculatorEngine.Snapshot snap = engine.pressKey(key);
        sendJson(exchange, 200, snapshotToJson(snap));
    }

    private void handleEvaluate(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String body = readBody(exchange);
        String expr = extractJsonString(body, "expression");
        String mode = extractJsonString(body, "angleMode");
        if (expr == null || expr.isBlank()) {
            sendJson(exchange, 400, "{\"error\":\"Missing 'expression' field\"}");
            return;
        }
        synchronized (engine) {
            if (mode != null && !mode.isBlank()) {
                try {
                    engine.setAngleMode(CalculatorEngine.AngleMode.valueOf(mode.trim().toUpperCase(Locale.ROOT)));
                } catch (IllegalArgumentException ignored) {
                    // Preserve existing angle mode
                }
            }
            try {
                double value = engine.evaluateExpression(expr);
                String formatted = engine.formatNumber(value);
                String json = "{"
                        + "\"ok\":true,"
                        + "\"expression\":" + quoteJson(expr) + ","
                        + "\"value\":" + (Double.isFinite(value) ? Double.toString(value) : "null") + ","
                        + "\"formatted\":" + quoteJson(formatted) + ","
                        + "\"angleMode\":" + quoteJson(engine.getAngleMode().name())
                        + "}";
                sendJson(exchange, 200, json);
            } catch (ArithmeticException | IllegalArgumentException ex) {
                String json = "{"
                        + "\"ok\":false,"
                        + "\"expression\":" + quoteJson(expr) + ","
                        + "\"error\":" + quoteJson(ex.getMessage())
                        + "}";
                sendJson(exchange, 422, json);
            }
        }
    }

    private void handleSolar(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String body = readBody(exchange);
        Integer level = extractJsonInt(body, "level");
        if (level == null) {
            sendJson(exchange, 400, "{\"error\":\"Missing integer 'level' field\"}");
            return;
        }
        CalculatorEngine.Snapshot snap = engine.setSolarLevel(level);
        sendJson(exchange, 200, snapshotToJson(snap));
    }

    private void handleEra(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String body = readBody(exchange);
        String era = extractJsonString(body, "era");
        CalculatorEngine.Snapshot snap = engine.setEraTheme(era);
        sendJson(exchange, 200, snapshotToJson(snap));
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod()) && !"HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String reqPath = exchange.getRequestURI().getPath();
        if (reqPath == null || "/".equals(reqPath) || "/index.html".equals(reqPath)) {
            serveAsset(exchange, "index.html", "text/html; charset=utf-8");
        } else if ("/styles.css".equals(reqPath)) {
            serveAsset(exchange, "styles.css", "text/css; charset=utf-8");
        } else if ("/app.js".equals(reqPath)) {
            serveAsset(exchange, "app.js", "application/javascript; charset=utf-8");
        } else if ("/favicon.ico".equals(reqPath)) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else {
            sendJson(exchange, 404, "{\"error\":\"Not found\"}");
        }
    }

    private void serveAsset(HttpExchange exchange, String fileName, String contentType) throws IOException {
        byte[] bytes = loadWebAsset(fileName);
        if (bytes == null) {
            sendJson(exchange, 404, "{\"error\":\"Asset missing: " + fileName + "\"}");
            return;
        }
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        if ("HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private byte[] loadWebAsset(String fileName) throws IOException {
        try (InputStream is = CalculatorServer.class.getResourceAsStream("/sampleapp/web/" + fileName)) {
            if (is != null) {
                return is.readAllBytes();
            }
        }
        Path devPath = Path.of("src", "sampleapp", "web", fileName);
        if (Files.exists(devPath)) {
            return Files.readAllBytes(devPath);
        }
        return null;
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    static String snapshotToJson(CalculatorEngine.Snapshot s) {
        StringBuilder sb = new StringBuilder(512);
        sb.append('{');
        sb.append("\"display\":").append(quoteJson(s.display())).append(',');
        sb.append("\"expression\":").append(quoteJson(s.expression())).append(',');
        sb.append("\"angleMode\":").append(quoteJson(s.angleMode().name())).append(',');
        sb.append("\"secondActive\":").append(s.secondActive()).append(',');
        sb.append("\"sciNotation\":").append(s.sciNotation()).append(',');
        sb.append("\"memoryActive\":").append(s.memoryActive()).append(',');
        sb.append("\"memoryValue\":").append(Double.isFinite(s.memoryValue()) ? s.memoryValue() : 0.0).append(',');
        sb.append("\"ansValue\":").append(Double.isFinite(s.ansValue()) ? s.ansValue() : 0.0).append(',');
        sb.append("\"error\":").append(s.error()).append(',');
        sb.append("\"solarLevel\":").append(s.solarLevel()).append(',');
        sb.append("\"lowPower\":").append(s.lowPower()).append(',');
        sb.append("\"eraTheme\":").append(quoteJson(s.eraTheme().name())).append(',');
        sb.append("\"history\":[");
        for (int i = 0; i < s.history().size(); i++) {
            if (i > 0) sb.append(',');
            CalculatorEngine.HistoryEntry h = s.history().get(i);
            sb.append("{\"expression\":").append(quoteJson(h.expression()))
              .append(",\"result\":").append(quoteJson(h.result())).append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    static String quoteJson(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(text.length() + 4);
        sb.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    /**
     * Minimal zero-dependency JSON string field extractor for flat request objects.
     */
    static String extractJsonString(String json, String key) {
        if (json == null || key == null) return null;
        String needle = "\"" + key + "\"";
        int keyPos = json.indexOf(needle);
        if (keyPos < 0) return null;
        int colon = json.indexOf(':', keyPos + needle.length());
        if (colon < 0) return null;
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        if (i >= json.length() || json.charAt(i) != '"') {
            return null;
        }
        i++;
        StringBuilder out = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i++);
            if (c == '\\' && i < json.length()) {
                char esc = json.charAt(i++);
                switch (esc) {
                    case '"', '\\', '/' -> out.append(esc);
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case 'u' -> {
                        if (i + 4 <= json.length()) {
                            String hex = json.substring(i, i + 4);
                            out.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                    }
                    default -> out.append(esc);
                }
            } else if (c == '"') {
                return out.toString();
            } else {
                out.append(c);
            }
        }
        return null;
    }

    static Integer extractJsonInt(String json, String key) {
        if (json == null || key == null) return null;
        String needle = "\"" + key + "\"";
        int keyPos = json.indexOf(needle);
        if (keyPos < 0) return null;
        int colon = json.indexOf(':', keyPos + needle.length());
        if (colon < 0) return null;
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        int start = i;
        if (i < json.length() && (json.charAt(i) == '-' || json.charAt(i) == '+')) {
            i++;
        }
        while (i < json.length() && Character.isDigit(json.charAt(i))) {
            i++;
        }
        if (i == start || (i == start + 1 && !Character.isDigit(json.charAt(start)))) {
            return null;
        }
        try {
            return Integer.parseInt(json.substring(start, i));
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
