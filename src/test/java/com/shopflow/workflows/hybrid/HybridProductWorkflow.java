package com.shopflow.workflows.hybrid;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.clients.ProductApiClient;
import com.shopflow.api.models.request.ProductSearchRequest;
import com.shopflow.api.models.response.ProductResponse;
import com.shopflow.api.models.response.ProductsResponse;
import com.shopflow.components.ProductCardComponent;
import com.shopflow.context.ScenarioContext;
import com.shopflow.driver.DriverFactory;
import com.shopflow.models.ProductData;
import com.shopflow.pages.ProductDetailsPage;
import com.shopflow.pages.ProductsPage;
import io.restassured.response.Response;

import java.util.List;

/**
 * Hybrid facade coordinating API product/search retrieval with Selenium UI verification.
 */
public class HybridProductWorkflow {

    private final ScenarioContext scenarioContext;
    private final ProductApiClient productApiClient;

    public HybridProductWorkflow(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.productApiClient = new ProductApiClient();
    }

    public ProductResponse fetchProductByNameFromApi(String productName) {
        Response response = productApiClient.getAllProducts();
        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        ProductsResponse catalog = productApiClient.deserialize(response, ProductsResponse.class);

        ProductResponse match = catalog.products().stream()
                .filter(p -> p.name().equalsIgnoreCase(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("API catalog missing product: " + productName));
        scenarioContext.setSelectedApiProduct(match);
        return match;
    }

    public List<ProductResponse> searchProductsViaApi(String term) {
        Response response = productApiClient.searchProducts(new ProductSearchRequest(term));
        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        ProductsResponse result = productApiClient.deserialize(response, ProductsResponse.class);
        scenarioContext.setSearchTerm(term);
        scenarioContext.setApiSearchResults(result.products());
        return result.products();
    }

    public ProductData openProductDetailsInUi(String productName) {
        ProductDetailsPage detailsPage = new ProductsPage(DriverFactory.getDriver())
                .open()
                .searchForProduct(productName)
                .openProductDetails(productName);
        ProductData uiProduct = detailsPage.getProductData();
        scenarioContext.setSelectedUiProduct(uiProduct);
        return uiProduct;
    }

    public List<String> searchProductsInUi(String term) {
        return new ProductsPage(DriverFactory.getDriver())
                .open()
                .searchForProduct(term)
                .getProductCards()
                .stream()
                .map(ProductCardComponent::getName)
                .toList();
    }
}
