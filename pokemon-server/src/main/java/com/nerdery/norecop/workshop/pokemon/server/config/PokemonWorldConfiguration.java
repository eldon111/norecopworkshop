package com.nerdery.norecop.workshop.pokemon.server.config;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.nerdery.norecop.workshop.pokemon.server.PokemonRegistry;
import com.nerdery.norecop.workshop.pokemon.server.model.CoordinateSystem;
import com.nerdery.norecop.workshop.pokemon.server.model.Location;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.server.service.PeriodicSightingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.inject.Inject;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Configuration
public class PokemonWorldConfiguration {
    @Inject
    private Environment env;

    @Bean
    public PokemonRegistry getPokemonRegistry() {
        return PokemonRegistry.fromResource(env.getRequiredProperty("pokemon.registry.resource"));
    }

    @Bean
    public CoordinateSystem getCoordinateSystem() {
        return new CoordinateSystem(
                env.getRequiredProperty("pokemon.world.horizontal", Integer.class),
                env.getRequiredProperty("pokemon.world.vertical", Integer.class)
        );
    }

    @Bean
    public PeriodicSightingService.Configuration getPeriodicSightingServiceConfiguration() {
        return new PeriodicSightingService.Configuration(
                env.getRequiredProperty("pokemon.sightings.enabled", Boolean.class),
                env.getRequiredProperty("pokemon.sightings.delay.millis", Integer.class),
                env.getRequiredProperty("pokemon.sightings.initial.delay.millis", Integer.class)
        );
    }

    @Bean
    public Cache<Location, PokemonSighting> getPokemonSightingCache() {
        return CacheBuilder.newBuilder().expireAfterWrite(
                env.getRequiredProperty("pokemon.sightings.cache.ttl.seconds", Long.class),
                TimeUnit.SECONDS
        ).build();
    }
}
