package com.shopflow.steps.hybrid;

import com.shopflow.api.models.response.ProductResponse;
import com.shopflow.api.models.response.UserDetailsResponse;
import com.shopflow.assertions.crosslayer.AccountConsistencyAssertions;
import com.shopflow.assertions.crosslayer.MonetaryAssertions;
import com.shopflow.assertions.crosslayer.ProductConsistencyAssertions;
import com.shopflow.context.ScenarioContext;
import com.shopflow.driver.DriverFactory;
import com.shopflow.models.CartItem;
import com.shopflow.models.ProductData;
import com.shopflow.models.UserData;
import com.shopflow.pages.AccountPage;
import com.shopflow.pages.CheckoutPage;
import com.shopflow.pages.LoginPage;
import com.shopflow.pages.OrderConfirmationPage;
import com.shopflow.pages.RegistrationPage;
import com.shopflow.utils.TestDataFactory;
import com.shopflow.workflows.hybrid.HybridAccountWorkflow;
import com.shopflow.workflows.hybrid.HybridAuthenticationWorkflow;
import com.shopflow.workflows.hybrid.HybridCheckoutWorkflow;
import com.shopflow.workflows.hybrid.HybridProductWorkflow;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class HybridSteps {

    private final ScenarioContext context;
    private final HybridAuthenticationWorkflow hybridAuth;
    private final HybridAccountWorkflow hybridAccount;
    private final HybridProductWorkflow hybridProduct;
    private final HybridCheckoutWorkflow hybridCheckout;

    private List<CartItem> cartItems;
    private List<String> uiSearchNames;

    public HybridSteps(
            ScenarioContext context,
            HybridAuthenticationWorkflow hybridAuth,
            HybridAccountWorkflow hybridAccount,
            HybridProductWorkflow hybridProduct) {
        this.context = context;
        this.hybridAuth = hybridAuth;
        this.hybridAccount = hybridAccount;
        this.hybridProduct = hybridProduct;
        this.hybridCheckout = new HybridCheckoutWorkflow(context, hybridAuth, hybridProduct);
    }

    @Given("a registered customer exists through the account API")
    public void a_registered_customer_exists_through_the_account_api() {
        hybridAuth.provisionCustomer();
    }

    @Given("the customer's credentials are accepted by the authentication API")
    public void the_customers_credentials_are_accepted_by_the_authentication_api() {
        hybridAuth.verifyCredentialsViaApi(context.getProvisionedUser());
    }

    @Given("the account is successfully deleted through the API")
    public void the_account_is_successfully_deleted_through_the_api() {
        hybridAccount.deleteProvisionedAccountViaApi();
    }

    @Given("unique customer registration data is available")
    public void unique_customer_registration_data_is_available() {
        UserData user = TestDataFactory.randomUser();
        context.setProvisionedUser(user);
    }

    @Given("the customer's supported account information is updated through the API")
    public void the_customers_supported_account_information_is_updated_through_the_api() {
        UserData original = context.getProvisionedUser();
        hybridAccount.updateProvisionedCustomerFirstNameAndAddress("UpdatedHybrid", original.address());
    }

    @Given("the customer is authenticated in the web application")
    public void the_customer_is_authenticated_in_the_web_application() {
        boolean loggedIn = hybridAuth.loginThroughUi(context.getProvisionedUser());
        assertThat(loggedIn).as("Expected API-provisioned customer to log in via UI").isTrue();
    }

    @Given("product {string} is retrieved through the products API")
    @Given("product {string} is selected using the products API")
    public void product_is_retrieved_through_the_products_api(String productName) {
        hybridProduct.fetchProductByNameFromApi(productName);
    }

    @Given("product search results for {string} are retrieved through the search API")
    public void product_search_results_are_retrieved_through_the_search_api(String term) {
        hybridProduct.searchProductsViaApi(term);
    }

    @When("the customer logs in through the web application")
    @When("the customer attempts to log in through the web application")
    public void the_customer_logs_in_through_the_web_application() {
        hybridAuth.loginThroughUi(context.getProvisionedUser());
    }

    @When("the customer completes registration through the web application")
    public void the_customer_completes_registration_through_the_web_application() {
        UserData user = context.getProvisionedUser();
        RegistrationPage regPage = new LoginPage(DriverFactory.getDriver())
                .open()
                .startSignup(user.fullName(), user.email());
        AccountPage accountPage = regPage.registerUser(user);
        if (accountPage.isAccountCreated()) {
            hybridAccount.registerUiAccountOwnership(user);
        }
    }

    @When("the customer deletes the account through the web application")
    public void the_customer_deletes_the_account_through_the_web_application() {
        hybridAccount.deleteAccountThroughUi();
    }

    @When("the customer opens the corresponding product in the web application")
    public void the_customer_opens_the_corresponding_product_in_the_web_application() {
        hybridProduct.openProductDetailsInUi(context.getSelectedApiProduct().name());
    }

    @When("the customer searches for the same product term in the web application")
    public void the_customer_searches_for_the_same_product_term_in_the_web_application() {
        uiSearchNames = hybridProduct.searchProductsInUi(context.getSearchTerm());
    }

    @When("adds the selected product to the shopping cart")
    public void adds_the_selected_product_to_the_shopping_cart() {
        cartItems = hybridCheckout.addSelectedProductAndOpenCart();
    }

    @When("proceeds to hybrid checkout")
    public void proceeds_to_hybrid_checkout() {
        hybridCheckout.proceedToCheckout();
    }

    @When("the customer completes the simulated payment")
    public void the_customer_completes_the_simulated_payment() {
        UserData user = context.getProvisionedUser();
        hybridCheckout.completeOrder(
                "Hybrid API-provisioned checkout order",
                TestDataFactory.syntheticPayment(user.fullName()));
    }

    @Then("the customer should be authenticated")
    public void the_customer_should_be_authenticated() {
        assertThat(hybridAuth.getLoggedInUiUserName())
                .as("Customer should be authenticated in UI header")
                .isNotBlank();
    }

    @Then("the displayed customer identity should match the provisioned account")
    public void the_displayed_customer_identity_should_match_the_provisioned_account() {
        assertThat(hybridAuth.getLoggedInUiUserName())
                .as("UI header identity should match API-provisioned customer")
                .isEqualToIgnoringCase(context.getProvisionedUser().fullName());
    }

    @Then("the authentication attempt should be rejected")
    public void the_authentication_attempt_should_be_rejected() {
        String error = new LoginPage(DriverFactory.getDriver()).getLoginErrorMessage();
        assertThat(error).contains("Your email or password is incorrect!");
    }

    @Then("the customer should remain unauthenticated")
    public void the_customer_should_remain_unauthenticated() {
        assertThat(new LoginPage(DriverFactory.getDriver()).isLoginFormDisplayed()).isTrue();
    }

    @Then("the account creation confirmation should be displayed")
    public void the_account_creation_confirmation_should_be_displayed() {
        assertThat(new AccountPage(DriverFactory.getDriver()).isAccountCreated()).isTrue();
    }

    @Then("the account API should return the registered customer details")
    public void the_account_api_should_return_the_registered_customer_details() {
        hybridAccount.fetchAccountFromApi(context.getProvisionedUser().email());
    }

    @Then("the returned account details should match the registration data")
    public void the_returned_account_details_should_match_the_registration_data() {
        UserDetailsResponse.UserProfile apiProfile = context.getApiUserProfile();
        AccountConsistencyAssertions.assertApiProfileMatchesUserData(apiProfile, context.getProvisionedUser());
    }

    @Then("the displayed customer information should reflect the supported updates")
    public void the_displayed_customer_information_should_reflect_the_supported_updates() {
        assertThat(hybridAuth.getLoggedInUiUserName())
                .as("UI header should reflect updated first name")
                .contains("UpdatedHybrid");
    }

    @Then("the account deletion confirmation should be displayed")
    public void the_account_deletion_confirmation_should_be_displayed() {
        assertThat(new AccountPage(DriverFactory.getDriver()).isAccountDeleted()).isTrue();
    }

    @Then("the account API should confirm that the customer no longer exists")
    public void the_account_api_should_confirm_that_the_customer_no_longer_exists() {
        int code = hybridAccount.fetchAccountStatusCodeFromApi(context.getProvisionedUser().email());
        assertThat(code).as("Expected API responseCode 404 after UI deletion").isEqualTo(404);
    }

    @Then("the displayed product information should match the API product information")
    public void the_displayed_product_information_should_match_the_api_product_information() {
        ProductConsistencyAssertions.assertUiProductMatchesApi(
                context.getSelectedUiProduct(), context.getSelectedApiProduct());
    }

    @Then("the supported search results should be consistent across both layers")
    public void the_supported_search_results_should_be_consistent_across_both_layers() {
        List<String> apiNames = context.getApiSearchResults().stream()
                .map(ProductResponse::name)
                .toList();
        assertThat(uiSearchNames)
                .as("UI search result count should match API search result count")
                .hasSize(apiNames.size());
        for (String apiName : apiNames) {
            assertThat(uiSearchNames)
                    .as("UI search results should include API product '%s'", apiName)
                    .anyMatch(uiName -> uiName.equalsIgnoreCase(apiName)
                            || uiName.toLowerCase().startsWith(apiName.toLowerCase()));
        }
    }

    @Then("the cart and order summary should match the expected product details")
    public void the_cart_and_order_summary_should_match_the_expected_product_details() {
        ProductResponse apiProduct = context.getSelectedApiProduct();
        BigDecimal expectedPrice = ProductData.parsePrice(apiProduct.price());
        assertThat(cartItems).hasSize(1);
        CartItem item = cartItems.get(0);
        assertThat(item.productName()).isEqualToIgnoringCase(apiProduct.name());
        assertThat(item.unitPrice()).isEqualByComparingTo(expectedPrice);
        MonetaryAssertions.assertLineTotalMatches(item);
        MonetaryAssertions.assertOrderTotalMatches(
                expectedPrice, new CheckoutPage(DriverFactory.getDriver()).getOrderTotal());
    }

    @Then("the delivery and billing addresses should match the provisioned customer")
    public void the_delivery_and_billing_addresses_should_match_the_provisioned_customer() {
        CheckoutPage checkout = new CheckoutPage(DriverFactory.getDriver());
        UserData expected = context.getProvisionedUser();
        AccountConsistencyAssertions.assertUiAddressMatchesUserData(checkout.getDeliveryAddress(), expected);
        AccountConsistencyAssertions.assertUiAddressMatchesUserData(checkout.getBillingAddress(), expected);
    }

    @Then("the hybrid order confirmation should be displayed")
    public void the_hybrid_order_confirmation_should_be_displayed() {
        assertThat(new OrderConfirmationPage(DriverFactory.getDriver()).isOrderConfirmed()).isTrue();
    }
}
