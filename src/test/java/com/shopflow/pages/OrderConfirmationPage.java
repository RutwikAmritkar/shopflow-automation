package com.shopflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the order confirmation page after successful payment.
 */
public class OrderConfirmationPage extends BasePage {

    private final By orderPlacedHeading = By.cssSelector("h2[data-qa='order-placed']");
    private final By confirmationMessage = By.cssSelector(".col-sm-9 p");
    private final By continueButton = By.cssSelector("a[data-qa='continue-button']");

    public OrderConfirmationPage(WebDriver driver) {
        super(driver);
    }

    public boolean isOrderConfirmed() {
        return isDisplayed(orderPlacedHeading);
    }

    public String getConfirmationMessage() {
        return getText(confirmationMessage);
    }

    public HomePage continueShopping() {
        click(continueButton);
        return new HomePage(driver);
    }
}
