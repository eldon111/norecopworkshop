package com.nerdery.norecop.workshop.pokemon.server.config;

import com.nerdery.norecop.workshop.pokemon.server.PokemonRegistry;
import com.nerdery.norecop.workshop.pokemon.server.model.CoordinateSystem;
import com.nerdery.norecop.workshop.pokemon.server.service.PeriodicSightingService;
import com.nerdery.norecop.workshop.pokemon.server.service.PokemonService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.inject.Inject;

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
                env.getRequiredProperty("pokemon.sightings.delay.millis", Integer.class)
        );
    }

    @Bean
    public PokemonService getPokemonService() {
        return new PokemonService();
    }
}
