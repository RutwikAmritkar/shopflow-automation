package com.shopflow.components;

import com.shopflow.models.ProductData;
import com.shopflow.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;

/**
 * Scoped component representing a single product card inside the catalog grid.
 */
public class ProductCardComponent extends BasePage {

    private static final By NAME_LOCATOR = By.cssSelector(".productinfo p");
    private static final By PRICE_LOCATOR = By.cssSelector(".productinfo h2");
    private static final By ADD_TO_CART_LOCATOR = By.cssSelector(".productinfo a.add-to-cart");
    private static final By VIEW_PRODUCT_LOCATOR = By.cssSelector(".choose a");

    private final WebElement root;

    public ProductCardComponent(WebDriver driver, WebElement root) {
        super(driver);
        this.root = root;
    }

    public String getName() {
        return root.findElement(NAME_LOCATOR).getText().trim();
    }

    public BigDecimal getPrice() {
        String raw = root.findElement(PRICE_LOCATOR).getText().trim();
        return ProductData.parsePrice(raw);
    }

    public ProductData toProductData() {
        WebElement addBtn = root.findElement(ADD_TO_CART_LOCATOR);
        String productId = addBtn.getDomAttribute("data-product-id");
        return new ProductData(productId, getName(), getPrice(), "", "");
    }

    public void addToCart() {
        WebElement addButton = root.findElement(ADD_TO_CART_LOCATOR);
        scrollIntoView(addButton);
        addButton.click();
    }

    public void openDetails() {
        WebElement viewLink = root.findElement(VIEW_PRODUCT_LOCATOR);
        scrollIntoView(viewLink);
        viewLink.click();
    }
}
