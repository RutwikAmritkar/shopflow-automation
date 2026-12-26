package com.shopflow.api.models.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Deserialized response for /brandsList.
 */
public record BrandsResponse(
        @JsonProperty("responseCode") int responseCode,
        @JsonProperty("brands") List<BrandResponse> brands
) {
}
