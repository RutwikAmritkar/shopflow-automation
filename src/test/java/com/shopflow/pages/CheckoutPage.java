package com.shopflow.pages;

import com.shopflow.components.AddressComponent;
import com.shopflow.models.AddressData;
import com.shopflow.models.ProductData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

/**
 * Page Object for the order checkout review page.
 */
public class CheckoutPage extends BasePage {

    private final By deliveryAddressBox = By.id("address_delivery");
    private final By billingAddressBox = By.id("address_invoice");
    private final By orderSummaryTable = By.id("cart_info");
    private final By totalAmountCell = By.xpath(
            "//tr[td/h4/b[contains(.,'Total Amount')]]//p[@class='cart_total_price']");
    private final By commentTextarea = By.cssSelector("textarea[name='message']");
    private final By placeOrderButton = By.cssSelector("a[href='/payment']");

    private final AddressComponent deliveryAddress;
    private final AddressComponent billingAddress;

    public CheckoutPage(WebDriver driver) {
        super(driver);
        this.deliveryAddress = new AddressComponent(driver, deliveryAddressBox);
        this.billingAddress = new AddressComponent(driver, billingAddressBox);
    }

    public CheckoutPage open() {
        navigateTo("/checkout");
        return this;
    }

    public boolean isCheckoutLoaded() {
        return deliveryAddress.isDisplayed() && isDisplayed(orderSummaryTable);
    }

    public AddressData getDeliveryAddress() {
        return deliveryAddress.getAddressData();
    }

    public AddressData getBillingAddress() {
        return billingAddress.getAddressData();
    }

    public BigDecimal getOrderTotal() {
        return ProductData.parsePrice(getText(totalAmountCell));
    }

    public CheckoutPage enterOrderComment(String comment) {
        type(commentTextarea, comment);
        return this;
    }

    public PaymentPage placeOrder() {
        scrollIntoView(placeOrderButton);
        click(placeOrderButton);
        if (driver.getCurrentUrl().contains("google_vignette")) {
            log.debug("Dismissing Google Vignette ad redirect by navigating to /payment");
            navigateTo("/payment");
        }
        return new PaymentPage(driver);
    }
}
