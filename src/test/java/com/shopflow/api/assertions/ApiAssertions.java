package com.shopflow.api.assertions;

import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.hamcrest.MatcherAssert;
import org.testng.Assert;

/**
 * Reusable API assertion helpers separating HTTP transport status,
 * application-level responseCode, message validation, and JSON Schema contracts.
 */
public final class ApiAssertions {

    private ApiAssertions() {
    }

    public static void assertHttpStatus(Response response, int expectedHttpStatus) {
        Assert.assertEquals(
                response.getStatusCode(),
                expectedHttpStatus,
                "Unexpected HTTP transport status code");
    }

    public static int extractApplicationCode(Response response) {
        return JsonPath.from(response.asString()).getInt("responseCode");
    }

    public static void assertApplicationResponseCode(Response response, int expectedAppCode) {
        int actual = extractApplicationCode(response);
        Assert.assertEquals(
                actual,
                expectedAppCode,
                "Unexpected application responseCode in body: " + response.asString());
    }

    public static void assertResponseMessage(Response response, String expectedMessageFragment) {
        String actual = JsonPath.from(response.asString()).getString("message");
        Assert.assertNotNull(actual, "Expected 'message' field in response: " + response.asString());
        Assert.assertTrue(
                actual.contains(expectedMessageFragment),
                "Expected message containing '" + expectedMessageFragment + "' but got '" + actual + "'");
    }

    public static void assertSchema(Response response, String classpathSchema) {
        MatcherAssert.assertThat(
                "Response body did not match JSON schema: " + classpathSchema,
                response.asString(),
                JsonSchemaValidator.matchesJsonSchemaInClasspath(classpathSchema));
    }
}
