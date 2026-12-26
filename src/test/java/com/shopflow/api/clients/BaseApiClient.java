package com.shopflow.api.clients;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopflow.api.specifications.RequestSpecFactory;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Base composition helper for domain-specific REST Assured API clients.
 * Handles isolated request execution and explicit Jackson deserialization
 * (required because AutomationExercise returns JSON with text/html Content-Type).
 */
public abstract class BaseApiClient {

    private final RequestSpecFactory specFactory;
    private final ObjectMapper objectMapper;

    protected BaseApiClient() {
        this(new RequestSpecFactory());
    }

    protected BaseApiClient(RequestSpecFactory specFactory) {
        this.specFactory = specFactory;
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
    }

    protected Response get(String path) {
        return specFactory.createQuerySpec().when().get(path);
    }

    protected Response getWithQueryParams(String path, Map<String, String> queryParams) {
        RequestSpecification spec = specFactory.createQuerySpec();
        if (queryParams != null && !queryParams.isEmpty()) {
            spec.queryParams(queryParams);
        }
        return spec.when().get(path);
    }

    protected Response postForm(String path, Map<String, String> formParams) {
        RequestSpecification spec = specFactory.createFormUrlEncodedSpec();
        if (formParams != null && !formParams.isEmpty()) {
            spec.formParams(formParams);
        }
        return spec.when().post(path);
    }

    protected Response putForm(String path, Map<String, String> formParams) {
        RequestSpecification spec = specFactory.createFormUrlEncodedSpec();
        if (formParams != null && !formParams.isEmpty()) {
            spec.formParams(formParams);
        }
        return spec.when().put(path);
    }

    protected Response deleteForm(String path, Map<String, String> formParams) {
        RequestSpecification spec = specFactory.createFormUrlEncodedSpec();
        if (formParams != null && !formParams.isEmpty()) {
            spec.formParams(formParams);
        }
        return spec.when().delete(path);
    }

    protected Response delete(String path) {
        return specFactory.createQuerySpec().when().delete(path);
    }

    public <T> T deserialize(Response response, Class<T> targetType) {
        String body = response.asString();
        try {
            return objectMapper.readValue(body, targetType);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Failed to deserialize response body to " + targetType.getSimpleName() + ": " + body, e);
        }
    }
}
