package com.shopflow.steps;

import com.shopflow.context.ScenarioContext;
import com.shopflow.driver.DriverFactory;
import com.shopflow.models.AddressData;
import com.shopflow.models.UserData;
import com.shopflow.pages.CheckoutPage;
import com.shopflow.pages.OrderConfirmationPage;
import com.shopflow.utils.TestDataFactory;
import com.shopflow.workflows.CheckoutWorkflow;
import com.shopflow.workflows.ShoppingWorkflow;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckoutSteps {

    private final ScenarioContext scenarioContext;
    private final ShoppingWorkflow shoppingWorkflow;
    private final CheckoutWorkflow checkoutWorkflow;

    public CheckoutSteps(
            ScenarioContext scenarioContext,
            ShoppingWorkflow shoppingWorkflow,
            CheckoutWorkflow checkoutWorkflow) {
        this.scenarioContext = scenarioContext;
        this.shoppingWorkflow = shoppingWorkflow;
        this.checkoutWorkflow = checkoutWorkflow;
    }

    @When("I add product {string} to the cart and proceed to checkout")
    public void i_add_product_and_proceed_to_checkout(String productName) {
        shoppingWorkflow.searchAndAddProduct(productName);
        checkoutWorkflow.openCheckoutFromCart();
    }

    @Then("the checkout page should display my delivery and billing addresses")
    public void the_checkout_page_should_display_addresses() {
        UserData user = scenarioContext.get("registeredUser", UserData.class)
                .orElseThrow(() -> new IllegalStateException("No registered user in ScenarioContext"));
        CheckoutPage checkoutPage = new CheckoutPage(DriverFactory.getDriver());
        assertThat(checkoutPage.isCheckoutLoaded())
                .as("Expected checkout page to load delivery and order summary")
                .isTrue();

        AddressData delivery = checkoutPage.getDeliveryAddress();
        AddressData billing = checkoutPage.getBillingAddress();
        assertThat(delivery.fullName()).contains(user.firstName());
        assertThat(billing.fullName()).contains(user.firstName());
        assertThat(checkoutPage.getOrderTotal()).isPositive();
    }

    @When("I submit the order with comment {string} and synthetic payment")
    public void i_submit_order_with_synthetic_payment(String comment) {
        UserData user = scenarioContext.get("registeredUser", UserData.class)
                .orElseThrow(() -> new IllegalStateException("No registered user in ScenarioContext"));
        checkoutWorkflow.completeOrder(comment, TestDataFactory.syntheticPayment(user.fullName()));
    }

    @Then("the order confirmation should be displayed")
    public void the_order_confirmation_should_be_displayed() {
        OrderConfirmationPage confirmation = new OrderConfirmationPage(DriverFactory.getDriver());
        assertThat(confirmation.isOrderConfirmed())
                .as("Expected order placed confirmation heading")
                .isTrue();
    }
}
