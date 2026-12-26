package com.shopflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the combined Login and New User Signup page.
 */
public class LoginPage extends BasePage {

    private final By loginHeader = By.cssSelector("div.login-form");
    private final By loginEmailInput = By.cssSelector("input[data-qa='login-email']");
    private final By loginPasswordInput = By.cssSelector("input[data-qa='login-password']");
    private final By loginButton = By.cssSelector("button[data-qa='login-button']");
    private final By loginErrorMessage = By.cssSelector("div.login-form form p");

    private final By signupNameInput = By.cssSelector("input[data-qa='signup-name']");
    private final By signupEmailInput = By.cssSelector("input[data-qa='signup-email']");
    private final By signupButton = By.cssSelector("button[data-qa='signup-button']");
    private final By signupErrorMessage = By.cssSelector("div.signup-form form p");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        navigateTo("/login");
        return this;
    }

    public boolean isLoginFormDisplayed() {
        return isDisplayed(loginHeader);
    }

    public void loginWithCredentials(String email, String password) {
        type(loginEmailInput, email);
        typeSensitive(loginPasswordInput, password);
        click(loginButton);
    }

    public String getLoginErrorMessage() {
        return getText(loginErrorMessage);
    }

    public RegistrationPage startSignup(String name, String email) {
        type(signupNameInput, name);
        type(signupEmailInput, email);
        click(signupButton);
        return new RegistrationPage(driver);
    }

    public String getSignupErrorMessage() {
        return getText(signupErrorMessage);
    }
}
