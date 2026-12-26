package com.shopflow.models;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Immutable product catalog item representation.
 */
public record ProductData(String id, String name, BigDecimal price, String category, String brand) {

    private static final Pattern PRICE_PATTERN = Pattern.compile("[0-9][0-9,]*(?:\\.[0-9]+)?");

    public ProductData {
        Objects.requireNonNull(name, "Product name must not be null");
        Objects.requireNonNull(price, "Product price must not be null");
    }

    public static BigDecimal parsePrice(String rawPrice) {
        if (rawPrice == null || rawPrice.isBlank()) {
            throw new IllegalArgumentException("Price string must not be blank");
        }
        Matcher matcher = PRICE_PATTERN.matcher(rawPrice);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Could not parse numeric price from: '" + rawPrice + "'");
        }
        return new BigDecimal(matcher.group().replace(",", ""));
    }
}
