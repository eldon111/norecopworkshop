package com.nerdery.norecop.workshop.pokemon.client.rabbit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitPublisherConfiguration {

    @Bean
    public ThrownPokeballEventSender pokemonSendService() {
        return new ThrownPokeballEventSender();
    }
}
