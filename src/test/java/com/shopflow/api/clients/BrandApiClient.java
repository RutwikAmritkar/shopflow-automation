package com.shopflow.api.clients;

import com.shopflow.api.constants.ApiEndpoints;
import io.restassured.response.Response;

/**
 * Domain API client for brand catalog endpoints.
 */
public class BrandApiClient extends BaseApiClient {

    public Response getAllBrands() {
        return get(ApiEndpoints.BRANDS_LIST);
    }

    public Response putAllBrandsUnsupported() {
        return putForm(ApiEndpoints.BRANDS_LIST, null);
    }
}
