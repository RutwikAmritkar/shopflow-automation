package com.shopflow.reporting.classification;

/**
 * Deterministic failure categories for automated triage and root-cause investigation.
 */
public enum FailureCategory {
    BUSINESS_ASSERTION_FAILURE,
    UI_LOCATOR_FAILURE,
    UI_SYNCHRONIZATION_FAILURE,
    API_TRANSPORT_FAILURE,
    API_CONTRACT_FAILURE,
    TEST_DATA_FAILURE,
    BROWSER_STARTUP_FAILURE,
    GRID_INFRASTRUCTURE_FAILURE,
    NETWORK_FAILURE,
    CONFIGURATION_FAILURE,
    RESOURCE_CLEANUP_FAILURE,
    FRAMEWORK_FAILURE,
    UNKNOWN_FAILURE
}
