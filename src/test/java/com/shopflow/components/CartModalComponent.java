package com.shopflow.components;

import com.shopflow.pages.BasePage;
import com.shopflow.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Reusable modal component displayed after adding a product to the cart.
 */
public class CartModalComponent extends BasePage {

    private final By modalContainer = By.id("cartModal");
    private final By addedMessage = By.cssSelector("#cartModal .modal-title");
    private final By viewCartLink = By.cssSelector("#cartModal a[href='/view_cart']");
    private final By continueShoppingButton = By.cssSelector("#cartModal button.close-modal");

    public CartModalComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return super.isDisplayed(modalContainer);
    }

    public String getConfirmationTitle() {
        return getText(addedMessage);
    }

    public void clickViewCart() {
        click(viewCartLink);
    }

    public void clickContinueShopping() {
        click(continueShoppingButton);
        WaitUtils.waitForInvisibility(driver, modalContainer, explicitWaitSeconds);
    }
}
