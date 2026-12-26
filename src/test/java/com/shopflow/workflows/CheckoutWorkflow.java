package com.shopflow.workflows;

import com.shopflow.driver.DriverFactory;
import com.shopflow.models.PaymentData;
import com.shopflow.pages.CartPage;
import com.shopflow.pages.CheckoutPage;
import com.shopflow.pages.OrderConfirmationPage;
import com.shopflow.pages.PaymentPage;

/**
 * Facade coordinating checkout review, payment submission, and order confirmation.
 */
public class CheckoutWorkflow {

    public CheckoutPage openCheckoutFromCart() {
        return new CartPage(DriverFactory.getDriver())
                .open()
                .proceedToCheckout();
    }

    public OrderConfirmationPage completeOrder(String comment, PaymentData payment) {
        CheckoutPage checkoutPage = new CheckoutPage(DriverFactory.getDriver());
        if (comment != null && !comment.isBlank()) {
            checkoutPage.enterOrderComment(comment);
        }
        PaymentPage paymentPage = checkoutPage.placeOrder();
        return paymentPage.submitPayment(payment);
    }
}
