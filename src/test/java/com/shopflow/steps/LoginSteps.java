package com.shopflow.steps;

import com.shopflow.driver.DriverFactory;
import com.shopflow.pages.LoginPage;
import com.shopflow.workflows.AuthenticationWorkflow;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginSteps {

    private final AuthenticationWorkflow authWorkflow;

    public LoginSteps(AuthenticationWorkflow authWorkflow) {
        this.authWorkflow = authWorkflow;
    }

    @Given("I open the login page")
    public void i_open_the_login_page() {
        authWorkflow.openLoginPage();
    }

    @Then("I should see the login form")
    public void i_should_see_the_login_form() {
        boolean displayed = new LoginPage(DriverFactory.getDriver()).isLoginFormDisplayed();
        assertThat(displayed)
                .as("Expected login form to be displayed")
                .isTrue();
    }

    @When("I login with email {string} and password {string}")
    public void i_login_with_email_and_password(String email, String password) {
        authWorkflow.login(email, password);
    }

    @Then("I should see the login error {string}")
    public void i_should_see_the_login_error(String expectedError) {
        String actual = new LoginPage(DriverFactory.getDriver()).getLoginErrorMessage();
        assertThat(actual)
                .as("Expected login validation error message")
                .contains(expectedError);
    }
}
