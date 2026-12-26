package com.shopflow.api.clients;

import com.shopflow.api.constants.ApiEndpoints;
import com.shopflow.api.models.request.AccountFormRequest;
import com.shopflow.api.models.request.DeleteAccountRequest;
import io.restassured.response.Response;

import java.util.Map;

/**
 * Domain API client for customer account CRUD lifecycle endpoints.
 */
public class AccountApiClient extends BaseApiClient {

    public Response createAccount(AccountFormRequest request) {
        return postForm(ApiEndpoints.CREATE_ACCOUNT, request.toFormParams());
    }

    public Response updateAccount(AccountFormRequest request) {
        return putForm(ApiEndpoints.UPDATE_ACCOUNT, request.toFormParams());
    }

    public Response deleteAccount(DeleteAccountRequest request) {
        return deleteForm(ApiEndpoints.DELETE_ACCOUNT, request.toFormParams());
    }

    public Response getUserDetailByEmail(String email) {
        Map<String, String> query = email != null ? Map.of("email", email) : Map.of();
        return getWithQueryParams(ApiEndpoints.GET_USER_DETAIL_BY_EMAIL, query);
    }
}
