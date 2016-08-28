package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.PokemonRegistry;
import com.nerdery.norecop.workshop.pokemon.server.model.CoordinateSystem;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Service that generates Pokemon sightings at regular intervals.
 *
 * This service operates off of a fixed delay (in milliseconds) between sightings. Each generated sighting is cached
 * and made available for Pokeball throws.
 */
@Service
public class PeriodicSightingService {
    private static final Logger LOG = LoggerFactory.getLogger(PeriodicSightingService.class);

    private PokemonRegistry registry;
    private CoordinateSystem coordinateSystem;
    private SightingCacheService sightingCacheService;
    private PokemonSender sender;
    private Configuration configuration;

    private final Timer timer = new Timer();

    @Autowired
    public PeriodicSightingService(final PokemonRegistry registry,
                                   final CoordinateSystem coordinateSystem,
                                   final SightingCacheService sightingCacheService,
                                   final PokemonSender sender,
                                   final Configuration configuration) {
        this.registry = registry;
        this.coordinateSystem = coordinateSystem;
        this.sightingCacheService = sightingCacheService;
        this.sender = sender;
        this.configuration = configuration;
    }

    /**
     * Start a periodic process that generates new sightings.
     */
    public void start() {
        LOG.info("[STARTUP] Initializing the sighting service with {}ms between sightings.", configuration.getMillisBetweenSightings());
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                final PokemonSighting sighting = getRandomizedPokemonSighting();
                sightingCacheService.registerSighting(sighting);
                sender.sendPokemon(sighting);
            }
        }, 0L, configuration.getMillisBetweenSightings());
    }

    public void stop() {
        LOG.debug("[SHUTDOWN] Shutting down the sighting service.");
        timer.cancel();
    }

    private PokemonSighting getRandomizedPokemonSighting() {
        return PokemonSighting.newSighting()
                .withRandomId()
                .withLocation(coordinateSystem.randomLocation())
                .withPokemon(registry.randomPokemon())
                .withNow()
                .build();
    }

    public static final class Configuration {
        private final int millisBetweenSightings;

        public Configuration(final int millisBetweenSightings) {
            this.millisBetweenSightings = millisBetweenSightings;
        }

        int getMillisBetweenSightings() {
            return millisBetweenSightings;
        }
    }
}
