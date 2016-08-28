package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import org.apache.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service for sending Pokemon Sightings over RabbitMQ.
 */
@Service
public class PokemonSender {
    private static final Logger LOG = Logger.getLogger(PokemonSender.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public PokemonSender(final RabbitTemplate rabbitTemplate,
                         final ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendPokemon(final PokemonSighting sighting) {
        LOG.debug("Sending Pokemon: " + sighting);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.SERVER_EXCHANGE_NAME,
                    "",
                    objectMapper.writeValueAsString(sighting));
        } catch (final JsonProcessingException e) {
            LOG.error("Failed to convert Pokemon sighting to JSON.", e);
        }
    }
}
