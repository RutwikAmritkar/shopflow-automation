package com.shopflow.pages;

import com.shopflow.models.CartItem;
import com.shopflow.models.ProductData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the shopping cart page returning structured CartItem models.
 */
public class CartPage extends BasePage {

    private final By cartTable = By.id("cart_info_table");
    private final By emptyCartBanner = By.id("empty_cart");
    private final By cartRows = By.cssSelector("#cart_info_table tbody tr");
    private final By proceedToCheckoutButton = By.cssSelector("a.check_out");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        navigateTo("/view_cart");
        waitUntilLoaded();
        return this;
    }

    public int itemCount() {
        waitUntilLoaded();
        return driver.findElements(cartRows).size();
    }

    public boolean isEmpty() {
        waitUntilLoaded();
        return driver.findElements(cartRows).isEmpty();
    }

    public List<CartItem> getCartItems() {
        waitUntilLoaded();
        List<WebElement> rows = driver.findElements(cartRows);
        List<CartItem> items = new ArrayList<>(rows.size());
        for (WebElement row : rows) {
            String name = row.findElement(By.cssSelector(".cart_description h4 a")).getText().trim();
            BigDecimal unitPrice = ProductData.parsePrice(
                    row.findElement(By.cssSelector(".cart_price p")).getText());
            int qty = Integer.parseInt(
                    row.findElement(By.cssSelector(".cart_quantity button")).getText().trim());
            BigDecimal total = ProductData.parsePrice(
                    row.findElement(By.cssSelector(".cart_total_price")).getText());
            items.add(new CartItem(name, unitPrice, qty, total));
        }
        return items;
    }

    public CheckoutPage proceedToCheckout() {
        click(proceedToCheckoutButton);
        return new CheckoutPage(driver);
    }

    private void waitUntilLoaded() {
        new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds))
                .until(ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(cartTable),
                        ExpectedConditions.visibilityOfElementLocated(emptyCartBanner)
                ));
    }
}
