package com.shopflow.api.config;

import com.shopflow.config.ConfigReader;

/**
 * Strongly typed API configuration backed by centralized ConfigReader precedence.
 */
public final class ApiConfiguration {

    private final ConfigReader config;

    public ApiConfiguration() {
        this(ConfigReader.getInstance());
    }

    public ApiConfiguration(ConfigReader config) {
        this.config = config;
    }

    public String getApiBaseUrl() {
        return config.getApiBaseUrl();
    }

    public int getConnectTimeoutMs() {
        return config.getPositiveInt("api.connect.timeout.ms", 10000);
    }

    public int getResponseTimeoutMs() {
        return config.getPositiveInt("api.response.timeout.ms", 15000);
    }

    public boolean isRequestLoggingEnabled() {
        return config.getBoolean("api.logging.request", false);
    }

    public boolean isResponseLoggingEnabled() {
        return config.getBoolean("api.logging.response", false);
    }

    public int getApiThreadCount() {
        return config.getPositiveInt("api.threads", 2);
    }
}
