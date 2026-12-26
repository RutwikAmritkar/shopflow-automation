package com.shopflow.steps;

import com.shopflow.components.HeaderComponent;
import com.shopflow.context.ScenarioContext;
import com.shopflow.driver.DriverFactory;
import com.shopflow.models.UserData;
import com.shopflow.pages.AccountPage;
import com.shopflow.pages.LoginPage;
import com.shopflow.utils.TestDataFactory;
import com.shopflow.workflows.AuthenticationWorkflow;
import com.shopflow.workflows.RegistrationWorkflow;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class RegistrationSteps {

    private static final String USER_KEY = "registeredUser";

    private final ScenarioContext scenarioContext;
    private final RegistrationWorkflow registrationWorkflow;
    private final AuthenticationWorkflow authWorkflow;

    public RegistrationSteps(
            ScenarioContext scenarioContext,
            RegistrationWorkflow registrationWorkflow,
            AuthenticationWorkflow authWorkflow) {
        this.scenarioContext = scenarioContext;
        this.registrationWorkflow = registrationWorkflow;
        this.authWorkflow = authWorkflow;
    }

    @When("I register a new dynamic user account")
    @Given("I register and remain logged in as a new customer")
    public void i_register_a_new_dynamic_user_account() {
        UserData user = TestDataFactory.randomUser();
        scenarioContext.set(USER_KEY, user);
        registrationWorkflow.registerAndContinue(user);
    }

    @Given("a newly registered and logged-out user exists")
    public void a_newly_registered_and_logged_out_user_exists() {
        i_register_a_new_dynamic_user_account();
        authWorkflow.logout();
    }

    @When("I attempt to sign up again using the existing user's email")
    public void i_attempt_to_sign_up_again_using_existing_email() {
        UserData existing = scenarioContext.get(USER_KEY, UserData.class)
                .orElseThrow(() -> new IllegalStateException("No registered user in ScenarioContext"));
        new LoginPage(DriverFactory.getDriver())
                .open()
                .startSignup(existing.fullName(), existing.email());
    }

    @Then("I should be logged in as the newly registered user")
    public void i_should_be_logged_in_as_the_newly_registered_user() {
        UserData user = scenarioContext.get(USER_KEY, UserData.class)
                .orElseThrow(() -> new IllegalStateException("No registered user in ScenarioContext"));
        HeaderComponent header = new HeaderComponent(DriverFactory.getDriver());
        assertThat(header.isLoggedIn())
                .as("Expected newly registered user to be logged in")
                .isTrue();
        assertThat(header.getLoggedInUserName())
                .as("Logged-in banner should display registered user's name")
                .isEqualToIgnoringCase(user.fullName());
    }

    @Then("I should see the signup error {string}")
    public void i_should_see_the_signup_error(String expectedError) {
        String actual = new LoginPage(DriverFactory.getDriver()).getSignupErrorMessage();
        assertThat(actual)
                .as("Expected duplicate email signup error")
                .contains(expectedError);
    }

    @Then("I delete the registered user account cleanly")
    public void i_delete_the_registered_user_account_cleanly() {
        new HeaderComponent(DriverFactory.getDriver()).deleteAccount();
        AccountPage accountPage = new AccountPage(DriverFactory.getDriver());
        assertThat(accountPage.isAccountDeleted())
                .as("Expected account deletion confirmation banner")
                .isTrue();
        accountPage.clickContinue();
    }

    @Then("I clean up the existing user account")
    public void i_clean_up_the_existing_user_account() {
        UserData user = scenarioContext.get(USER_KEY, UserData.class)
                .orElseThrow(() -> new IllegalStateException("No registered user in ScenarioContext"));
        boolean loggedIn = authWorkflow.login(user.email(), user.password());
        assertThat(loggedIn).as("Expected cleanup login to succeed").isTrue();
        i_delete_the_registered_user_account_cleanly();
    }
}
