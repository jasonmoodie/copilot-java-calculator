// AI Generated
package sampleapp;

import java.awt.GraphicsEnvironment;
import java.io.IOException;

/**
 * Entrypoint for SampleApp: Vintage 70s/80s/90s Solar Scientific Calculator.
 *
 * Zero external dependencies — built strictly on standard Java SE (JDK 21):
 * - Embedded HTTP server (com.sun.net.httpserver.HttpServer) serving an interactive
 *   retro LCD + photovoltaic solar panel web interface & JSON REST API for browser/Playwright.
 * - Optional native Java2D/Swing desktop calculator window sharing the live engine.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        int port = 8080;
        boolean headless = false;
        boolean desktopOnly = false;

        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                port = Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {
                // Keep default 8080
            }
        }

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--port", "-p" -> {
                    if (i + 1 < args.length) {
                        port = Integer.parseInt(args[++i]);
                    }
                }
                case "--headless", "--server-only" -> headless = true;
                case "--desktop-only" -> desktopOnly = true;
                case "--help", "-h" -> {
                    printHelp();
                    return;
                }
                default -> {
                    if (arg.startsWith("--port=")) {
                        port = Integer.parseInt(arg.substring("--port=".length()));
                    }
                }
            }
        }

        CalculatorEngine engine = new CalculatorEngine();
        CalculatorServer server = null;

        if (!desktopOnly) {
            server = new CalculatorServer(engine, port);
            server.start();
            System.out.println("============================================================");
            System.out.println(" SOLAR-CALC FX-85S  |  Zero-Dependency Java Scientific Calc");
            System.out.println(" Web UI & REST API  : http://127.0.0.1:" + server.getPort());
            System.out.println(" Health Endpoint    : http://127.0.0.1:" + server.getPort() + "/api/health");
            System.out.println("============================================================");
            final CalculatorServer activeServer = server;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> activeServer.stop(0)));
        }

        if (!headless && !GraphicsEnvironment.isHeadless()) {
            final int boundPort = server != null ? server.getPort() : -1;
            CalculatorDesktopApp.launch(engine, boundPort, desktopOnly);
        } else if (desktopOnly) {
            System.err.println("Cannot launch --desktop-only in a headless environment.");
            System.exit(1);
        }
    }

    private static void printHelp() {
        System.out.println("""
                SOLAR-CALC FX-85S (sampleapp) — Zero-Dependency Java Scientific Calculator
                Usage:
                  java -cp out sampleapp.Main [options]

                Options:
                  --port <number>    HTTP port for the retro Web UI & API (default: 8080, 0 for random)
                  --headless         Run embedded HTTP server only (ideal for CI & Playwright UI tests)
                  --desktop-only     Launch only the native Java Swing desktop window
                  --help             Show this help message
                """);
    }
}
