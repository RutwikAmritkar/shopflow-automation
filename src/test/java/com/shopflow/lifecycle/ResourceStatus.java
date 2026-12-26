package com.shopflow.lifecycle;

/**
 * Lifecycle states for scenario-owned test resources.
 */
public enum ResourceStatus {
    PENDING_CREATION,
    CREATED,
    CREATION_UNCERTAIN,
    CLEANUP_PENDING,
    CLEANED,
    CLEANUP_FAILED
}
