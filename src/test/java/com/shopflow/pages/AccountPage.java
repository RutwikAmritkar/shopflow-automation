package com.shopflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for account creation and deletion confirmation states.
 */
public class AccountPage extends BasePage {

    private final By accountCreatedBanner = By.cssSelector("h2[data-qa='account-created']");
    private final By accountDeletedBanner = By.cssSelector("h2[data-qa='account-deleted']");
    private final By continueButton = By.cssSelector("a[data-qa='continue-button']");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAccountCreated() {
        return isDisplayed(accountCreatedBanner);
    }

    public boolean isAccountDeleted() {
        return isDisplayed(accountDeletedBanner);
    }

    public HomePage clickContinue() {
        click(continueButton);
        if (driver.getCurrentUrl().contains("google_vignette")) {
            log.debug("Dismissing Google Vignette ad redirect by navigating to homepage");
            navigateTo("/");
        }
        return new HomePage(driver);
    }
}
