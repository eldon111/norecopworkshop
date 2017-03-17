package com.nerdery.norecop.workshop.pokemon.server.service;

import com.google.common.cache.Cache;
import com.nerdery.norecop.workshop.pokemon.server.model.Location;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SightingCacheService {
    private static final Logger LOG = LoggerFactory.getLogger(SightingCacheService.class);

    private final Cache<Location, PokemonSighting> sightings;

    @Autowired
    public SightingCacheService(final Cache<Location, PokemonSighting> sightings) {
        this.sightings = sightings;
    }

    public void registerSighting(final PokemonSighting sighting) {
        LOG.debug("Registering sighting {} at location {}.", sighting.getId(), sighting.getLocation());
        sightings.put(sighting.getLocation(), sighting);
    }

    public Optional<PokemonSighting> checkLocation(final Location location) {
        Optional<PokemonSighting> sighting = Optional.ofNullable(sightings.getIfPresent(location));
        sightings.invalidate(location);
        return sighting;
    }
}
