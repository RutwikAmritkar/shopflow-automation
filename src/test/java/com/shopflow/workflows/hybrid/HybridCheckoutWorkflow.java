package com.shopflow.workflows.hybrid;

import com.shopflow.api.models.response.ProductResponse;
import com.shopflow.context.ScenarioContext;
import com.shopflow.models.CartItem;
import com.shopflow.models.PaymentData;
import com.shopflow.models.UserData;
import com.shopflow.pages.CheckoutPage;
import com.shopflow.pages.OrderConfirmationPage;
import com.shopflow.workflows.CheckoutWorkflow;
import com.shopflow.workflows.ShoppingWorkflow;

import java.util.List;

/**
 * Hybrid facade combining API customer/product provisioning with Selenium checkout.
 */
public class HybridCheckoutWorkflow {

    private final ScenarioContext scenarioContext;
    private final HybridAuthenticationWorkflow hybridAuth;
    private final HybridProductWorkflow hybridProduct;
    private final ShoppingWorkflow shoppingWorkflow;
    private final CheckoutWorkflow checkoutWorkflow;

    public HybridCheckoutWorkflow(
            ScenarioContext scenarioContext,
            HybridAuthenticationWorkflow hybridAuth,
            HybridProductWorkflow hybridProduct) {
        this.scenarioContext = scenarioContext;
        this.hybridAuth = hybridAuth;
        this.hybridProduct = hybridProduct;
        this.shoppingWorkflow = new ShoppingWorkflow();
        this.checkoutWorkflow = new CheckoutWorkflow();
    }

    public UserData provisionCustomerAndSelectProduct(String productName) {
        UserData user = hybridAuth.provisionCustomer();
        ProductResponse apiProduct = hybridProduct.fetchProductByNameFromApi(productName);
        scenarioContext.setSelectedApiProduct(apiProduct);
        return user;
    }

    public List<CartItem> addSelectedProductAndOpenCart() {
        return shoppingWorkflow.searchAndAddProduct(scenarioContext.getSelectedApiProduct().name());
    }

    public CheckoutPage proceedToCheckout() {
        return checkoutWorkflow.openCheckoutFromCart();
    }

    public OrderConfirmationPage completeOrder(String comment, PaymentData payment) {
        return checkoutWorkflow.completeOrder(comment, payment);
    }
}
