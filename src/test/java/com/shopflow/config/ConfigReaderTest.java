package com.shopflow.config;

import org.testng.annotations.Test;

import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ConfigReaderTest {

    private Properties baseProps() {
        Properties props = new Properties();
        props.setProperty("base.url", "https://automationexercise.com");
        props.setProperty("browser", "chrome");
        props.setProperty("execution.mode", "local");
        props.setProperty("headless", "false");
        props.setProperty("explicit.wait", "15");
        props.setProperty("page.load.timeout", "30");
        return props;
    }

    @Test
    public void systemPropertyOverridesEnvAndFile() {
        Map<String, String> sysProps = Map.of("browser", "firefox", "headless", "true");
        Map<String, String> env = Map.of("SHOPFLOW_BROWSER", "edge");

        ConfigReader reader = new ConfigReader(baseProps(), sysProps::get, env::get);

        assertThat(reader.getBrowser()).isEqualTo(BrowserType.FIREFOX);
        assertThat(reader.isHeadless()).isTrue();
    }

    @Test
    public void envVarOverridesFileProperty() {
        Map<String, String> sysProps = Map.of();
        Map<String, String> env = Map.of("SHOPFLOW_BROWSER", "edge", "EXPLICIT_WAIT", "25");

        ConfigReader reader = new ConfigReader(baseProps(), sysProps::get, env::get);

        assertThat(reader.getBrowser()).isEqualTo(BrowserType.EDGE);
        assertThat(reader.getExplicitWaitSeconds()).isEqualTo(25);
    }

    @Test
    public void failsFastOnInvalidBrowser() {
        Properties props = baseProps();
        props.setProperty("browser", "opera");

        assertThatThrownBy(() -> new ConfigReader(props, k -> null, k -> null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported browser");
    }

    @Test
    public void failsFastWhenGridModeMissingGridUrl() {
        Properties props = baseProps();
        props.setProperty("execution.mode", "grid");

        assertThatThrownBy(() -> new ConfigReader(props, k -> null, k -> null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("grid.url");
    }

    @Test
    public void failsFastOnInvalidBaseUrl() {
        Properties props = baseProps();
        props.setProperty("base.url", "ftp://invalid-scheme");

        assertThatThrownBy(() -> new ConfigReader(props, k -> null, k -> null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("base.url");
    }

    @Test
    public void failsFastOnNonPositiveTimeout() {
        Properties props = baseProps();
        props.setProperty("explicit.wait", "0");

        assertThatThrownBy(() -> new ConfigReader(props, k -> null, k -> null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("explicit.wait");
    }
}
