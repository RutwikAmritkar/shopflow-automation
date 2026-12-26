package com.shopflow.pages;

import com.shopflow.components.CartModalComponent;
import com.shopflow.components.ProductCardComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for the ShopFlow products catalog and search results page.
 */
public class ProductsPage extends BasePage {

    private final By productsHeading = By.cssSelector(".features_items h2.title");
    private final By searchInput = By.id("search_product");
    private final By searchButton = By.id("submit_search");
    private final By productCards = By.cssSelector(".features_items .product-image-wrapper");
    private final CartModalComponent cartModal;

    public ProductsPage(WebDriver driver) {
        super(driver);
        this.cartModal = new CartModalComponent(driver);
    }

    public ProductsPage open() {
        navigateTo("/products");
        waitForVisible(productsHeading);
        return this;
    }

    public ProductsPage searchForProduct(String productName) {
        type(searchInput, productName);
        click(searchButton);
        waitForVisible(productsHeading);
        return this;
    }

    public List<ProductCardComponent> getProductCards() {
        waitForVisible(productsHeading);
        List<WebElement> cards = driver.findElements(productCards);
        return cards.stream()
                .map(card -> new ProductCardComponent(driver, card))
                .toList();
    }

    public void addFirstProductToCart() {
        List<ProductCardComponent> cards = getProductCards();
        if (cards.isEmpty()) {
            throw new IllegalStateException("No products found on products page");
        }
        cards.get(0).addToCart();
        assertCartModalVisible();
    }

    public void addProductToCart(String productName) {
        findProductCard(productName).addToCart();
        assertCartModalVisible();
    }

    public ProductDetailsPage openProductDetails(String productName) {
        findProductCard(productName).openDetails();
        return new ProductDetailsPage(driver);
    }

    private ProductCardComponent findProductCard(String productName) {
        return getProductCards().stream()
                .filter(card -> card.getName().equalsIgnoreCase(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Product not found: " + productName));
    }

    public CartPage viewCartFromModal() {
        cartModal.clickViewCart();
        return new CartPage(driver);
    }

    public void continueShoppingFromModal() {
        cartModal.clickContinueShopping();
    }

    private void assertCartModalVisible() {
        if (!cartModal.isDisplayed()) {
            throw new IllegalStateException("Cart confirmation modal did not appear after adding product");
        }
    }
}
