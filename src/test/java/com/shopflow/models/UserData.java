package com.shopflow.models;

import com.shopflow.utils.SensitiveDataMasker;

import java.util.Objects;

/**
 * Strongly typed user account model with sensitive password masking in toString().
 */
public record UserData(
        String title,
        String firstName,
        String lastName,
        String email,
        String password,
        String birthDay,
        String birthMonth,
        String birthYear,
        AddressData address
) {
    public String fullName() {
        return (firstName + " " + lastName).trim();
    }

    @Override
    public String toString() {
        return "UserData["
                + "title=" + title
                + ", fullName=" + fullName()
                + ", email=" + SensitiveDataMasker.maskEmail(email)
                + ", password=****"
                + ", address=" + address
                + "]";
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String title = "Mr";
        private String firstName = "";
        private String lastName = "";
        private String email = "";
        private String password = "";
        private String birthDay = "1";
        private String birthMonth = "January";
        private String birthYear = "1995";
        private AddressData address = AddressData.builder().build();

        public Builder title(String title) {
            this.title = Objects.requireNonNullElse(title, "Mr");
            return this;
        }

        public Builder firstName(String firstName) {
            this.firstName = Objects.requireNonNullElse(firstName, "");
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = Objects.requireNonNullElse(lastName, "");
            return this;
        }

        public Builder email(String email) {
            this.email = Objects.requireNonNullElse(email, "");
            return this;
        }

        public Builder password(String password) {
            this.password = Objects.requireNonNullElse(password, "");
            return this;
        }

        public Builder dateOfBirth(String day, String month, String year) {
            this.birthDay = Objects.requireNonNullElse(day, "1");
            this.birthMonth = Objects.requireNonNullElse(month, "January");
            this.birthYear = Objects.requireNonNullElse(year, "1995");
            return this;
        }

        public Builder address(AddressData address) {
            this.address = Objects.requireNonNull(address, "address must not be null");
            return this;
        }

        public UserData build() {
            if (email.isBlank()) {
                throw new IllegalArgumentException("UserData email must not be blank");
            }
            if (password.isBlank()) {
                throw new IllegalArgumentException("UserData password must not be blank");
            }
            return new UserData(
                    title, firstName, lastName, email, password, birthDay, birthMonth, birthYear, address);
        }
    }
}
