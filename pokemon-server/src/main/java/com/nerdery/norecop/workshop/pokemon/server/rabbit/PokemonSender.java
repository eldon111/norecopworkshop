package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import org.apache.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

public class PokemonSender {
    private static final Logger LOG = Logger.getLogger(PokemonSender.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendPokemon(final PokemonSighting sighting) {
        LOG.info("Sending Pokemon: " + sighting);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.SERVER_EXCHANGE_NAME,
                    "",
                    objectMapper.writeValueAsString(sighting));
        } catch (JsonProcessingException e) {
            LOG.error("Could not write to json: " + sighting, e);
        }
    }
}
