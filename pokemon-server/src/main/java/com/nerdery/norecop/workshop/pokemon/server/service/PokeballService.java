package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.model.ThrownPokeballEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PokeballService {
    private static final Logger LOG = LoggerFactory.getLogger(PokeballService.class);

    private final SightingCacheService sightingCacheService;

    @Autowired
    public PokeballService(final SightingCacheService sightingCacheService) {
        this.sightingCacheService = sightingCacheService;
    }

    public void processThrownPokeballEvent(ThrownPokeballEvent thrownPokeballEvent, String playerName) {
        //TODO process an incoming event
    }
}
