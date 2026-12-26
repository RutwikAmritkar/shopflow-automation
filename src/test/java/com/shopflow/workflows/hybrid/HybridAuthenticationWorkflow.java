package com.shopflow.workflows.hybrid;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.clients.AuthenticationApiClient;
import com.shopflow.api.models.request.VerifyLoginRequest;
import com.shopflow.components.HeaderComponent;
import com.shopflow.context.ScenarioContext;
import com.shopflow.driver.DriverFactory;
import com.shopflow.lifecycle.TestAccountProvisioner;
import com.shopflow.models.UserData;
import com.shopflow.workflows.AuthenticationWorkflow;
import io.restassured.response.Response;

/**
 * Hybrid facade coordinating API account provisioning/verification with Selenium login.
 */
public class HybridAuthenticationWorkflow {

    private final ScenarioContext scenarioContext;
    private final TestAccountProvisioner provisioner;
    private final AuthenticationApiClient authApiClient;
    private final AuthenticationWorkflow uiAuthWorkflow;

    public HybridAuthenticationWorkflow(
            ScenarioContext scenarioContext,
            TestAccountProvisioner provisioner,
            AuthenticationWorkflow uiAuthWorkflow) {
        this.scenarioContext = scenarioContext;
        this.provisioner = provisioner;
        this.authApiClient = new AuthenticationApiClient();
        this.uiAuthWorkflow = uiAuthWorkflow;
    }

    public UserData provisionCustomer() {
        return provisioner.provisionAccount();
    }

    public void verifyCredentialsViaApi(UserData user) {
        Response response = authApiClient.verifyLogin(
                new VerifyLoginRequest(user.email(), user.password()));
        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        ApiAssertions.assertResponseMessage(response, "User exists!");
    }

    public boolean loginThroughUi(UserData user) {
        uiAuthWorkflow.openLoginPage();
        return uiAuthWorkflow.login(user.email(), user.password());
    }

    public String getLoggedInUiUserName() {
        return new HeaderComponent(DriverFactory.getDriver()).getLoggedInUserName();
    }

    public ScenarioContext getScenarioContext() {
        return scenarioContext;
    }
}
