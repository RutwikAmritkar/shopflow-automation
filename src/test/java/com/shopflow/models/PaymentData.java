package com.shopflow.models;

import java.util.Objects;

/**
 * Synthetic payment data model with card number and CVC masked in toString().
 */
public record PaymentData(
        String cardholderName,
        String cardNumber,
        String cvc,
        String expiryMonth,
        String expiryYear
) {
    @Override
    public String toString() {
        String last4 = (cardNumber != null && cardNumber.length() >= 4)
                ? cardNumber.substring(cardNumber.length() - 4)
                : "****";
        return "PaymentData["
                + "cardholderName=" + cardholderName
                + ", cardNumber=****" + last4
                + ", cvc=***"
                + ", expiry=" + expiryMonth + "/" + expiryYear
                + "]";
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String cardholderName = "";
        private String cardNumber = "";
        private String cvc = "";
        private String expiryMonth = "12";
        private String expiryYear = "2028";

        public Builder cardholderName(String cardholderName) {
            this.cardholderName = Objects.requireNonNullElse(cardholderName, "");
            return this;
        }

        public Builder cardNumber(String cardNumber) {
            this.cardNumber = Objects.requireNonNullElse(cardNumber, "");
            return this;
        }

        public Builder cvc(String cvc) {
            this.cvc = Objects.requireNonNullElse(cvc, "");
            return this;
        }

        public Builder expiry(String month, String year) {
            this.expiryMonth = Objects.requireNonNullElse(month, "");
            this.expiryYear = Objects.requireNonNullElse(year, "");
            return this;
        }

        public PaymentData build() {
            if (cardholderName.isBlank() || cardNumber.isBlank() || cvc.isBlank()) {
                throw new IllegalArgumentException("Synthetic cardholderName, cardNumber, and cvc are required");
            }
            return new PaymentData(cardholderName, cardNumber, cvc, expiryMonth, expiryYear);
        }
    }
}
