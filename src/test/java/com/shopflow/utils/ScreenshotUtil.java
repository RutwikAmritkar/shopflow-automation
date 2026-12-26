package com.shopflow.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures failure screenshots with filesystem-safe, collision-free filenames.
 */
public final class ScreenshotUtil {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    public static byte[] captureBytes(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static String saveScreenshot(WebDriver driver, String scenarioName, byte[] pngBytes) {
        try {
            String safeName = sanitizeFilename(scenarioName);
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            Path target = Path.of("target", "screenshots", safeName + "_" + timestamp + ".png");
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(target, pngBytes);
            return target.toString();
        } catch (IOException e) {
            log.warn("Failed to save screenshot for '{}': {}", scenarioName, e.getMessage());
            return null;
        }
    }

    static String sanitizeFilename(String name) {
        if (name == null || name.isBlank()) {
            return "scenario";
        }
        String sanitized = name.replaceAll("[^a-zA-Z0-9._-]+", "_").replaceAll("^_+|_+$", "");
        if (sanitized.isEmpty()) {
            return "scenario";
        }
        return sanitized.length() > 80 ? sanitized.substring(0, 80) : sanitized;
    }
}
