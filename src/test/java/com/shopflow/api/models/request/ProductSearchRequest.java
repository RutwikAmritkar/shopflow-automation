package com.shopflow.api.models.request;

import java.util.Map;

/**
 * Form-urlencoded request model for /searchProduct.
 */
public record ProductSearchRequest(String searchTerm) {

    public Map<String, String> toFormParams() {
        if (searchTerm == null) {
            return Map.of();
        }
        return Map.of("search_product", searchTerm);
    }
}
