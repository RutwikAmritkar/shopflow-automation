package com.shopflow.api.clients;

import com.shopflow.api.constants.ApiEndpoints;
import com.shopflow.api.models.request.VerifyLoginRequest;
import io.restassured.response.Response;

/**
 * Domain API client for login verification endpoints.
 */
public class AuthenticationApiClient extends BaseApiClient {

    public Response verifyLogin(VerifyLoginRequest request) {
        return postForm(ApiEndpoints.VERIFY_LOGIN, request.toFormParams());
    }

    public Response deleteVerifyLoginUnsupported() {
        return delete(ApiEndpoints.VERIFY_LOGIN);
    }
}
