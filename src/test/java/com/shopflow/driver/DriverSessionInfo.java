package com.shopflow.driver;

import com.shopflow.config.BrowserType;
import com.shopflow.config.ExecutionMode;

import java.time.Instant;

/**
 * Immutable metadata describing an active or completed WebDriver session.
 */
public record DriverSessionInfo(
        BrowserType browser,
        String browserVersion,
        ExecutionMode executionMode,
        String sessionId,
        long threadId,
        Instant createdAt
) {
}
