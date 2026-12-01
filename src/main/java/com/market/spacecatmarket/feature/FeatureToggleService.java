package com.market.spacecatmarket.feature;

import java.util.Map;

public class FeatureToggleService {

    private final Map<String, Boolean> flags;

    public FeatureToggleService(Map<String, Boolean> flags) {
        this.flags = Map.copyOf(flags);
    }

    public boolean isEnabled(String feature) {
        return flags.getOrDefault(feature, false);
    }
}
