package com.shopflow.workflows;

import com.shopflow.components.HeaderComponent;
import com.shopflow.driver.DriverFactory;
import com.shopflow.pages.LoginPage;

/**
 * Facade coordinating authentication navigation, login, and logout across pages.
 */
public class AuthenticationWorkflow {

    public LoginPage openLoginPage() {
        return new LoginPage(DriverFactory.getDriver()).open();
    }

    public boolean login(String email, String password) {
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver());
        loginPage.loginWithCredentials(email, password);
        return new HeaderComponent(DriverFactory.getDriver()).isLoggedIn();
    }

    public boolean isAuthenticated() {
        return new HeaderComponent(DriverFactory.getDriver()).isLoggedIn();
    }

    public void logout() {
        new HeaderComponent(DriverFactory.getDriver()).logout();
    }
}
