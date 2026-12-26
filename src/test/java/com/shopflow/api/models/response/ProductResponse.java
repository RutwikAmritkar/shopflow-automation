package com.shopflow.api.models.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Product entry returned by /productsList and /searchProduct.
 */
public record ProductResponse(
        @JsonProperty("id") int id,
        @JsonProperty("name") String name,
        @JsonProperty("price") String price,
        @JsonProperty("brand") String brand,
        @JsonProperty("category") CategoryResponse category
) {
    public record CategoryResponse(
            @JsonProperty("usertype") UserTypeResponse usertype,
            @JsonProperty("category") String category
    ) {
    }

    public record UserTypeResponse(
            @JsonProperty("usertype") String usertype
    ) {
    }
}
