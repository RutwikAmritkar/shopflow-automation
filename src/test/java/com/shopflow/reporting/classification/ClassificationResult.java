package com.shopflow.reporting.classification;

/**
 * Structured failure classification output distinguishing category, confidence, and next steps.
 */
public record ClassificationResult(
        FailureCategory category,
        String confidence,
        String probableCause,
        String recommendedInvestigation
) {
}
