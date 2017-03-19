package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.model.PokeballThrow;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Service that takes valid Pokeball Throws and determines whether or not a Pokemon was captured.
 */
@Component
public class PokeballThrowConsumer {
    private static final Logger LOG = LoggerFactory.getLogger(PokeballThrowConsumer.class);

    private final SightingCacheService sightingCacheService;
    private final CaptureCacheService captureCacheService;
    private final PlayerKeyCacheService playerKeyCacheService;

    @Autowired
    public PokeballThrowConsumer(final SightingCacheService sightingCacheService,
                                 final CaptureCacheService captureCacheService,
                                 final PlayerKeyCacheService playerKeyCacheService) {
        this.sightingCacheService = sightingCacheService;
        this.captureCacheService = captureCacheService;
        this.playerKeyCacheService = playerKeyCacheService;
    }

    public synchronized void handlePokeballThrow(final PokeballThrow pokeballThrow) {
        final Optional<PokemonSighting> sighting = sightingCacheService.checkLocation(pokeballThrow.getLocation());

        if (sighting.isPresent() && playerKeyCacheService.validate(pokeballThrow)) {
            handleCapture(pokeballThrow, sighting.get());
        } else {
            handleMiss(pokeballThrow);
        }
    }

    private void handleCapture(final PokeballThrow pokeballThrow, final PokemonSighting sighting) {
        LOG.info("[{}] Trainer captured Pokemon \'{}\' with {} CP at Location {}, and placed it in slot {}", pokeballThrow.getTrainerName(),
                sighting.getPokemon().getName(), sighting.getPokemon().getCapturePoints(), pokeballThrow.getLocation(), pokeballThrow.getSlot());
        captureCacheService.capturePokemon(pokeballThrow.getTrainerName(), sighting.getPokemon(), pokeballThrow.getSlot());
    }

    private void handleMiss(final PokeballThrow pokeballThrow) {
        LOG.info("[{}] Trainer threw a Pokeball at Location {} and missed!", pokeballThrow.getTrainerName(),
                pokeballThrow.getLocation());
    }
}
