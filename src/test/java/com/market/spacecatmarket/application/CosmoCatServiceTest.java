package com.market.spacecatmarket.application;

import com.market.spacecatmarket.feature.FeatureNotAvailableException;
import com.market.spacecatmarket.feature.FeatureToggleAspect;
import com.market.spacecatmarket.feature.FeatureToggleService;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CosmoCatServiceTest {

    @Test
    void getCosmoCats_whenEnabled_returnsCats() {
        CosmoCatService service = createProxiedService(true);

        assertEquals(List.of("Nova", "Orbit", "Comet"), service.getCosmoCats());
    }

    @Test
    void getCosmoCats_whenDisabled_throwsFeatureNotAvailableException() {
        CosmoCatService service = createProxiedService(false);

        assertThrows(FeatureNotAvailableException.class, service::getCosmoCats);
    }

    private CosmoCatService createProxiedService(boolean enabled) {
        FeatureToggleService toggles = new FeatureToggleService(Map.of("cosmoCats", enabled));
        AspectJProxyFactory factory = new AspectJProxyFactory(new CosmoCatService());
        factory.addAspect(new FeatureToggleAspect(toggles));
        return factory.getProxy();
    }
}
