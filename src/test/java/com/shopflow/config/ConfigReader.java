package com.shopflow.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;

/**
 * Centralized, strongly typed configuration loader with precedence:
 * System Properties &gt; Environment Variables &gt; application.properties.
 */
public final class ConfigReader {

    private static final String DEFAULT_RESOURCE = "config/application.properties";
    private static final ConfigReader INSTANCE = loadDefault();

    private final Properties fileProperties;
    private final Function<String, String> systemPropertyLookup;
    private final Function<String, String> envLookup;

    ConfigReader(Properties fileProperties,
                 Function<String, String> systemPropertyLookup,
                 Function<String, String> envLookup) {
        this.fileProperties = Objects.requireNonNull(fileProperties, "fileProperties must not be null");
        this.systemPropertyLookup = Objects.requireNonNull(
                systemPropertyLookup, "systemPropertyLookup must not be null");
        this.envLookup = Objects.requireNonNull(envLookup, "envLookup must not be null");
        validate();
    }

    private static ConfigReader loadDefault() {
        Properties props = new Properties();
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream(DEFAULT_RESOURCE)) {
            if (is == null) {
                throw new IllegalStateException("Required configuration resource not found: " + DEFAULT_RESOURCE);
            }
            props.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration from " + DEFAULT_RESOURCE, e);
        }
        return new ConfigReader(props, System::getProperty, System::getenv);
    }

    public static ConfigReader getInstance() {
        return INSTANCE;
    }

    /**
     * Resolves a configuration value by key using precedence:
     * 1. JVM System Property (-Dkey=value)
     * 2. Environment Variable (SHOPFLOW_KEY or KEY in UPPER_SNAKE_CASE)
     * 3. Properties file
     */
    public String getString(String key) {
        String sys = systemPropertyLookup.apply(key);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }

        String envKeyPrefixed = "SHOPFLOW_" + toEnvKey(key);
        String envPrefixed = envLookup.apply(envKeyPrefixed);
        if (envPrefixed != null && !envPrefixed.isBlank()) {
            return envPrefixed.trim();
        }

        String envDirect = envLookup.apply(toEnvKey(key));
        if (envDirect != null && !envDirect.isBlank()) {
            return envDirect.trim();
        }

        String fileVal = fileProperties.getProperty(key);
        return fileVal != null ? fileVal.trim() : null;
    }

    public String getRequiredString(String key) {
        String value = getString(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration property: '" + key + "'");
        }
        return value;
    }

    public int getPositiveInt(String key, int defaultValue) {
        String val = getString(key);
        if (val == null || val.isBlank()) {
            if (defaultValue <= 0) {
                throw new IllegalArgumentException("Default value for '" + key + "' must be positive");
            }
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(val);
            if (parsed <= 0) {
                throw new IllegalArgumentException("Configuration '" + key + "' must be > 0, got: " + parsed);
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Configuration '" + key + "' must be a valid integer, got: '" + val + "'", e);
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String val = getString(key);
        if (val == null || val.isBlank()) {
            return defaultValue;
        }
        if ("true".equalsIgnoreCase(val) || "false".equalsIgnoreCase(val)) {
            return Boolean.parseBoolean(val);
        }
        throw new IllegalArgumentException("Configuration '" + key + "' must be true or false, got: '" + val + "'");
    }

    public String getBaseUrl() {
        return stripTrailingSlash(validateHttpUrl("base.url", getRequiredString("base.url")));
    }

    public String getApiBaseUrl() {
        String configured = getString("api.base.url");
        if (configured == null || configured.isBlank()) {
            return getBaseUrl() + "/api";
        }
        return stripTrailingSlash(validateHttpUrl("api.base.url", configured));
    }

    public BrowserType getBrowser() {
        return BrowserType.fromString(getRequiredString("browser"));
    }

    public ExecutionMode getExecutionMode() {
        String gridUrl = getGridUrl();
        String mode = getString("execution.mode");
        if (mode == null || mode.isBlank()) {
            return (gridUrl != null && !gridUrl.isBlank()) ? ExecutionMode.GRID : ExecutionMode.LOCAL;
        }
        return ExecutionMode.fromString(mode);
    }

    public boolean isHeadless() {
        return getBoolean("headless", false);
    }

    public String getGridUrl() {
        String grid = getString("grid.url");
        if (grid == null || grid.isBlank()) {
            return null;
        }
        return validateHttpUrl("grid.url", grid);
    }

    public int getExplicitWaitSeconds() {
        return getPositiveInt("explicit.wait", 15);
    }

    public int getPageLoadTimeoutSeconds() {
        return getPositiveInt("page.load.timeout", 30);
    }

    public int getScriptTimeoutSeconds() {
        return getPositiveInt("script.timeout", 30);
    }

    public int getGridReadinessTimeoutSeconds() {
        return getPositiveInt("grid.readiness.timeout", 30);
    }

    public int getBrowserWidth() {
        return getPositiveInt("browser.width", 1440);
    }

    public int getBrowserHeight() {
        return getPositiveInt("browser.height", 900);
    }

    public String getReportPath() {
        String path = getString("report.path");
        return (path == null || path.isBlank()) ? "target/extent-report.html" : path;
    }

    private void validate() {
        getBaseUrl();
        getApiBaseUrl();
        getBrowser();
        ExecutionMode mode = getExecutionMode();
        if (mode == ExecutionMode.GRID && getGridUrl() == null) {
            throw new IllegalStateException("Configuration 'grid.url' is required when execution.mode=grid");
        }
        isHeadless();
        getExplicitWaitSeconds();
        getPageLoadTimeoutSeconds();
        getScriptTimeoutSeconds();
        getBrowserWidth();
        getBrowserHeight();
    }

    private static String toEnvKey(String key) {
        return key.toUpperCase().replace('.', '_').replace('-', '_');
    }

    private static String validateHttpUrl(String key, String value) {
        try {
            URI uri = URI.create(value);
            String scheme = uri.getScheme();
            boolean missingHost = uri.getHost() == null;
            boolean invalidScheme = scheme == null
                    || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme));
            if (invalidScheme || missingHost) {
                throw new IllegalArgumentException(
                        "Configuration '" + key + "' must be a valid HTTP/HTTPS URL, got: '" + value + "'");
            }
            return value;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Configuration '" + key + "' is not a valid URL: '" + value + "'", e);
        }
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    // Backward-compatible static helpers
    public static String get(String key) {
        return getInstance().getString(key);
    }

    public static int getInt(String key, int defaultValue) {
        return getInstance().getPositiveInt(key, defaultValue);
    }
}
