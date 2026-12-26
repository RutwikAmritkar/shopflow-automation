package com.shopflow.api.filters;

import com.shopflow.utils.SensitiveDataMasker;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST Assured filter that logs API requests, transport status, and response timings
 * while masking credentials, tokens, and sensitive form parameters.
 */
public class SanitizedLoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(SanitizedLoggingFilter.class);
    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password", "passwd", "pwd", "secret", "token", "api_key", "apikey", "authorization", "cookie");

    private final boolean logRequestDetails;
    private final boolean logResponseDetails;

    public SanitizedLoggingFilter(boolean logRequestDetails, boolean logResponseDetails) {
        this.logRequestDetails = logRequestDetails;
        this.logResponseDetails = logResponseDetails;
    }

    @Override
    public Response filter(
            FilterableRequestSpecification requestSpec,
            FilterableResponseSpecification responseSpec,
            FilterContext ctx) {
        if (logRequestDetails) {
            log.info("API Request -> {} {} | formParams={}",
                    requestSpec.getMethod(),
                    requestSpec.getURI(),
                    sanitizeMap(requestSpec.getFormParams()));
        } else {
            log.debug("API Request -> {} {}", requestSpec.getMethod(), requestSpec.getURI());
        }

        Response response = ctx.next(requestSpec, responseSpec);

        log.info("API Response <- {} {} | httpStatus={} | durationMs={}",
                requestSpec.getMethod(),
                requestSpec.getURI(),
                response.getStatusCode(),
                response.getTime());

        if (logResponseDetails) {
            log.debug("API Response Body: {}", SensitiveDataMasker.mask(response.asString()));
        }
        return response;
    }

    public static Map<String, String> sanitizeMap(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return Map.of();
        }
        return params.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> isSensitiveKey(entry.getKey())
                                ? "****"
                                : SensitiveDataMasker.mask(String.valueOf(entry.getValue()))));
    }

    private static boolean isSensitiveKey(String key) {
        if (key == null) {
            return false;
        }
        String lower = key.toLowerCase();
        return SENSITIVE_KEYS.stream().anyMatch(lower::contains);
    }
}
