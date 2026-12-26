package com.shopflow.lifecycle;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.clients.AccountApiClient;
import com.shopflow.api.models.request.DeleteAccountRequest;
import com.shopflow.context.ScenarioContext;
import com.shopflow.models.UserData;
import com.shopflow.utils.SensitiveDataMasker;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Coordinates failure-resilient, WebDriver-independent API cleanup for all scenario-owned resources.
 */
public class CleanupCoordinator {

    private static final Logger log = LoggerFactory.getLogger(CleanupCoordinator.class);

    private final ScenarioContext scenarioContext;
    private final AccountApiClient accountClient;

    public CleanupCoordinator(ScenarioContext scenarioContext) {
        this(scenarioContext, new AccountApiClient());
    }

    public CleanupCoordinator(ScenarioContext scenarioContext, AccountApiClient accountClient) {
        this.scenarioContext = scenarioContext;
        this.accountClient = accountClient;
    }

    public CleanupSummary cleanupScenarioResources() {
        long start = System.currentTimeMillis();
        List<OwnedResource> pending = scenarioContext.getResourceRegistry().getPendingCleanup();
        int cleaned = 0;
        int failed = 0;

        for (OwnedResource resource : pending) {
            UserData user = resource.getUserData();
            try {
                Response response = accountClient.deleteAccount(
                        new DeleteAccountRequest(user.email(), user.password()));
                int code = ApiAssertions.extractApplicationCode(response);
                if (code == 200 || code == 404) {
                    resource.setStatus(ResourceStatus.CLEANED);
                    cleaned++;
                    log.info("Cleaned scenario resource [email={}, responseCode={}]",
                            SensitiveDataMasker.maskEmail(user.email()), code);
                } else {
                    resource.setStatus(ResourceStatus.CLEANUP_FAILED);
                    resource.setCleanupError("Unexpected responseCode=" + code);
                    failed++;
                    log.warn("Unexpected cleanup responseCode={} for [email={}]",
                            code, SensitiveDataMasker.maskEmail(user.email()));
                }
            } catch (Exception e) {
                resource.setStatus(ResourceStatus.CLEANUP_FAILED);
                resource.setCleanupError(e.getMessage());
                failed++;
                log.warn("Cleanup failed for [email={}]: {}",
                        SensitiveDataMasker.maskEmail(user.email()), e.getMessage());
            }
        }

        long duration = System.currentTimeMillis() - start;
        scenarioContext.addCleanupDurationMs(duration);
        return new CleanupSummary(pending.size(), cleaned, failed, duration);
    }

    public record CleanupSummary(int attempted, int cleaned, int failed, long durationMs) {
        public boolean hasFailures() {
            return failed > 0;
        }
    }
}
