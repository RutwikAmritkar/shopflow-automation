package com.shopflow.steps;

import com.shopflow.components.ProductCardComponent;
import com.shopflow.driver.DriverFactory;
import com.shopflow.models.CartItem;
import com.shopflow.pages.CartPage;
import com.shopflow.pages.ProductsPage;
import com.shopflow.workflows.ShoppingWorkflow;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductSteps {

    private final ShoppingWorkflow shoppingWorkflow;

    public ProductSteps(ShoppingWorkflow shoppingWorkflow) {
        this.shoppingWorkflow = shoppingWorkflow;
    }

    private ProductsPage productsPage() {
        return new ProductsPage(DriverFactory.getDriver());
    }

    @Given("I open the products listing")
    public void i_open_the_products_listing() {
        shoppingWorkflow.openCatalog();
    }

    @When("I add the first product to the cart")
    public void i_add_the_first_product_to_the_cart() {
        shoppingWorkflow.addFirstProductToCart();
    }

    @When("I search for product {string}")
    public void i_search_for_product(String productName) {
        productsPage().searchForProduct(productName);
    }

    @When("I open details for product {string} and add quantity {int} to the cart")
    public void i_open_details_and_add_quantity(String productName, int quantity) {
        productsPage()
                .openProductDetails(productName)
                .setQuantity(quantity)
                .addToCartAndViewCart();
    }

    @Then("the cart should have at least one item")
    public void the_cart_should_have_at_least_one_item() {
        List<CartItem> items = shoppingWorkflow.viewCartFromModalAndGetItems();
        assertThat(items)
                .as("Expected at least one item in shopping cart")
                .isNotEmpty();
    }

    @Then("the search results should contain {string}")
    public void the_search_results_should_contain(String expectedProduct) {
        List<String> names = productsPage().getProductCards().stream()
                .map(ProductCardComponent::getName)
                .toList();
        assertThat(names)
                .as("Search results should contain '%s'", expectedProduct)
                .anyMatch(name -> name.equalsIgnoreCase(expectedProduct));
    }

    @Then("the search results should be empty")
    public void the_search_results_should_be_empty() {
        assertThat(productsPage().getProductCards())
                .as("Expected zero search results for non-existent product")
                .isEmpty();
    }

    @Then("the cart item {string} should have quantity {int} and accurate line total")
    public void the_cart_item_should_have_quantity_and_total(String productName, int expectedQty) {
        CartItem item = new CartPage(DriverFactory.getDriver()).getCartItems().stream()
                .filter(i -> i.productName().equalsIgnoreCase(productName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Cart item not found: " + productName));

        BigDecimal expectedTotal = item.unitPrice().multiply(BigDecimal.valueOf(expectedQty));
        assertThat(item.quantity())
                .as("Quantity for '%s'", productName)
                .isEqualTo(expectedQty);
        assertThat(item.lineTotal())
                .as("Line total for '%s'", productName)
                .isEqualByComparingTo(expectedTotal);
    }
}
