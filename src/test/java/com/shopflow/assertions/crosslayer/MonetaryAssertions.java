package com.shopflow.assertions.crosslayer;

import com.shopflow.models.CartItem;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * BigDecimal monetary assertions for cart line items and order totals.
 */
public final class MonetaryAssertions {

    private MonetaryAssertions() {
    }

    public static void assertLineTotalMatches(CartItem item) {
        BigDecimal expected = item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()));
        assertThat(item.lineTotal())
                .as("Line total for '%s' (unitPrice=%s, qty=%d)",
                        item.productName(), item.unitPrice(), item.quantity())
                .isEqualByComparingTo(expected);
    }

    public static void assertOrderTotalMatches(BigDecimal expectedTotal, BigDecimal actualTotal) {
        assertThat(actualTotal)
                .as("Order total should match expected sum")
                .isEqualByComparingTo(expectedTotal);
    }
}
