// AI Generated
package sampleapp;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static sampleapp.TestRunner.*;

/**
 * End-to-end HTTP tests for CalculatorServer using standard java.net.http.HttpClient.
 */
public class CalculatorServerTest {

    public static void registerAll() {
        String suite = "CalculatorServerTest";

        register(suite, "servesStaticWebUiAndHealthEndpoint", () -> {
            CalculatorEngine engine = new CalculatorEngine();
            CalculatorServer server = new CalculatorServer(engine, 0);
            server.start();
            try (HttpClient client = HttpClient.newHttpClient()) {
                String base = "http://127.0.0.1:" + server.getPort();

                HttpResponse<String> health = client.send(
                        HttpRequest.newBuilder(URI.create(base + "/api/health")).GET().build(),
                        HttpResponse.BodyHandlers.ofString()
                );
                assertEquals(200, health.statusCode(), "GET /api/health returns 200");
                assertTrue(health.body().contains("\"status\":\"ok\""), "Health payload has status ok");

                HttpResponse<String> html = client.send(
                        HttpRequest.newBuilder(URI.create(base + "/")).GET().build(),
                        HttpResponse.BodyHandlers.ofString()
                );
                assertEquals(200, html.statusCode(), "GET / returns 200");
                assertTrue(html.body().contains("data-testid=\"solar-panel\""), "HTML includes solar panel");
                assertTrue(html.body().contains("data-testid=\"lcd-display\""), "HTML includes LCD display");
            } finally {
                server.stop(0);
            }
        });

        register(suite, "pressEvaluateAndSolarApiWorkflow", () -> {
            CalculatorEngine engine = new CalculatorEngine();
            CalculatorServer server = new CalculatorServer(engine, 0);
            server.start();
            try (HttpClient client = HttpClient.newHttpClient()) {
                String base = "http://127.0.0.1:" + server.getPort();

                // Press sin -> 3 -> 0 -> =
                for (String key : new String[]{"SIN", "3", "0", "="}) {
                    HttpResponse<String> res = postJson(client, base + "/api/press", "{\"key\":\"" + key + "\"}");
                    assertEquals(200, res.statusCode(), "POST /api/press " + key);
                }

                HttpResponse<String> state = client.send(
                        HttpRequest.newBuilder(URI.create(base + "/api/state")).GET().build(),
                        HttpResponse.BodyHandlers.ofString()
                );
                assertTrue(state.body().contains("\"display\":\"0.5\""), "LCD display shows 0.5 after sin(30)");

                // Direct evaluate endpoint
                HttpResponse<String> eval = postJson(
                        client,
                        base + "/api/evaluate",
                        "{\"expression\":\"sqrt(144) + 2^3\",\"angleMode\":\"DEG\"}"
                );
                assertEquals(200, eval.statusCode(), "POST /api/evaluate returns 200");
                assertTrue(eval.body().contains("\"formatted\":\"20\""), "sqrt(144) + 2^3 == 20");

                // Solar panel endpoint
                HttpResponse<String> dim = postJson(client, base + "/api/solar", "{\"level\":5}");
                assertEquals(200, dim.statusCode(), "POST /api/solar returns 200");
                assertTrue(dim.body().contains("\"lowPower\":true"), "Solar level 5 triggers lowPower:true");
            } finally {
                server.stop(0);
            }
        });
    }

    private static HttpResponse<String> postJson(HttpClient client, String url, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }
}
