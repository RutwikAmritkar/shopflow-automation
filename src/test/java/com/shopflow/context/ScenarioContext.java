package com.shopflow.context;

import com.shopflow.api.models.response.ProductResponse;
import com.shopflow.api.models.response.UserDetailsResponse;
import com.shopflow.lifecycle.ResourceRegistry;
import com.shopflow.models.ProductData;
import com.shopflow.models.UserData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Strongly typed, scenario-scoped dependency-injected context managed by PicoContainer.
 */
public class ScenarioContext {

    private final String scenarioId;
    private final ResourceRegistry resourceRegistry;
    private final Map<String, Object> customData = new HashMap<>();

    private String scenarioName;
    private boolean apiOnly;
    private UserData provisionedUser;
    private UserDetailsResponse.UserProfile apiUserProfile;
    private ProductResponse selectedApiProduct;
    private ProductData selectedUiProduct;
    private String searchTerm;
    private List<ProductResponse> apiSearchResults = List.of();
    private long setupDurationMs;
    private long cleanupDurationMs;
    private final long scenarioStartMs = System.currentTimeMillis();

    public long getScenarioDurationMs() {
        return System.currentTimeMillis() - scenarioStartMs;
    }

    public ScenarioContext() {
        this.scenarioId = UUID.randomUUID().toString().substring(0, 8);
        this.resourceRegistry = new ResourceRegistry();
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public ResourceRegistry getResourceRegistry() {
        return resourceRegistry;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public boolean isApiOnly() {
        return apiOnly;
    }

    public void setApiOnly(boolean apiOnly) {
        this.apiOnly = apiOnly;
    }

    public UserData getProvisionedUser() {
        return provisionedUser;
    }

    public void setProvisionedUser(UserData provisionedUser) {
        this.provisionedUser = provisionedUser;
    }

    public UserDetailsResponse.UserProfile getApiUserProfile() {
        return apiUserProfile;
    }

    public void setApiUserProfile(UserDetailsResponse.UserProfile apiUserProfile) {
        this.apiUserProfile = apiUserProfile;
    }

    public ProductResponse getSelectedApiProduct() {
        return selectedApiProduct;
    }

    public void setSelectedApiProduct(ProductResponse selectedApiProduct) {
        this.selectedApiProduct = selectedApiProduct;
    }

    public ProductData getSelectedUiProduct() {
        return selectedUiProduct;
    }

    public void setSelectedUiProduct(ProductData selectedUiProduct) {
        this.selectedUiProduct = selectedUiProduct;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public List<ProductResponse> getApiSearchResults() {
        return apiSearchResults;
    }

    public void setApiSearchResults(List<ProductResponse> apiSearchResults) {
        this.apiSearchResults = apiSearchResults;
    }

    public long getSetupDurationMs() {
        return setupDurationMs;
    }

    public void addSetupDurationMs(long ms) {
        this.setupDurationMs += ms;
    }

    public long getCleanupDurationMs() {
        return cleanupDurationMs;
    }

    public void addCleanupDurationMs(long ms) {
        this.cleanupDurationMs += ms;
    }

    public void set(String key, Object value) {
        customData.put(key, value);
    }

    public <T> Optional<T> get(String key, Class<T> type) {
        Object value = customData.get(key);
        return value == null ? Optional.empty() : Optional.of(type.cast(value));
    }
}
