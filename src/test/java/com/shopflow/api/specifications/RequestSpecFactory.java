package com.shopflow.api.specifications;

import com.shopflow.api.config.ApiConfiguration;
import com.shopflow.api.filters.SanitizedLoggingFilter;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Factory creating isolated, thread-safe REST Assured RequestSpecification instances.
 */
public final class RequestSpecFactory {

    private final ApiConfiguration apiConfig;

    public RequestSpecFactory() {
        this(new ApiConfiguration());
    }

    public RequestSpecFactory(ApiConfiguration apiConfig) {
        this.apiConfig = apiConfig;
    }

    public RequestSpecification createBaseSpec() {
        RestAssuredConfig restConfig = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", apiConfig.getConnectTimeoutMs())
                        .setParam("http.socket.timeout", apiConfig.getResponseTimeoutMs()));

        return new RequestSpecBuilder()
                .setBaseUri(apiConfig.getApiBaseUrl())
                .setConfig(restConfig)
                .addFilter(new SanitizedLoggingFilter(
                        apiConfig.isRequestLoggingEnabled(),
                        apiConfig.isResponseLoggingEnabled()))
                .build();
    }

    public RequestSpecification createFormUrlEncodedSpec() {
        return RestAssured.given()
                .spec(createBaseSpec())
                .contentType(ContentType.URLENC.withCharset("UTF-8"));
    }

    public RequestSpecification createQuerySpec() {
        return RestAssured.given().spec(createBaseSpec());
    }
}
