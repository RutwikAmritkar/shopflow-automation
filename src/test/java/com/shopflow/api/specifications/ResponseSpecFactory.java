package com.shopflow.api.specifications;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

/**
 * Reusable REST Assured ResponseSpecification builders for HTTP transport checks.
 */
public final class ResponseSpecFactory {

    private ResponseSpecFactory() {
    }

    public static ResponseSpecification httpStatus(int expectedHttpStatus) {
        return new ResponseSpecBuilder()
                .expectStatusCode(expectedHttpStatus)
                .build();
    }

    public static ResponseSpecification httpOk() {
        return httpStatus(200);
    }
}
