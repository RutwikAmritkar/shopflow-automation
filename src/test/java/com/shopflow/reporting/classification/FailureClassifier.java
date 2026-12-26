package com.shopflow.reporting.classification;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.remote.NoSuchDriverException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

/**
 * Deterministic, rule-based failure classifier inspecting exception types and cause chains.
 */
public final class FailureClassifier {

    private FailureClassifier() {
    }

    public static ClassificationResult classify(Throwable throwable) {
        if (throwable == null) {
            return new ClassificationResult(
                    FailureCategory.UNKNOWN_FAILURE,
                    "Unknown",
                    "No exception instance was captured.",
                    "Inspect scenario logs and Extent report.");
        }
        Throwable root = unwrapRootCause(throwable);
        String msg = safeMessage(throwable) + " " + safeMessage(root);

        ClassificationResult infraOrUi = classifyInfrastructureAndUi(root, msg);
        if (infraOrUi != null) {
            return infraOrUi;
        }
        return classifyApiAndAssertions(throwable, root, msg);
    }

    private static ClassificationResult classifyInfrastructureAndUi(Throwable root, String msg) {
        if (isNetworkError(root)) {
            return new ClassificationResult(
                    FailureCategory.NETWORK_FAILURE,
                    "High",
                    "Network connectivity or socket timeout: " + root.getClass().getSimpleName(),
                    "Verify target host reachability and transient network stability.");
        }
        if (root instanceof NoSuchDriverException || root instanceof SessionNotCreatedException) {
            return new ClassificationResult(
                    FailureCategory.BROWSER_STARTUP_FAILURE,
                    "High",
                    "Browser driver or session could not be created.",
                    "Verify browser installation, driver compatibility, or Grid node availability.");
        }
        if (msg.contains("GRID_UNAVAILABLE") || msg.contains("Grid")) {
            return new ClassificationResult(
                    FailureCategory.GRID_INFRASTRUCTURE_FAILURE,
                    "Medium",
                    "Selenium Grid infrastructure reported unavailable or timed out.",
                    "Check docker-compose.yml container health and /status endpoint.");
        }
        if (root instanceof TimeoutException) {
            return new ClassificationResult(
                    FailureCategory.UI_SYNCHRONIZATION_FAILURE,
                    "High",
                    "Explicit wait timed out before expected UI state appeared.",
                    "Inspect screenshot and DOM state at timeout.");
        }
        if (root instanceof NoSuchElementException) {
            return new ClassificationResult(
                    FailureCategory.UI_LOCATOR_FAILURE,
                    "High",
                    "Target element could not be located in the DOM.",
                    "Verify CSS/XPath selector against live page DOM.");
        }
        return null;
    }

    private static ClassificationResult classifyApiAndAssertions(
            Throwable throwable, Throwable root, String msg) {
        if (msg.contains("did not match JSON schema")) {
            return new ClassificationResult(
                    FailureCategory.API_CONTRACT_FAILURE,
                    "High",
                    "API response violated the expected JSON Schema contract.",
                    "Compare actual API response against src/test/resources/schemas/.");
        }
        if (msg.contains("HTTP transport status code")) {
            return new ClassificationResult(
                    FailureCategory.API_TRANSPORT_FAILURE,
                    "High",
                    "API returned an unexpected HTTP transport status.",
                    "Check sanitized API logs for HTTP status and server availability.");
        }
        if (throwable instanceof AssertionError || root instanceof AssertionError) {
            return new ClassificationResult(
                    FailureCategory.BUSINESS_ASSERTION_FAILURE,
                    "High",
                    "Expected business outcome did not match actual result.",
                    "Review expected vs. actual values in failure diagnostics.");
        }
        if (root instanceof IllegalArgumentException || root instanceof IllegalStateException) {
            return new ClassificationResult(
                    FailureCategory.CONFIGURATION_FAILURE,
                    "Medium",
                    "Invalid configuration or framework state: " + safeMessage(root),
                    "Check application.properties, JVM flags, and precondition state.");
        }
        return new ClassificationResult(
                FailureCategory.UNKNOWN_FAILURE,
                "Low",
                "Unclassified exception: " + root.getClass().getSimpleName(),
                "Inspect full stack trace in logs.");
    }

    private static boolean isNetworkError(Throwable root) {
        return root instanceof ConnectException
                || root instanceof SocketTimeoutException
                || root instanceof UnknownHostException;
    }

    private static Throwable unwrapRootCause(Throwable throwable) {
        Throwable current = throwable;
        int depth = 0;
        while (current.getCause() != null && current.getCause() != current && depth < 15) {
            current = current.getCause();
            depth++;
        }
        return current;
    }

    private static String safeMessage(Throwable t) {
        return t.getMessage() != null ? t.getMessage() : "";
    }
}
