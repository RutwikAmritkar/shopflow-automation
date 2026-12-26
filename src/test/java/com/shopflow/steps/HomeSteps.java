package com.shopflow.steps;

import com.shopflow.driver.DriverFactory;
import com.shopflow.pages.HomePage;
import com.shopflow.utils.TestDataFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class HomeSteps {

    private HomePage homePage() {
        return new HomePage(DriverFactory.getDriver());
    }

    @Given("I open the ShopFlow homepage")
    public void i_open_the_shopflow_homepage() {
        homePage().open();
    }

    @Then("I should see the homepage")
    public void i_should_see_the_homepage() {
        String title = homePage().title();
        assertThat(title)
                .as("Homepage title should identify Automation Exercise")
                .containsIgnoringCase("automation exercise");
    }

    @Then("the homepage logo should be displayed")
    public void the_homepage_logo_should_be_displayed() {
        assertThat(homePage().isLogoDisplayed())
                .as("Expected ShopFlow homepage logo to be visible")
                .isTrue();
    }

    @When("I subscribe to the newsletter with a dynamic email")
    public void i_subscribe_to_the_newsletter_with_a_dynamic_email() {
        homePage().footer().subscribe(TestDataFactory.uniqueEmail("newsletter"));
    }

    @Then("I should see the subscription confirmation {string}")
    public void i_should_see_the_subscription_confirmation(String expectedMessage) {
        String actual = homePage().footer().getSubscriptionSuccessMessage();
        assertThat(actual)
                .as("Expected newsletter subscription confirmation")
                .contains(expectedMessage);
    }
}
