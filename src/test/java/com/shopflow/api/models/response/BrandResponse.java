package com.shopflow.api.models.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Brand entry returned by /brandsList.
 */
public record BrandResponse(
        @JsonProperty("id") int id,
        @JsonProperty("brand") String brand
) {
}
