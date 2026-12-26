package com.shopflow.tests.api.accounts;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.models.request.AccountFormRequest;
import com.shopflow.api.models.request.DeleteAccountRequest;
import com.shopflow.api.models.request.VerifyLoginRequest;
import com.shopflow.api.models.response.UserDetailsResponse;
import com.shopflow.models.AddressData;
import com.shopflow.models.UserData;
import com.shopflow.tests.api.BaseApiTest;
import com.shopflow.utils.TestDataFactory;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AccountApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "contract", "accounts"})
    public void createAccountSucceedsAndIsRetrievable() {
        UserData user = TestDataFactory.randomUser();
        Response createResponse = lifecycleService.createOwnedTestAccount(user);

        ApiAssertions.assertHttpStatus(createResponse, 200);
        ApiAssertions.assertApplicationResponseCode(createResponse, 201);
        ApiAssertions.assertResponseMessage(createResponse, "User created!");
        ApiAssertions.assertSchema(createResponse, "schemas/api-status.schema.json");

        Response detailResponse = accountClient.getUserDetailByEmail(user.email());
        ApiAssertions.assertHttpStatus(detailResponse, 200);
        ApiAssertions.assertApplicationResponseCode(detailResponse, 200);
        ApiAssertions.assertSchema(detailResponse, "schemas/user-details-response.schema.json");

        UserDetailsResponse details = accountClient.deserialize(detailResponse, UserDetailsResponse.class);
        assertThat(details.user().email()).isEqualTo(user.email());
        assertThat(details.user().firstName()).isEqualTo(user.firstName());
        assertThat(details.user().lastName()).isEqualTo(user.lastName());
    }

    @Test(groups = {"api", "regression", "negative", "accounts"})
    public void duplicateAccountCreationIsRejected() {
        UserData user = TestDataFactory.randomUser();
        ApiAssertions.assertApplicationResponseCode(lifecycleService.createOwnedTestAccount(user), 201);

        Response duplicateResponse = accountClient.createAccount(AccountFormRequest.fromUserData(user));

        ApiAssertions.assertHttpStatus(duplicateResponse, 200);
        ApiAssertions.assertApplicationResponseCode(duplicateResponse, 400);
        ApiAssertions.assertResponseMessage(duplicateResponse, "Email already exists!");
        ApiAssertions.assertSchema(duplicateResponse, "schemas/api-status.schema.json");
    }

    @Test(groups = {"api", "regression", "negative", "contract", "accounts"})
    public void createAccountMissingRequiredFieldsReturns400() {
        UserData user = TestDataFactory.randomUser();
        AccountFormRequest incomplete = AccountFormRequest.builder()
                .param("name", user.fullName())
                .param("email", user.email())
                .build();

        Response response = accountClient.createAccount(incomplete);

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 400);
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }

    @Test(groups = {"api", "regression", "negative", "accounts"})
    public void getUserDetailForNonexistentEmailReturns404() {
        Response response = accountClient.getUserDetailByEmail(TestDataFactory.uniqueEmail("ghost"));

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 404);
        ApiAssertions.assertResponseMessage(response, "Account not found");
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }

    @Test(groups = {"api", "regression", "negative", "contract", "accounts"})
    public void getUserDetailMissingEmailReturns400() {
        Response response = accountClient.getUserDetailByEmail(null);

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 400);
        ApiAssertions.assertResponseMessage(response, "email parameter is missing");
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }

    @Test(groups = {"api", "regression", "positive", "accounts"})
    public void updateAccountModifiesProfileAndPersists() {
        UserData original = TestDataFactory.randomUser();
        ApiAssertions.assertApplicationResponseCode(lifecycleService.createOwnedTestAccount(original), 201);

        AddressData updatedAddress = AddressData.builder()
                .company("ShopFlow Updated Corp")
                .addressLine1("742 Updated Ave")
                .country("United States")
                .state("California")
                .city("San Jose")
                .postalCode("95112")
                .mobileNumber("5559876543")
                .build();
        UserData updatedUser = new UserData(
                original.title(),
                "UpdatedFirst",
                original.lastName(),
                original.email(),
                original.password(),
                original.birthDay(),
                original.birthMonth(),
                original.birthYear(),
                updatedAddress);

        Response updateResponse = accountClient.updateAccount(AccountFormRequest.fromUserData(updatedUser));
        ApiAssertions.assertHttpStatus(updateResponse, 200);
        ApiAssertions.assertApplicationResponseCode(updateResponse, 200);
        ApiAssertions.assertResponseMessage(updateResponse, "User updated!");

        Response detailResponse = accountClient.getUserDetailByEmail(original.email());
        UserDetailsResponse details = accountClient.deserialize(detailResponse, UserDetailsResponse.class);
        assertThat(details.user().firstName()).isEqualTo("UpdatedFirst");
        assertThat(details.user().city()).isEqualTo("San Jose");
        assertThat(details.user().lastName()).isEqualTo(original.lastName());
    }

    @Test(groups = {"api", "regression", "positive", "accounts"})
    public void deleteAccountRemovesUserAndRejectsSubsequentLookup() {
        UserData user = TestDataFactory.randomUser();
        ApiAssertions.assertApplicationResponseCode(lifecycleService.createOwnedTestAccount(user), 201);

        Response deleteResponse = accountClient.deleteAccount(
                new DeleteAccountRequest(user.email(), user.password()));
        ApiAssertions.assertHttpStatus(deleteResponse, 200);
        ApiAssertions.assertApplicationResponseCode(deleteResponse, 200);
        ApiAssertions.assertResponseMessage(deleteResponse, "Account deleted!");

        Response lookupAfterDelete = accountClient.getUserDetailByEmail(user.email());
        ApiAssertions.assertApplicationResponseCode(lookupAfterDelete, 404);
    }

    @Test(groups = {"api", "regression", "negative", "accounts"})
    public void deleteNonexistentAccountReturns404() {
        Response response = accountClient.deleteAccount(
                new DeleteAccountRequest(TestDataFactory.uniqueEmail("absent"), "Pass!123"));

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 404);
        ApiAssertions.assertResponseMessage(response, "Account not found!");
    }

    @Test(groups = {"api", "regression", "positive", "accounts", "e2e"})
    public void endToEndAccountLifecycleWorkflow() {
        UserData user = TestDataFactory.randomUser();

        ApiAssertions.assertApplicationResponseCode(lifecycleService.createOwnedTestAccount(user), 201);
        ApiAssertions.assertApplicationResponseCode(accountClient.getUserDetailByEmail(user.email()), 200);
        ApiAssertions.assertApplicationResponseCode(
                authClient.verifyLogin(new VerifyLoginRequest(user.email(), user.password())), 200);

        UserData updated = new UserData(
                user.title(), "Lifecycle", user.lastName(), user.email(), user.password(),
                user.birthDay(), user.birthMonth(), user.birthYear(), user.address());
        ApiAssertions.assertApplicationResponseCode(
                accountClient.updateAccount(AccountFormRequest.fromUserData(updated)), 200);

        UserDetailsResponse retrieved = accountClient.deserialize(
                accountClient.getUserDetailByEmail(user.email()), UserDetailsResponse.class);
        assertThat(retrieved.user().firstName()).isEqualTo("Lifecycle");
        assertThat(retrieved.user().lastName()).isEqualTo(user.lastName());

        ApiAssertions.assertApplicationResponseCode(
                accountClient.deleteAccount(new DeleteAccountRequest(user.email(), user.password())), 200);
        ApiAssertions.assertApplicationResponseCode(accountClient.getUserDetailByEmail(user.email()), 404);
        ApiAssertions.assertApplicationResponseCode(
                authClient.verifyLogin(new VerifyLoginRequest(user.email(), user.password())), 404);
    }
}
