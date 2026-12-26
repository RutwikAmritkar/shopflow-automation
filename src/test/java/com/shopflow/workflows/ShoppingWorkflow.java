package com.shopflow.workflows;

import com.shopflow.driver.DriverFactory;
import com.shopflow.models.CartItem;
import com.shopflow.pages.CartPage;
import com.shopflow.pages.ProductsPage;

import java.util.List;

/**
 * Facade coordinating product discovery, search, cart additions, and cart inspection.
 */
public class ShoppingWorkflow {

    public ProductsPage openCatalog() {
        return new ProductsPage(DriverFactory.getDriver()).open();
    }

    public void addFirstProductToCart() {
        new ProductsPage(DriverFactory.getDriver()).addFirstProductToCart();
    }

    public List<CartItem> searchAndAddProduct(String productName) {
        ProductsPage productsPage = new ProductsPage(DriverFactory.getDriver())
                .open()
                .searchForProduct(productName);
        productsPage.addProductToCart(productName);
        CartPage cartPage = productsPage.viewCartFromModal();
        return cartPage.getCartItems();
    }

    public List<CartItem> viewCartFromModalAndGetItems() {
        CartPage cartPage = new ProductsPage(DriverFactory.getDriver()).viewCartFromModal();
        return cartPage.getCartItems();
    }
}
