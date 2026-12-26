package com.shopflow.lifecycle;

import com.shopflow.api.clients.AccountApiClient;
import com.shopflow.api.models.request.AccountFormRequest;
import com.shopflow.api.models.request.DeleteAccountRequest;
import com.shopflow.api.models.response.ProductResponse;
import com.shopflow.assertions.crosslayer.MonetaryAssertions;
import com.shopflow.assertions.crosslayer.ProductConsistencyAssertions;
import com.shopflow.context.ScenarioContext;
import com.shopflow.models.CartItem;
import com.shopflow.models.ProductData;
import com.shopflow.models.UserData;
import com.shopflow.utils.TestDataFactory;
import io.restassured.builder.ResponseBuilder;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HybridLifecycleUnitTest {

    @Test
    public void provisionerRegistersAndConfirmsAccountOffline() {
        ScenarioContext context = new ScenarioContext();
        AccountApiClient stub = new AccountApiClient() {
            @Override
            public Response createAccount(AccountFormRequest request) {
                return jsonResponse("{\"responseCode\":201,\"message\":\"User created!\"}");
            }

            @Override
            public Response getUserDetailByEmail(String email) {
                return jsonResponse("{\"responseCode\":200,\"user\":{"
                        + "\"id\":101,\"name\":\"Test User\",\"email\":\"" + email + "\","
                        + "\"first_name\":\"Test\",\"last_name\":\"User\",\"country\":\"United States\"}}");
            }
        };

        TestAccountProvisioner provisioner = new TestAccountProvisioner(context, stub);
        UserData provisioned = provisioner.provisionAccount();

        assertThat(context.getProvisionedUser()).isEqualTo(provisioned);
        assertThat(context.getResourceRegistry().getPendingCleanup()).hasSize(1);
        assertThat(context.getResourceRegistry().getAll().get(0).toString())
                .doesNotContain(provisioned.password());
    }

    @Test
    public void cleanupCoordinatorHandles200And404AndFailuresGracefully() {
        ScenarioContext context = new ScenarioContext();
        UserData user200 = TestDataFactory.randomUser();
        UserData user404 = TestDataFactory.randomUser();
        UserData userErr = TestDataFactory.randomUser();

        context.getResourceRegistry().register(OwnedResource.customerAccount(
                context.getScenarioId(), "API", user200, ResourceStatus.CREATED));
        context.getResourceRegistry().register(OwnedResource.customerAccount(
                context.getScenarioId(), "UI", user404, ResourceStatus.CREATED));
        context.getResourceRegistry().register(OwnedResource.customerAccount(
                context.getScenarioId(), "API", userErr, ResourceStatus.CREATED));

        AccountApiClient stub = new AccountApiClient() {
            @Override
            public Response deleteAccount(DeleteAccountRequest request) {
                if (request.email().equals(user200.email())) {
                    return jsonResponse("{\"responseCode\":200,\"message\":\"Account deleted!\"}");
                }
                if (request.email().equals(user404.email())) {
                    return jsonResponse("{\"responseCode\":404,\"message\":\"Account not found!\"}");
                }
                throw new RuntimeException("Simulated network timeout");
            }
        };

        CleanupCoordinator coordinator = new CleanupCoordinator(context, stub);
        CleanupCoordinator.CleanupSummary summary = coordinator.cleanupScenarioResources();

        assertThat(summary.attempted()).isEqualTo(3);
        assertThat(summary.cleaned()).isEqualTo(2);
        assertThat(summary.failed()).isEqualTo(1);
        assertThat(summary.hasFailures()).isTrue();
    }

    @Test
    public void crossLayerAssertionsValidateMonetaryAndProductParity() {
        CartItem validItem = new CartItem("Blue Top", new BigDecimal("500"), 3, new BigDecimal("1500"));
        MonetaryAssertions.assertLineTotalMatches(validItem);

        ProductResponse apiProduct = new ProductResponse(
                1,
                "Blue Top",
                "Rs. 500",
                "Polo",
                new ProductResponse.CategoryResponse(new ProductResponse.UserTypeResponse("Women"), "Tops"));
        ProductData uiProduct = new ProductData("1", "Blue Top", new BigDecimal("500"), "Women > Tops", "Polo");
        ProductConsistencyAssertions.assertUiProductMatchesApi(uiProduct, apiProduct);

        CartItem badItem = new CartItem("Blue Top", new BigDecimal("500"), 3, new BigDecimal("1400"));
        assertThatThrownBy(() -> MonetaryAssertions.assertLineTotalMatches(badItem))
                .isInstanceOf(AssertionError.class);
    }

    private static Response jsonResponse(String body) {
        return new ResponseBuilder().setStatusCode(200).setBody(body).build();
    }
}
