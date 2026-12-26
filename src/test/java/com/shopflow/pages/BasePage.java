package com.shopflow.pages;

import com.shopflow.config.ConfigReader;
import com.shopflow.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Base Page Object providing strict explicit-wait synchronization and reusable browser primitives.
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final String baseUrl;
    protected final int explicitWaitSeconds;

    protected BasePage(WebDriver driver) {
        ConfigReader config = ConfigReader.getInstance();
        this.driver = driver;
        this.baseUrl = config.getBaseUrl();
        this.explicitWaitSeconds = config.getExplicitWaitSeconds();
    }

    protected void navigateTo(String path) {
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        String targetUrl = baseUrl + normalizedPath;
        log.info("Navigating to {}", targetUrl);
        driver.get(targetUrl);
    }

    protected WebElement waitForVisible(By locator) {
        return WaitUtils.waitForVisible(driver, locator, explicitWaitSeconds);
    }

    protected WebElement waitForClickable(By locator) {
        return WaitUtils.waitForClickable(driver, locator, explicitWaitSeconds);
    }

    protected List<WebElement> waitForAllVisible(By locator) {
        return WaitUtils.waitForAllVisible(driver, locator, explicitWaitSeconds);
    }

    protected boolean waitForInvisibility(By locator) {
        return WaitUtils.waitForInvisibility(driver, locator, explicitWaitSeconds);
    }

    protected boolean waitForTextPresent(By locator, String text) {
        return new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds))
                .ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    protected void click(By locator) {
        log.debug("Clicking element: {}", locator);
        waitForClickable(locator).click();
    }

    protected void type(By locator, String text) {
        log.debug("Typing into element: {}", locator);
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void typeSensitive(By locator, String secret) {
        log.debug("Typing masked sensitive input into element: {}", locator);
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(secret);
    }

    protected void selectByVisibleText(By locator, String text) {
        log.debug("Selecting '{}' from dropdown: {}", text, locator);
        new Select(waitForVisible(locator)).selectByVisibleText(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    protected String getDomAttribute(By locator, String attributeName) {
        return waitForVisible(locator).getDomAttribute(attributeName);
    }

    protected void scrollIntoView(By locator) {
        scrollIntoView(waitForVisible(locator));
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", element);
    }

    protected void hover(By locator) {
        hover(waitForVisible(locator));
    }

    protected void hover(WebElement element) {
        new Actions(driver).moveToElement(element).perform();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }
}
