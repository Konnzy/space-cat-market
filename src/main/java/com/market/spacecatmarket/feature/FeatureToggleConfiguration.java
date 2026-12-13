package com.market.spacecatmarket.feature;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.env.Environment;

import java.util.Map;

@Configuration(proxyBeanMethods = false)
@EnableAspectJAutoProxy
public class FeatureToggleConfiguration {

    @Bean
    public FeatureToggleService featureToggleService(Environment environment) {
        return new FeatureToggleService(Map.of(
                "cosmoCats", environment.getProperty("feature.cosmoCats.enabled", Boolean.class, false),
                "kittyProducts", environment.getProperty("feature.kittyProducts.enabled", Boolean.class, false)
        ));
    }
}
