package com.shopflow.api.services;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.clients.AccountApiClient;
import com.shopflow.api.models.request.AccountFormRequest;
import com.shopflow.api.models.request.DeleteAccountRequest;
import com.shopflow.models.UserData;
import com.shopflow.utils.SensitiveDataMasker;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Parallel-safe API account lifecycle manager for provisioning and cleaning up
 * test-owned accounts via ThreadLocal tracking.
 */
public class AccountLifecycleService {

    private static final Logger log = LoggerFactory.getLogger(AccountLifecycleService.class);
    private static final ThreadLocal<List<UserData>> OWNED_ACCOUNTS =
            ThreadLocal.withInitial(ArrayList::new);

    private final AccountApiClient accountClient;

    public AccountLifecycleService() {
        this(new AccountApiClient());
    }

    public AccountLifecycleService(AccountApiClient accountClient) {
        this.accountClient = Objects.requireNonNull(accountClient, "accountClient must not be null");
    }

    public Response createOwnedTestAccount(UserData user) {
        OWNED_ACCOUNTS.get().add(user);
        Response response = accountClient.createAccount(AccountFormRequest.fromUserData(user));
        int appCode = ApiAssertions.extractApplicationCode(response);
        if (appCode != 201) {
            OWNED_ACCOUNTS.get().remove(user);
        } else {
            log.info("Provisioned owned test account [email={}]", SensitiveDataMasker.maskEmail(user.email()));
        }
        return response;
    }

    public void trackOwnedAccount(UserData user) {
        OWNED_ACCOUNTS.get().add(user);
    }

    public void replaceTrackedAccount(UserData updatedUser) {
        List<UserData> list = OWNED_ACCOUNTS.get();
        list.removeIf(u -> u.email().equalsIgnoreCase(updatedUser.email()));
        list.add(updatedUser);
    }

    public int getTrackedCount() {
        return OWNED_ACCOUNTS.get().size();
    }

    public void cleanupTrackedAccounts() {
        List<UserData> accounts = new ArrayList<>(OWNED_ACCOUNTS.get());
        try {
            for (UserData user : accounts) {
                deleteSafely(user);
            }
        } finally {
            OWNED_ACCOUNTS.remove();
        }
    }

    private void deleteSafely(UserData user) {
        try {
            Response response = accountClient.deleteAccount(
                    new DeleteAccountRequest(user.email(), user.password()));
            int code = ApiAssertions.extractApplicationCode(response);
            if (code == 200 || code == 404) {
                log.info("Cleaned up owned account [email={}, responseCode={}]",
                        SensitiveDataMasker.maskEmail(user.email()), code);
            } else {
                log.warn("Unexpected cleanup response for [email={}, responseCode={}]",
                        SensitiveDataMasker.maskEmail(user.email()), code);
            }
        } catch (Exception e) {
            log.warn("Cleanup failed for [email={}]: {}",
                    SensitiveDataMasker.maskEmail(user.email()), e.getMessage());
        }
    }
}
