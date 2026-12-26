package com.shopflow.driver;

import com.shopflow.config.BrowserType;
import com.shopflow.config.ConfigReader;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;

import java.nio.file.Path;
import java.util.Map;

/**
 * Strategy-based factory constructing browser-specific Selenium Options
 * without leaking Chromium flags into Firefox or using deprecated DesiredCapabilities.
 */
public final class BrowserOptionsFactory {

    private BrowserOptionsFactory() {
    }

    public static MutableCapabilities build(BrowserType browser, boolean headless, Path downloadDir) {
        ConfigReader config = ConfigReader.getInstance();
        int width = config.getBrowserWidth();
        int height = config.getBrowserHeight();
        return switch (browser) {
            case CHROME -> buildChromeOptions(headless, width, height, downloadDir);
            case FIREFOX -> buildFirefoxOptions(headless, width, height, downloadDir);
            case EDGE -> buildEdgeOptions(headless, width, height, downloadDir);
        };
    }

    private static ChromeOptions buildChromeOptions(
            boolean headless, int width, int height, Path downloadDir) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=" + width + "," + height,
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu");
        if (downloadDir != null) {
            options.setExperimentalOption("prefs", Map.of(
                    "download.default_directory", downloadDir.toAbsolutePath().toString(),
                    "download.prompt_for_download", false));
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(
            boolean headless, int width, int height, Path downloadDir) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=" + width, "--height=" + height);
        if (downloadDir != null) {
            FirefoxProfile profile = new FirefoxProfile();
            profile.setPreference("browser.download.folderList", 2);
            profile.setPreference("browser.download.dir", downloadDir.toAbsolutePath().toString());
            options.setProfile(profile);
        }
        return options;
    }

    private static EdgeOptions buildEdgeOptions(
            boolean headless, int width, int height, Path downloadDir) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=" + width + "," + height, "--disable-gpu");
        if (downloadDir != null) {
            options.setExperimentalOption("prefs", Map.of(
                    "download.default_directory", downloadDir.toAbsolutePath().toString(),
                    "download.prompt_for_download", false));
        }
        return options;
    }
}
