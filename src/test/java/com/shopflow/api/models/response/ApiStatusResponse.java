package com.shopflow.api.models.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Standard application-level status and message envelope returned by AutomationExercise APIs.
 */
public record ApiStatusResponse(
        @JsonProperty("responseCode") int responseCode,
        @JsonProperty("message") String message
) {
}
