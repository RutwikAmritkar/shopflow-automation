package com.shopflow.tests.api.products;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.models.request.ProductSearchRequest;
import com.shopflow.api.models.response.ProductResponse;
import com.shopflow.api.models.response.ProductsResponse;
import com.shopflow.models.ProductData;
import com.shopflow.tests.api.BaseApiTest;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "contract", "products"})
    public void getAllProductsReturnsValidCatalogAndSchema() {
        Response response = productClient.getAllProducts();

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        ApiAssertions.assertSchema(response, "schemas/products-response.schema.json");

        ProductsResponse catalog = productClient.deserialize(response, ProductsResponse.class);
        assertThat(catalog.products()).isNotEmpty();

        Set<Integer> ids = new HashSet<>();
        for (ProductResponse product : catalog.products()) {
            assertThat(ids.add(product.id())).as("Product ID should be unique: %d", product.id()).isTrue();
            assertThat(product.name()).isNotBlank();
            assertThat(ProductData.parsePrice(product.price())).isPositive();
            assertThat(product.category()).isNotNull();
            assertThat(product.category().category()).isNotBlank();
        }
    }

    @Test(groups = {"api", "regression", "negative", "contract", "products"})
    public void postAllProductsReturnsMethodNotSupported() {
        Response response = productClient.postAllProductsUnsupported();

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 405);
        ApiAssertions.assertResponseMessage(response, "This request method is not supported.");
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }

    @DataProvider(name = "productSearchCases")
    public Object[][] productSearchCases() {
        return new Object[][] {
            {"Blue Top", true},
            {"top", true},
            {"Tshirts", true},
            {"NonExistentProductXYZ999", false}
        };
    }

    @Test(
            dataProvider = "productSearchCases",
            groups = {"api", "regression", "positive", "products"})
    public void searchProductsHandlesMatchingAndEmptyQueries(String searchTerm, boolean expectResults) {
        Response response = productClient.searchProducts(new ProductSearchRequest(searchTerm));

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        ApiAssertions.assertSchema(response, "schemas/products-response.schema.json");

        ProductsResponse result = productClient.deserialize(response, ProductsResponse.class);
        if (expectResults) {
            assertThat(result.products())
                    .as("Expected matching products for term '%s'", searchTerm)
                    .isNotEmpty();
        } else {
            assertThat(result.products())
                    .as("Expected empty products list for term '%s'", searchTerm)
                    .isEmpty();
        }
    }

    @Test(groups = {"api", "regression", "negative", "contract", "products"})
    public void searchProductsMissingParameterReturns400() {
        Response response = productClient.searchProducts(new ProductSearchRequest(null));

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 400);
        ApiAssertions.assertResponseMessage(response, "search_product parameter is missing");
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }
}
