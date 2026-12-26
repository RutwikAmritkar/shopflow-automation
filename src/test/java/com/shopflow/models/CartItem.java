package com.shopflow.models;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable shopping cart line item with BigDecimal monetary precision.
 */
public record CartItem(
        String productName,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
    public CartItem {
        Objects.requireNonNull(productName, "productName must not be null");
        Objects.requireNonNull(unitPrice, "unitPrice must not be null");
        Objects.requireNonNull(lineTotal, "lineTotal must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("CartItem quantity must be > 0, got: " + quantity);
        }
    }
}
