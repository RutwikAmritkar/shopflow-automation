package com.shopflow.assertions.crosslayer;

import com.shopflow.api.models.response.ProductResponse;
import com.shopflow.models.ProductData;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cross-layer assertions comparing API ProductResponse against UI ProductData.
 */
public final class ProductConsistencyAssertions {

    private ProductConsistencyAssertions() {
    }

    public static void assertUiProductMatchesApi(ProductData uiProduct, ProductResponse apiProduct) {
        assertThat(uiProduct.name())
                .as("UI product name should match API product name")
                .isEqualToIgnoringCase(apiProduct.name());

        BigDecimal apiPrice = ProductData.parsePrice(apiProduct.price());
        assertThat(uiProduct.price())
                .as("UI product price should match API product price")
                .isEqualByComparingTo(apiPrice);

        if (apiProduct.brand() != null && !apiProduct.brand().isBlank()) {
            assertThat(uiProduct.brand())
                    .as("UI product brand should match API product brand")
                    .isEqualToIgnoringCase(apiProduct.brand());
        }
        if (apiProduct.category() != null && apiProduct.category().category() != null) {
            assertThat(uiProduct.category())
                    .as("UI product category should contain API category")
                    .containsIgnoringCase(apiProduct.category().category());
        }
    }
}
