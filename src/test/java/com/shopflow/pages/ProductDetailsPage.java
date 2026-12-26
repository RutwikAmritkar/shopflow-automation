package com.shopflow.pages;

import com.shopflow.components.CartModalComponent;
import com.shopflow.models.ProductData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

/**
 * Page Object for an individual product's detail view.
 */
public class ProductDetailsPage extends BasePage {

    private final By productName = By.cssSelector(".product-information h2");
    private final By productCategory = By.xpath("//div[@class='product-information']/p[contains(.,'Category:')]");
    private final By productPrice = By.cssSelector(".product-information span span");
    private final By productBrand = By.xpath("//div[@class='product-information']/p[contains(.,'Brand:')]");
    private final By quantityInput = By.id("quantity");
    private final By addToCartButton = By.cssSelector("button.cart");
    private final CartModalComponent cartModal;

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
        this.cartModal = new CartModalComponent(driver);
    }

    public ProductData getProductData() {
        String name = getText(productName);
        BigDecimal price = ProductData.parsePrice(getText(productPrice));
        String category = getText(productCategory).replace("Category:", "").trim();
        String brand = getText(productBrand).replace("Brand:", "").trim();
        return new ProductData("", name, price, category, brand);
    }

    public ProductDetailsPage setQuantity(int quantity) {
        type(quantityInput, String.valueOf(quantity));
        return this;
    }

    public CartPage addToCartAndViewCart() {
        click(addToCartButton);
        if (!cartModal.isDisplayed()) {
            throw new IllegalStateException("Cart modal did not appear from ProductDetailsPage");
        }
        cartModal.clickViewCart();
        return new CartPage(driver);
    }
}
