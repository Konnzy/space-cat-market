package com.market.spacecatmarket.application;

import com.market.spacecatmarket.feature.RequiresFeature;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CosmoCatService {

    @RequiresFeature("cosmoCats")
    public List<String> getCosmoCats() {
        return List.of("Nova", "Orbit", "Comet");
    }
}
