package com.shopflow.components;

import com.shopflow.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Reusable footer component handling newsletter subscription.
 */
public class FooterComponent extends BasePage {

    private final By subscriptionHeading = By.cssSelector(".single-widget h2");
    private final By emailInput = By.id("susbscribe_email");
    private final By subscribeButton = By.id("subscribe");
    private final By successAlert = By.id("success-subscribe");

    public FooterComponent(WebDriver driver) {
        super(driver);
    }

    public void subscribe(String email) {
        scrollIntoView(emailInput);
        type(emailInput, email);
        click(subscribeButton);
    }

    public String getSubscriptionHeading() {
        scrollIntoView(subscriptionHeading);
        return getText(subscriptionHeading);
    }

    public String getSubscriptionSuccessMessage() {
        return getText(successAlert);
    }
}
