package com.shopflow.api.models.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Deserialized response for /productsList and /searchProduct.
 */
public record ProductsResponse(
        @JsonProperty("responseCode") int responseCode,
        @JsonProperty("products") List<ProductResponse> products
) {
}
