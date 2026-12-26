package com.shopflow.lifecycle;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.clients.AccountApiClient;
import com.shopflow.api.models.request.AccountFormRequest;
import com.shopflow.api.models.response.UserDetailsResponse;
import com.shopflow.context.ScenarioContext;
import com.shopflow.models.UserData;
import com.shopflow.utils.SensitiveDataMasker;
import com.shopflow.utils.TestDataFactory;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Provisions unique synthetic customer accounts through the REST API and registers ownership
 * in the scenario-scoped ResourceRegistry.
 */
public class TestAccountProvisioner {

    private static final Logger log = LoggerFactory.getLogger(TestAccountProvisioner.class);

    private final ScenarioContext scenarioContext;
    private final AccountApiClient accountClient;

    public TestAccountProvisioner(ScenarioContext scenarioContext) {
        this(scenarioContext, new AccountApiClient());
    }

    public TestAccountProvisioner(ScenarioContext scenarioContext, AccountApiClient accountClient) {
        this.scenarioContext = scenarioContext;
        this.accountClient = accountClient;
    }

    public UserData provisionAccount() {
        long start = System.currentTimeMillis();
        UserData user = TestDataFactory.randomUser();
        OwnedResource resource = OwnedResource.customerAccount(
                scenarioContext.getScenarioId(),
                "API",
                user,
                ResourceStatus.PENDING_CREATION);
        scenarioContext.getResourceRegistry().register(resource);

        try {
            Response createResponse = accountClient.createAccount(AccountFormRequest.fromUserData(user));
            ApiAssertions.assertHttpStatus(createResponse, 200);
            ApiAssertions.assertApplicationResponseCode(createResponse, 201);
            resource.setStatus(ResourceStatus.CREATED);

            Response detailResponse = accountClient.getUserDetailByEmail(user.email());
            ApiAssertions.assertHttpStatus(detailResponse, 200);
            ApiAssertions.assertApplicationResponseCode(detailResponse, 200);
            UserDetailsResponse details = accountClient.deserialize(detailResponse, UserDetailsResponse.class);
            scenarioContext.setProvisionedUser(user);
            scenarioContext.setApiUserProfile(details.user());
            log.info("Provisioned API account [email={}, durationMs={}]",
                    SensitiveDataMasker.maskEmail(user.email()),
                    System.currentTimeMillis() - start);
            return user;
        } catch (RuntimeException ex) {
            reconcileUncertainCreation(resource, user);
            throw ex;
        } finally {
            scenarioContext.addSetupDurationMs(System.currentTimeMillis() - start);
        }
    }

    public void registerUiCreatedAccount(UserData user) {
        OwnedResource resource = OwnedResource.customerAccount(
                scenarioContext.getScenarioId(),
                "UI",
                user,
                ResourceStatus.CREATED);
        scenarioContext.getResourceRegistry().register(resource);
        scenarioContext.setProvisionedUser(user);
    }

    private void reconcileUncertainCreation(OwnedResource resource, UserData user) {
        if (resource.getStatus() != ResourceStatus.PENDING_CREATION) {
            return;
        }
        resource.setStatus(ResourceStatus.CREATION_UNCERTAIN);
        try {
            Response probe = accountClient.getUserDetailByEmail(user.email());
            if (ApiAssertions.extractApplicationCode(probe) == 200) {
                resource.setStatus(ResourceStatus.CREATED);
            } else {
                resource.setStatus(ResourceStatus.CLEANED);
            }
        } catch (Exception ignored) {
            resource.setStatus(ResourceStatus.CREATION_UNCERTAIN);
        }
    }
}
