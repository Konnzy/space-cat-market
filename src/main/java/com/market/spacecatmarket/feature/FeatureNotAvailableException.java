package com.market.spacecatmarket.feature;

public class FeatureNotAvailableException extends RuntimeException {

    public FeatureNotAvailableException(String feature) {
        super("Feature '" + feature + "' is disabled.");
    }
}
