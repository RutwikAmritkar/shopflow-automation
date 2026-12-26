package com.shopflow.lifecycle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Scenario-scoped registry of owned resources requiring deterministic API cleanup.
 */
public class ResourceRegistry {

    private final List<OwnedResource> resources = new ArrayList<>();

    public void register(OwnedResource resource) {
        resources.add(resource);
    }

    public Optional<OwnedResource> findByEmail(String email) {
        return resources.stream()
                .filter(r -> r.getUserData().email().equalsIgnoreCase(email))
                .findFirst();
    }

    public List<OwnedResource> getPendingCleanup() {
        return resources.stream()
                .filter(OwnedResource::requiresCleanup)
                .toList();
    }

    public List<OwnedResource> getAll() {
        return Collections.unmodifiableList(resources);
    }
}
