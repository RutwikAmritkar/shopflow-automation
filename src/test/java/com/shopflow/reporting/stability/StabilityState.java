package com.shopflow.reporting.stability;

/**
 * Evidence-based historical stability classifications.
 */
public enum StabilityState {
    INSUFFICIENT_HISTORY,
    STABLE_IN_OBSERVED_SAMPLE,
    SUSPECTED_FLAKY,
    CONSISTENTLY_FAILING,
    INFRASTRUCTURE_AFFECTED
}
