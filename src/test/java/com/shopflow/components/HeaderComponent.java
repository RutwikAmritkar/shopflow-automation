package com.shopflow.components;

import com.shopflow.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Reusable top navigation bar component shared across ShopFlow pages.
 */
public class HeaderComponent extends BasePage {

    private final By homeLink = By.cssSelector("ul.navbar-nav a[href='/']");
    private final By productsLink = By.cssSelector("ul.navbar-nav a[href='/products']");
    private final By cartLink = By.cssSelector("ul.navbar-nav a[href='/view_cart']");
    private final By loginLink = By.cssSelector("ul.navbar-nav a[href='/login']");
    private final By logoutLink = By.cssSelector("ul.navbar-nav a[href='/logout']");
    private final By deleteAccountLink = By.cssSelector("ul.navbar-nav a[href='/delete_account']");
    private final By contactUsLink = By.cssSelector("ul.navbar-nav a[href='/contact_us']");
    private final By loggedInUserBanner = By.xpath("//a[contains(.,'Logged in as')]");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public void goToHome() {
        click(homeLink);
    }

    public void goToProducts() {
        click(productsLink);
    }

    public void goToCart() {
        click(cartLink);
    }

    public void goToLogin() {
        click(loginLink);
    }

    public void goToContactUs() {
        click(contactUsLink);
    }

    public void logout() {
        click(logoutLink);
    }

    public void deleteAccount() {
        click(deleteAccountLink);
    }

    public boolean isLoggedIn() {
        return isDisplayed(logoutLink) && isDisplayed(loggedInUserBanner);
    }

    public String getLoggedInUserName() {
        String text = getText(loggedInUserBanner);
        return text.replace("Logged in as", "").trim();
    }
}
