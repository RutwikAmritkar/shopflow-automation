package com.shopflow.api.models.request;

import com.shopflow.models.AddressData;
import com.shopflow.models.UserData;
import com.shopflow.utils.SensitiveDataMasker;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Form-urlencoded request payload for /createAccount and /updateAccount.
 * Supports intentionally missing fields for negative API testing.
 */
public final class AccountFormRequest {

    private final Map<String, String> formParams;

    private AccountFormRequest(Map<String, String> formParams) {
        this.formParams = Map.copyOf(formParams);
    }

    public static AccountFormRequest fromUserData(UserData user) {
        AddressData addr = user.address();
        return builder()
                .param("name", user.fullName())
                .param("email", user.email())
                .param("password", user.password())
                .param("title", user.title())
                .param("birth_date", user.birthDay())
                .param("birth_month", user.birthMonth())
                .param("birth_year", user.birthYear())
                .param("firstname", user.firstName())
                .param("lastname", user.lastName())
                .param("company", addr.company())
                .param("address1", addr.addressLine1())
                .param("address2", addr.addressLine2())
                .param("country", addr.country())
                .param("zipcode", addr.postalCode())
                .param("state", addr.state())
                .param("city", addr.city())
                .param("mobile_number", addr.mobileNumber())
                .build();
    }

    public static Map<String, String> credentialsParams(String email, String password) {
        Map<String, String> params = new LinkedHashMap<>();
        if (email != null) {
            params.put("email", email);
        }
        if (password != null) {
            params.put("password", password);
        }
        return params;
    }

    public Map<String, String> toFormParams() {
        return formParams;
    }

    @Override
    public String toString() {
        return "AccountFormRequest[email="
                + SensitiveDataMasker.maskEmail(formParams.get("email"))
                + ", fieldCount=" + formParams.size()
                + "]";
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<String, String> params = new LinkedHashMap<>();

        public Builder param(String key, String value) {
            if (key != null && value != null) {
                params.put(key, value);
            }
            return this;
        }

        public Builder without(String key) {
            params.remove(key);
            return this;
        }

        public AccountFormRequest build() {
            return new AccountFormRequest(params);
        }
    }
}
