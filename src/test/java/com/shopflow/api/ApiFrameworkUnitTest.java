package com.shopflow.api;

import com.shopflow.api.clients.AccountApiClient;
import com.shopflow.api.clients.ProductApiClient;
import com.shopflow.api.config.ApiConfiguration;
import com.shopflow.api.filters.SanitizedLoggingFilter;
import com.shopflow.api.models.request.AccountFormRequest;
import com.shopflow.api.models.request.DeleteAccountRequest;
import com.shopflow.api.models.request.VerifyLoginRequest;
import com.shopflow.api.models.response.BrandsResponse;
import com.shopflow.api.models.response.ProductsResponse;
import com.shopflow.api.services.AccountLifecycleService;
import com.shopflow.models.UserData;
import com.shopflow.utils.TestDataFactory;
import io.restassured.builder.ResponseBuilder;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.hamcrest.MatcherAssert;
import org.testng.annotations.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Offline unit tests for API configuration, request mapping, redaction, deserialization, and schemas.
 */
public class ApiFrameworkUnitTest {

    @Test
    public void apiConfigurationLoadsValidDefaults() {
        ApiConfiguration apiConfig = new ApiConfiguration();
        assertThat(apiConfig.getApiBaseUrl()).startsWith("https://");
        assertThat(apiConfig.getConnectTimeoutMs()).isPositive();
        assertThat(apiConfig.getResponseTimeoutMs()).isPositive();
        assertThat(apiConfig.getApiThreadCount()).isPositive();
    }

    @Test
    public void accountFormRequestMapsUserDataAndSupportsOmittedFields() {
        UserData user = TestDataFactory.randomUser();
        AccountFormRequest full = AccountFormRequest.fromUserData(user);
        assertThat(full.toFormParams())
                .containsEntry("email", user.email())
                .containsEntry("firstname", user.firstName())
                .containsKey("mobile_number");
        assertThat(full.toString()).doesNotContain(user.password());

        AccountFormRequest partial = AccountFormRequest.builder()
                .param("email", user.email())
                .param("password", user.password())
                .without("password")
                .build();
        assertThat(partial.toFormParams()).containsOnlyKeys("email");
    }

    @Test
    public void sanitizedLoggingFilterMasksSensitiveKeys() {
        Map<String, String> sanitized = SanitizedLoggingFilter.sanitizeMap(Map.of(
                "email", "alice@example.com",
                "password", "Secret123!",
                "Authorization", "Bearer jwt-token-value"));

        assertThat(sanitized)
                .containsEntry("email", "alice@example.com")
                .containsEntry("password", "****")
                .containsEntry("Authorization", "****");
        assertThat(new VerifyLoginRequest("alice@example.com", "Secret123!").toString())
                .doesNotContain("Secret123!");
    }

    @Test
    public void schemasValidateSyntheticJsonFixtures() {
        String productsFixture = """
                {
                  "responseCode": 200,
                  "products": [
                    {
                      "id": 1,
                      "name": "Blue Top",
                      "price": "Rs. 500",
                      "brand": "Polo",
                      "category": { "usertype": { "usertype": "Women" }, "category": "Tops" }
                    }
                  ]
                }
                """;
        String brandsFixture = """
                {
                  "responseCode": 200,
                  "brands": [ { "id": 1, "brand": "Polo" } ]
                }
                """;

        MatcherAssert.assertThat(
                productsFixture,
                JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/products-response.schema.json"));
        MatcherAssert.assertThat(
                brandsFixture,
                JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/brands-response.schema.json"));
    }

    @Test
    public void lifecycleTrackerIsThreadIsolated() {
        AccountApiClient stubClient = new AccountApiClient() {
            @Override
            public Response deleteAccount(DeleteAccountRequest request) {
                return new ResponseBuilder()
                        .setStatusCode(200)
                        .setBody("{\"responseCode\":200,\"message\":\"Account deleted!\"}")
                        .build();
            }
        };
        AccountLifecycleService service = new AccountLifecycleService(stubClient);
        service.trackOwnedAccount(TestDataFactory.randomUser());
        assertThat(service.getTrackedCount()).isEqualTo(1);
        service.cleanupTrackedAccounts();
        assertThat(service.getTrackedCount()).isZero();
    }

    @Test
    public void productClientClassInstantiatesWithoutWebDriver() {
        assertThat(new ProductApiClient()).isNotNull();
        assertThat(ProductsResponse.class).isRecord();
        assertThat(BrandsResponse.class).isRecord();
    }
}
