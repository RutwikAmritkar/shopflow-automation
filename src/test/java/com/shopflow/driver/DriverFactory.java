package com.shopflow.driver;

import com.shopflow.config.BrowserType;
import com.shopflow.config.ConfigReader;
import com.shopflow.config.ExecutionMode;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;

/**
 * Thread-safe WebDriver factory managing browser sessions and metadata via ThreadLocal.
 */
public final class DriverFactory {

    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<DriverSessionInfo> SESSION_INFO = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static void initDriver() {
        initDriver(null);
    }

    public static void initDriver(Path scenarioDownloadDir) {
        if (DRIVER.get() != null) {
            return;
        }
        ConfigReader config = ConfigReader.getInstance();
        BrowserType browser = config.getBrowser();
        ExecutionMode mode = config.getExecutionMode();
        boolean headless = config.isHeadless();

        log.info("Initializing WebDriver [browser={}, mode={}, headless={}]", browser, mode, headless);
        MutableCapabilities options = BrowserOptionsFactory.build(browser, headless, scenarioDownloadDir);

        WebDriver webDriver = (mode == ExecutionMode.GRID)
                ? createRemoteDriver(config.getGridUrl(), options)
                : createLocalDriver(browser, options);

        configureTimeoutsAndWindow(webDriver, config, headless);
        DRIVER.set(webDriver);

        DriverSessionInfo info = captureSessionInfo(webDriver, browser, mode);
        SESSION_INFO.set(info);
        MDC.put("browser", browser.getKey());
        MDC.put("sessionId", info.sessionId());
        log.info("WebDriver ready [browser={}, version={}, mode={}, sessionId={}]",
                browser.getKey(), info.browserVersion(), mode.getKey(), info.sessionId());
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static WebDriver getDriver() {
        WebDriver webDriver = DRIVER.get();
        if (webDriver == null) {
            throw new IllegalStateException(
                    "WebDriver is not initialized for the current thread. "
                            + "Ensure the scenario is not tagged @api-only and DriverFactory.initDriver() was called.");
        }
        return webDriver;
    }

    public static DriverSessionInfo getSessionInfo() {
        return SESSION_INFO.get();
    }

    public static void quitDriver() {
        WebDriver webDriver = DRIVER.get();
        try {
            if (webDriver != null) {
                log.debug("Quitting WebDriver [sessionId={}]",
                        SESSION_INFO.get() != null ? SESSION_INFO.get().sessionId() : "unknown");
                webDriver.quit();
            }
        } catch (Exception e) {
            log.warn("Error while quitting WebDriver: {}", e.getMessage());
        } finally {
            DRIVER.remove();
            SESSION_INFO.remove();
            MDC.remove("browser");
            MDC.remove("sessionId");
        }
    }

    private static WebDriver createRemoteDriver(String gridUrl, MutableCapabilities options) {
        try {
            RemoteWebDriver remote = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
            remote.setFileDetector(new LocalFileDetector());
            return remote;
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid Selenium Grid URL: " + gridUrl, e);
        }
    }

    private static WebDriver createLocalDriver(BrowserType browser, MutableCapabilities options) {
        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
        };
    }

    private static void configureTimeoutsAndWindow(WebDriver webDriver, ConfigReader config, boolean headless) {
        webDriver.manage().timeouts().implicitlyWait(Duration.ZERO);
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeoutSeconds()));
        webDriver.manage().timeouts().scriptTimeout(Duration.ofSeconds(config.getScriptTimeoutSeconds()));
        if (!headless) {
            webDriver.manage().window().maximize();
        }
    }

    private static DriverSessionInfo captureSessionInfo(
            WebDriver webDriver, BrowserType browser, ExecutionMode mode) {
        String sessionId = (webDriver instanceof RemoteWebDriver remote && remote.getSessionId() != null)
                ? remote.getSessionId().toString()
                : "local-" + Thread.currentThread().threadId();
        String version = "unknown";
        if (webDriver instanceof RemoteWebDriver remote) {
            Capabilities caps = remote.getCapabilities();
            if (caps != null && caps.getBrowserVersion() != null) {
                version = caps.getBrowserVersion();
            }
        }
        return new DriverSessionInfo(
                browser, version, mode, sessionId, Thread.currentThread().threadId(), Instant.now());
    }
}
