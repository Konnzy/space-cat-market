package com.market.spacecatmarket.feature;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FeatureToggleAspect {

    private final FeatureToggleService featureToggleService;

    public FeatureToggleAspect(FeatureToggleService featureToggleService) {
        this.featureToggleService = featureToggleService;
    }

    @Around(value = "@annotation(requirement)", argNames = "invocation,requirement")
    public Object checkFeature(ProceedingJoinPoint invocation, RequiresFeature requirement) throws Throwable {
        if (!featureToggleService.isEnabled(requirement.value())) {
            throw new FeatureNotAvailableException(requirement.value());
        }
        return invocation.proceed();
    }
}
