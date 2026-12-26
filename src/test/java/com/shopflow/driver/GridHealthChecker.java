package com.shopflow.driver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopflow.config.BrowserType;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

/**
 * Queries and validates Selenium Grid 4 /status readiness and browser node availability.
 */
public final class GridHealthChecker {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private GridHealthChecker() {
    }

    public static GridStatus checkStatus(String gridBaseUrl) {
        String normalized = gridBaseUrl.endsWith("/")
                ? gridBaseUrl.substring(0, gridBaseUrl.length() - 1)
                : gridBaseUrl;
        String statusUrl = normalized.endsWith("/wd/hub")
                ? normalized.substring(0, normalized.length() - "/wd/hub".length()) + "/status"
                : normalized + "/status";

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(statusUrl))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return new GridStatus(false, 0, Set.of(), "HTTP " + response.statusCode());
            }
            return parseStatusJson(response.body());
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return new GridStatus(false, 0, Set.of(), "GRID_UNAVAILABLE: " + e.getMessage());
        }
    }

    public static GridStatus parseStatusJson(String json) throws IOException {
        JsonNode root = MAPPER.readTree(json);
        JsonNode value = root.path("value");
        boolean ready = value.path("ready").asBoolean(false);
        JsonNode nodes = value.path("nodes");

        int nodeCount = nodes.isArray() ? nodes.size() : 0;
        Set<String> browsers = new HashSet<>();
        if (nodes.isArray()) {
            for (JsonNode node : nodes) {
                JsonNode slots = node.path("slots");
                if (slots.isArray()) {
                    for (JsonNode slot : slots) {
                        String browserName = slot.path("stereotype").path("browserName").asText("");
                        if (!browserName.isBlank()) {
                            browsers.add(browserName.toLowerCase());
                        }
                    }
                }
            }
        }
        String message = ready ? "Grid ready" : value.path("message").asText("Grid not ready");
        return new GridStatus(ready, nodeCount, Set.copyOf(browsers), message);
    }

    public static boolean supportsBrowser(GridStatus status, BrowserType browser) {
        if (!status.ready() || status.nodeCount() == 0) {
            return false;
        }
        String expected = browser == BrowserType.EDGE ? "microsoftedge" : browser.getKey();
        return status.browsers().contains(expected) || status.browsers().contains(browser.getKey());
    }

    public record GridStatus(boolean ready, int nodeCount, Set<String> browsers, String message) {
    }
}
