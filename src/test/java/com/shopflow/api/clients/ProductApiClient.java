package com.shopflow.api.clients;

import com.shopflow.api.constants.ApiEndpoints;
import com.shopflow.api.models.request.ProductSearchRequest;
import io.restassured.response.Response;

/**
 * Domain API client for product catalog and search endpoints.
 */
public class ProductApiClient extends BaseApiClient {

    public Response getAllProducts() {
        Response response = get(ApiEndpoints.PRODUCTS_LIST);
        // Bounded single retry for transient 503 on read-only GET
        if (response.getStatusCode() == 503) {
            response = get(ApiEndpoints.PRODUCTS_LIST);
        }
        return response;
    }

    public Response postAllProductsUnsupported() {
        return postForm(ApiEndpoints.PRODUCTS_LIST, null);
    }

    public Response searchProducts(ProductSearchRequest request) {
        return postForm(ApiEndpoints.SEARCH_PRODUCT, request.toFormParams());
    }
}
