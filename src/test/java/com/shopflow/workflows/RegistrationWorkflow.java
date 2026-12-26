package com.shopflow.workflows;

import com.shopflow.driver.DriverFactory;
import com.shopflow.models.UserData;
import com.shopflow.pages.AccountPage;
import com.shopflow.pages.HomePage;
import com.shopflow.pages.LoginPage;
import com.shopflow.pages.RegistrationPage;

/**
 * Facade coordinating end-to-end user registration across LoginPage, RegistrationPage, and AccountPage.
 */
public class RegistrationWorkflow {

    public HomePage registerAndContinue(UserData user) {
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open();
        RegistrationPage registrationPage = loginPage.startSignup(user.fullName(), user.email());
        AccountPage accountPage = registrationPage.registerUser(user);
        if (!accountPage.isAccountCreated()) {
            throw new IllegalStateException("Account creation confirmation was not displayed for " + user);
        }
        return accountPage.clickContinue();
    }
}
