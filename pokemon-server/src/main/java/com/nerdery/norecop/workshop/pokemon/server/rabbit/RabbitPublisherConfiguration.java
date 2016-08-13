package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitPublisherConfiguration {

    @Bean
    public PokemonSender pokemonSendService() {
        return new PokemonSender();
    }
}
