package com.shopflow.api.models.request;

import com.shopflow.utils.SensitiveDataMasker;

import java.util.Map;

/**
 * Form-urlencoded request model for /verifyLogin.
 */
public record VerifyLoginRequest(String email, String password) {

    public Map<String, String> toFormParams() {
        return AccountFormRequest.credentialsParams(email, password);
    }

    @Override
    public String toString() {
        return "VerifyLoginRequest[email=" + SensitiveDataMasker.maskEmail(email) + ", password=****]";
    }
}
