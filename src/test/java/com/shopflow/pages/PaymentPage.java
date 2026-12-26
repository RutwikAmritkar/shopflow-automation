package com.shopflow.pages;

import com.shopflow.models.PaymentData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the payment submission page.
 */
public class PaymentPage extends BasePage {

    private final By nameOnCardInput = By.cssSelector("input[data-qa='name-on-card']");
    private final By cardNumberInput = By.cssSelector("input[data-qa='card-number']");
    private final By cvcInput = By.cssSelector("input[data-qa='cvc']");
    private final By expiryMonthInput = By.cssSelector("input[data-qa='expiry-month']");
    private final By expiryYearInput = By.cssSelector("input[data-qa='expiry-year']");
    private final By payAndConfirmButton = By.cssSelector("button[data-qa='pay-button']");

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    public OrderConfirmationPage submitPayment(PaymentData payment) {
        type(nameOnCardInput, payment.cardholderName());
        typeSensitive(cardNumberInput, payment.cardNumber());
        typeSensitive(cvcInput, payment.cvc());
        type(expiryMonthInput, payment.expiryMonth());
        type(expiryYearInput, payment.expiryYear());
        scrollIntoView(payAndConfirmButton);
        click(payAndConfirmButton);
        return new OrderConfirmationPage(driver);
    }
}
