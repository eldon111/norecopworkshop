package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.PokemonRegistry;
import com.nerdery.norecop.workshop.pokemon.server.model.CoordinateSystem;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Service that generates Pokemon sightings at regular intervals.
 * This service operates off of a fixed delay (in milliseconds) between sightings.
 */
@Service
public class PeriodicSightingService {
    @Autowired
    private PokemonRegistry registry;

    @Autowired
    private CoordinateSystem coordinateSystem;

    @Autowired
    private PokemonSender sender;

    @Autowired
    private Configuration configuration;

    private final Timer timer = new Timer();

    public PeriodicSightingService(final PokemonRegistry registry,
                                   final CoordinateSystem coordinateSystem,
                                   final PokemonSender sender,
                                   final Configuration configuration) {
        this.registry = registry;
        this.coordinateSystem = coordinateSystem;
        this.sender = sender;
        this.configuration = configuration;
    }

    public void start() {
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                provideRandomizedPokemonSighting();
            }
        }, 0L, configuration.getMillisBetweenSightings());
    }

    public void stop() {
        timer.cancel();
    }

    private void provideRandomizedPokemonSighting() {
        sender.sendPokemon(PokemonSighting.newSighting()
                .withRandomId()
                .withLocation(coordinateSystem.randomLocation())
                .withPokemon(registry.randomPokemon())
                .withNow()
                .build());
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
