package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.server.model.WildPokemonEvent;
import org.apache.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

public class PokemonSender {
    private static final Logger LOG = Logger.getLogger(PokemonSender.class);

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    ObjectMapper objectMapper;

    public void sendPokemon(WildPokemonEvent wildPokemonEvent) {
        LOG.info("Sending Pokemon: " + wildPokemonEvent);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.SERVER_EXCHANGE_NAME,
                    "",
                    objectMapper.writeValueAsString(wildPokemonEvent));
        } catch (JsonProcessingException e) {
            LOG.error("Could not write to json: " + wildPokemonEvent, e);
        }
    }
}
