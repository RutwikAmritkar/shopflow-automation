package com.shopflow.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Explicit-wait synchronization helpers.
 */
public final class WaitUtils {

    private static final Duration POLLING_INTERVAL = Duration.ofMillis(250);

    private WaitUtils() {
    }

    private static WebDriverWait createWait(WebDriver driver, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.pollingEvery(POLLING_INTERVAL);
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    public static WebElement waitForVisible(WebDriver driver, By locator, int timeoutSeconds) {
        return createWait(driver, timeoutSeconds)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator, int timeoutSeconds) {
        return createWait(driver, timeoutSeconds)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static List<WebElement> waitForAllVisible(WebDriver driver, By locator, int timeoutSeconds) {
        return createWait(driver, timeoutSeconds)
                .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static boolean waitForInvisibility(WebDriver driver, By locator, int timeoutSeconds) {
        return createWait(driver, timeoutSeconds)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean waitForUrlContains(WebDriver driver, String fragment, int timeoutSeconds) {
        return createWait(driver, timeoutSeconds)
                .until(ExpectedConditions.urlContains(fragment));
    }
}
