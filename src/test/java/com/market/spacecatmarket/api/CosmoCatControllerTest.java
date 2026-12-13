package com.market.spacecatmarket.api;

import com.market.spacecatmarket.application.CosmoCatService;
import com.market.spacecatmarket.feature.FeatureToggleAspect;
import com.market.spacecatmarket.feature.FeatureToggleConfiguration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CosmoCatController.class)
@Import({CosmoCatService.class, FeatureToggleConfiguration.class, FeatureToggleAspect.class})
class CosmoCatControllerTest {
    private static final String PATH = "/api/v1/cosmo-cats";

    @Nested
    @TestPropertySource(properties = "feature.cosmoCats.enabled=true")
    class FeatureEnabled {

        @Test
        void returnsCosmoCats(@Autowired MockMvc mockMvc) throws Exception {
            mockMvc.perform(get(PATH).accept(APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                    .andExpect(content().json("""
                            ["Nova", "Orbit", "Comet"]
                            """));
        }
    }

    @Nested
    @TestPropertySource(properties = "feature.cosmoCats.enabled=false")
    class FeatureDisabled {

        @Test
        void returnsFeatureNotAvailableProblem(@Autowired MockMvc mockMvc) throws Exception {
            mockMvc.perform(get(PATH).accept(APPLICATION_JSON, APPLICATION_PROBLEM_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
                    .andExpect(content().json("""
                            {
                              "type": "https://cosmo-cats.market/errors/feature-not-available",
                              "title": "Feature not available",
                              "status": 404,
                              "detail": "Feature 'cosmoCats' is disabled.",
                              "instance": "/api/v1/cosmo-cats"
                            }
                            """));
        }
    }
}
