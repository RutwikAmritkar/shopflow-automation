package com.shopflow.tests.api.authentication;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.models.request.VerifyLoginRequest;
import com.shopflow.models.UserData;
import com.shopflow.tests.api.BaseApiTest;
import com.shopflow.utils.TestDataFactory;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AuthenticationApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "authentication"})
    public void verifyLoginWithValidOwnedCredentials() {
        UserData user = TestDataFactory.randomUser();
        Response createResponse = lifecycleService.createOwnedTestAccount(user);
        ApiAssertions.assertApplicationResponseCode(createResponse, 201);

        Response loginResponse = authClient.verifyLogin(
                new VerifyLoginRequest(user.email(), user.password()));

        ApiAssertions.assertHttpStatus(loginResponse, 200);
        ApiAssertions.assertApplicationResponseCode(loginResponse, 200);
        ApiAssertions.assertResponseMessage(loginResponse, "User exists!");
        ApiAssertions.assertSchema(loginResponse, "schemas/api-status.schema.json");
    }

    @DataProvider(name = "invalidLoginCases")
    public Object[][] invalidLoginCases() {
        return new Object[][] {
            {"INCORRECT_PASSWORD", 404, "User not found!"},
            {"UNREGISTERED_EMAIL", 404, "User not found!"},
            {"MISSING_EMAIL", 400, "email or password parameter is missing"},
            {"MISSING_PASSWORD", 400, "email or password parameter is missing"}
        };
    }

    @Test(
            dataProvider = "invalidLoginCases",
            groups = {"api", "regression", "negative", "contract", "authentication"})
    public void verifyLoginHandlesNegativeCases(String caseName, int expectedCode, String expectedMessage) {
        VerifyLoginRequest request = switch (caseName) {
            case "INCORRECT_PASSWORD" -> {
                UserData user = TestDataFactory.randomUser();
                ApiAssertions.assertApplicationResponseCode(lifecycleService.createOwnedTestAccount(user), 201);
                yield new VerifyLoginRequest(user.email(), "WrongPassword!999");
            }
            case "UNREGISTERED_EMAIL" ->
                    new VerifyLoginRequest(TestDataFactory.uniqueEmail("missing"), "AnyPass!123");
            case "MISSING_EMAIL" -> new VerifyLoginRequest(null, "AnyPass!123");
            case "MISSING_PASSWORD" -> new VerifyLoginRequest(TestDataFactory.uniqueEmail("nopass"), null);
            default -> throw new IllegalArgumentException("Unknown case: " + caseName);
        };

        Response response = authClient.verifyLogin(request);

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, expectedCode);
        ApiAssertions.assertResponseMessage(response, expectedMessage);
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }

    @Test(groups = {"api", "regression", "negative", "contract", "authentication"})
    public void deleteVerifyLoginReturnsMethodNotSupported() {
        Response response = authClient.deleteVerifyLoginUnsupported();

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 405);
        ApiAssertions.assertResponseMessage(response, "This request method is not supported.");
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }
}
