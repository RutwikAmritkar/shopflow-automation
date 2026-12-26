package com.shopflow.tests.api;

import com.shopflow.api.clients.AccountApiClient;
import com.shopflow.api.clients.AuthenticationApiClient;
import com.shopflow.api.clients.BrandApiClient;
import com.shopflow.api.clients.ProductApiClient;
import com.shopflow.api.services.AccountLifecycleService;
import org.testng.annotations.AfterMethod;

/**
 * Base class for standalone REST Assured API tests providing isolated clients
 * and guaranteed ThreadLocal account cleanup.
 */
public abstract class BaseApiTest {

    protected final ProductApiClient productClient = new ProductApiClient();
    protected final BrandApiClient brandClient = new BrandApiClient();
    protected final AuthenticationApiClient authClient = new AuthenticationApiClient();
    protected final AccountApiClient accountClient = new AccountApiClient();
    protected final AccountLifecycleService lifecycleService = new AccountLifecycleService(accountClient);

    @AfterMethod(alwaysRun = true)
    public void cleanupOwnedAccounts() {
        lifecycleService.cleanupTrackedAccounts();
    }
}
