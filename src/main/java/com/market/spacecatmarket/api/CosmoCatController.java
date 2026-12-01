package com.market.spacecatmarket.api;

import com.market.spacecatmarket.application.CosmoCatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CosmoCatController {

    private final CosmoCatService cosmoCatService;

    public CosmoCatController(CosmoCatService cosmoCatService) {
        this.cosmoCatService = cosmoCatService;
    }

    @GetMapping(path = "/api/v1/cosmo-cats", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<String> getCosmoCats() {
        return cosmoCatService.getCosmoCats();
    }
}
