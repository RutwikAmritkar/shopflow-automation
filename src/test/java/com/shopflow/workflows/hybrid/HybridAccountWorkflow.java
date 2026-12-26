package com.shopflow.workflows.hybrid;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.clients.AccountApiClient;
import com.shopflow.api.models.request.AccountFormRequest;
import com.shopflow.api.models.request.DeleteAccountRequest;
import com.shopflow.api.models.response.UserDetailsResponse;
import com.shopflow.components.HeaderComponent;
import com.shopflow.context.ScenarioContext;
import com.shopflow.driver.DriverFactory;
import com.shopflow.lifecycle.ResourceStatus;
import com.shopflow.lifecycle.TestAccountProvisioner;
import com.shopflow.models.AddressData;
import com.shopflow.models.UserData;
import com.shopflow.pages.AccountPage;
import io.restassured.response.Response;

/**
 * Hybrid facade coordinating cross-layer account creation, updates, retrieval, and deletion.
 */
public class HybridAccountWorkflow {

    private final ScenarioContext scenarioContext;
    private final TestAccountProvisioner provisioner;
    private final AccountApiClient accountClient;

    public HybridAccountWorkflow(ScenarioContext scenarioContext, TestAccountProvisioner provisioner) {
        this.scenarioContext = scenarioContext;
        this.provisioner = provisioner;
        this.accountClient = new AccountApiClient();
    }

    public UserData updateProvisionedCustomerFirstNameAndAddress(String newFirstName, AddressData newAddress) {
        UserData original = scenarioContext.getProvisionedUser();
        UserData updated = new UserData(
                original.title(),
                newFirstName,
                original.lastName(),
                original.email(),
                original.password(),
                original.birthDay(),
                original.birthMonth(),
                original.birthYear(),
                newAddress);

        Response response = accountClient.updateAccount(AccountFormRequest.fromUserData(updated));
        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        ApiAssertions.assertResponseMessage(response, "User updated!");

        scenarioContext.setProvisionedUser(updated);
        scenarioContext.getResourceRegistry()
                .findByEmail(updated.email())
                .ifPresent(r -> r.updateUserData(updated));
        return updated;
    }

    public UserDetailsResponse.UserProfile fetchAccountFromApi(String email) {
        Response response = accountClient.getUserDetailByEmail(email);
        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        UserDetailsResponse details = accountClient.deserialize(response, UserDetailsResponse.class);
        scenarioContext.setApiUserProfile(details.user());
        return details.user();
    }

    public int fetchAccountStatusCodeFromApi(String email) {
        Response response = accountClient.getUserDetailByEmail(email);
        ApiAssertions.assertHttpStatus(response, 200);
        return ApiAssertions.extractApplicationCode(response);
    }

    public void deleteProvisionedAccountViaApi() {
        UserData user = scenarioContext.getProvisionedUser();
        Response response = accountClient.deleteAccount(
                new DeleteAccountRequest(user.email(), user.password()));
        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        scenarioContext.getResourceRegistry()
                .findByEmail(user.email())
                .ifPresent(r -> r.setStatus(ResourceStatus.CLEANED));
    }

    public AccountPage deleteAccountThroughUi() {
        new HeaderComponent(DriverFactory.getDriver()).deleteAccount();
        AccountPage accountPage = new AccountPage(DriverFactory.getDriver());
        if (accountPage.isAccountDeleted()) {
            UserData user = scenarioContext.getProvisionedUser();
            if (user != null) {
                scenarioContext.getResourceRegistry()
                        .findByEmail(user.email())
                        .ifPresent(r -> r.setStatus(ResourceStatus.CLEANED));
            }
        }
        return accountPage;
    }

    public void registerUiAccountOwnership(UserData user) {
        provisioner.registerUiCreatedAccount(user);
    }
}
