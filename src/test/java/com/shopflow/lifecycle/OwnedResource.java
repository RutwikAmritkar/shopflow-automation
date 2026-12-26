package com.shopflow.lifecycle;

import com.shopflow.models.UserData;
import com.shopflow.utils.SensitiveDataMasker;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Tracks ownership and lifecycle state of a scenario-created customer account
 * without exposing plaintext credentials in toString().
 */
public final class OwnedResource {

    private static final String EXECUTION_ID = UUID.randomUUID().toString().substring(0, 8);

    private final String executionId;
    private final String scenarioId;
    private final String resourceType;
    private final String creationSource;
    private final Instant createdAt;
    private UserData userData;
    private ResourceStatus status;
    private String cleanupError;

    private OwnedResource(
            String scenarioId,
            String creationSource,
            UserData userData,
            ResourceStatus initialStatus) {
        this.executionId = EXECUTION_ID;
        this.scenarioId = Objects.requireNonNull(scenarioId);
        this.resourceType = "CUSTOMER_ACCOUNT";
        this.creationSource = Objects.requireNonNull(creationSource);
        this.userData = Objects.requireNonNull(userData);
        this.status = Objects.requireNonNull(initialStatus);
        this.createdAt = Instant.now();
    }

    public static OwnedResource customerAccount(
            String scenarioId,
            String creationSource,
            UserData userData,
            ResourceStatus initialStatus) {
        return new OwnedResource(scenarioId, creationSource, userData, initialStatus);
    }

    public String getExecutionId() {
        return executionId;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getCreationSource() {
        return creationSource;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UserData getUserData() {
        return userData;
    }

    public void updateUserData(UserData updated) {
        this.userData = Objects.requireNonNull(updated);
    }

    public ResourceStatus getStatus() {
        return status;
    }

    public void setStatus(ResourceStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public String getCleanupError() {
        return cleanupError;
    }

    public void setCleanupError(String cleanupError) {
        this.cleanupError = cleanupError;
    }

    public boolean requiresCleanup() {
        return status == ResourceStatus.CREATED
                || status == ResourceStatus.CREATION_UNCERTAIN
                || status == ResourceStatus.CLEANUP_PENDING;
    }

    @Override
    public String toString() {
        return "OwnedResource[scenarioId=" + scenarioId
                + ", type=" + resourceType
                + ", source=" + creationSource
                + ", identity=" + SensitiveDataMasker.maskEmail(userData.email())
                + ", status=" + status
                + "]";
    }
}
