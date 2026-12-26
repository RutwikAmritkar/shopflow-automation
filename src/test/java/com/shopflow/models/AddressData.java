package com.shopflow.models;

import java.util.Objects;

/**
 * Immutable address model used across registration, checkout delivery, and billing verification.
 */
public record AddressData(
        String fullName,
        String company,
        String addressLine1,
        String addressLine2,
        String country,
        String state,
        String city,
        String postalCode,
        String mobileNumber
) {
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String fullName = "";
        private String company = "";
        private String addressLine1 = "";
        private String addressLine2 = "";
        private String country = "United States";
        private String state = "";
        private String city = "";
        private String postalCode = "";
        private String mobileNumber = "";

        public Builder fullName(String fullName) {
            this.fullName = Objects.requireNonNullElse(fullName, "");
            return this;
        }

        public Builder company(String company) {
            this.company = Objects.requireNonNullElse(company, "");
            return this;
        }

        public Builder addressLine1(String addressLine1) {
            this.addressLine1 = Objects.requireNonNullElse(addressLine1, "");
            return this;
        }

        public Builder addressLine2(String addressLine2) {
            this.addressLine2 = Objects.requireNonNullElse(addressLine2, "");
            return this;
        }

        public Builder country(String country) {
            this.country = Objects.requireNonNullElse(country, "");
            return this;
        }

        public Builder state(String state) {
            this.state = Objects.requireNonNullElse(state, "");
            return this;
        }

        public Builder city(String city) {
            this.city = Objects.requireNonNullElse(city, "");
            return this;
        }

        public Builder postalCode(String postalCode) {
            this.postalCode = Objects.requireNonNullElse(postalCode, "");
            return this;
        }

        public Builder mobileNumber(String mobileNumber) {
            this.mobileNumber = Objects.requireNonNullElse(mobileNumber, "");
            return this;
        }

        public AddressData build() {
            return new AddressData(
                    fullName, company, addressLine1, addressLine2, country, state, city, postalCode, mobileNumber);
        }
    }
}
