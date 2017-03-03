package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.PokemonRegistry;
import com.nerdery.norecop.workshop.pokemon.server.model.CoordinateSystem;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSightingSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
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
    private CaptureCacheService captureCacheService;
    private PokemonSightingSender sender;
    private Configuration configuration;

    private final Timer timer = new Timer();

    @Autowired
    public PeriodicSightingService(final PokemonRegistry registry,
                                   final CoordinateSystem coordinateSystem,
                                   final SightingCacheService sightingCacheService,
                                   final CaptureCacheService captureCacheService,
                                   final PokemonSightingSender sender,
                                   final Configuration configuration) {
        this.registry = registry;
        this.coordinateSystem = coordinateSystem;
        this.sightingCacheService = sightingCacheService;
        this.captureCacheService = captureCacheService;
        this.sender = sender;
        this.configuration = configuration;
    }

    /**
     * Start a periodic process that generates new sightings.
     */
    @PostConstruct
    public void start() {
        if (configuration.isEnabled()) {
            LOG.info("[STARTUP] Initializing the sighting service with {}ms between sightings. (Startup Delay = {}ms)",
                    configuration.getMillisBetweenSightings(), configuration.getMillisInitialDelay());
            timer.schedule(sightingsTask(), configuration.getMillisInitialDelay());
        } else {
            LOG.warn("[STARTUP] The PeriodicSightingService is disabled by configuration - no Pokemon Sightings will be generated.");
        }
    }

    @PreDestroy
    public void stop() {
        LOG.debug("[SHUTDOWN] Shutting down the sighting service.");
        timer.cancel();
    }

    private TimerTask sightingsTask() {
        return new TimerTask() {
            @Override
            public void run() {
                final PokemonSighting sighting = getRandomizedPokemonSighting();
                sightingCacheService.registerSighting(sighting);
                sender.sendPokemon(sighting);

                int numPlayers = captureCacheService.getAllTrainers().size();
                timer.schedule(sightingsTask(), configuration.getMillisBetweenSightings() / Math.max(1, numPlayers));
            }
        };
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
        private final boolean enabled;
        private final int millisBetweenSightings;
        private final int millisInitialDelay;

        public Configuration(final boolean enabled,
                             final int millisBetweenSightings,
                             final int millisInitialDelay) {
            this.enabled = enabled;
            this.millisBetweenSightings = millisBetweenSightings;
            this.millisInitialDelay = millisInitialDelay;
        }

        boolean isEnabled() {
            return enabled;
        }

        int getMillisBetweenSightings() {
            return millisBetweenSightings;
        }

        int getMillisInitialDelay() {
            return millisInitialDelay;
        }
    }
}
