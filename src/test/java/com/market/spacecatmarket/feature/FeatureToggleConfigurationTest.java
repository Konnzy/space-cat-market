package com.market.spacecatmarket.feature;

import com.market.spacecatmarket.application.CosmoCatService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureToggleConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withInitializer(context -> context.getEnvironment().getPropertySources()
                    .replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                            new SystemEnvironmentPropertySource(
                                    StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, Map.of())))
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withUserConfiguration(
                    FeatureToggleConfiguration.class, FeatureToggleAspect.class, CosmoCatService.class);

    @Test
    void applicationPropertiesProvideTheDefaultFlags() {
        contextRunner.run(context -> {
            FeatureToggleService toggles = context.getBean(FeatureToggleService.class);

            assertFalse(context.getBean(CosmoCatService.class).getCosmoCats().isEmpty());
            assertFalse(toggles.isEnabled("kittyProducts"));
            assertFalse(toggles.isEnabled("unknownFeature"));
        });
    }

    @Test
    void environmentVariablesOverrideTheDefaultFlags() {
        contextRunner.withInitializer(context -> context.getEnvironment().getPropertySources()
                .replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                        new SystemEnvironmentPropertySource(
                                StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                                Map.of("FEATURE_COSMOCATS_ENABLED", "false",
                                        "FEATURE_KITTYPRODUCTS_ENABLED", "true"))))
                .run(context -> {
                    CosmoCatService cats = context.getBean(CosmoCatService.class);

                    assertThrows(FeatureNotAvailableException.class, cats::getCosmoCats);
                    assertTrue(context.getBean(FeatureToggleService.class).isEnabled("kittyProducts"));
                });
    }
}
