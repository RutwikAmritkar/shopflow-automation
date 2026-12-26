package com.shopflow.pages;

import com.shopflow.components.FooterComponent;
import com.shopflow.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the ShopFlow homepage.
 */
public class HomePage extends BasePage {

    private final By logo = By.cssSelector(".logo");
    private final HeaderComponent header;
    private final FooterComponent footer;

    public HomePage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.footer = new FooterComponent(driver);
    }

    public HomePage open() {
        navigateTo("/");
        return this;
    }

    public String title() {
        return driver.getTitle();
    }

    public boolean isLogoDisplayed() {
        return isDisplayed(logo);
    }

    public HeaderComponent header() {
        return header;
    }

    public FooterComponent footer() {
        return footer;
    }
}
