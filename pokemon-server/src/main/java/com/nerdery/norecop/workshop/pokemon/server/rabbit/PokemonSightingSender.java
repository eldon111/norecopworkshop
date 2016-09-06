package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration;
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service for sending Pokemon Sightings over RabbitMQ.
 */
@Service
public class PokemonSightingSender {
    private static final Logger LOG = LoggerFactory.getLogger(PokemonSightingSender.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public PokemonSightingSender(final RabbitTemplate rabbitTemplate,
                                 final ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendPokemon(final PokemonSighting sighting) {
        try {
            final String json = objectMapper.writeValueAsString(sighting);
            LOG.debug("Sending new Pokemon Sighting: {}", json);
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.SERVER_EXCHANGE_NAME,
                    "",
                    json);
        } catch (final JsonProcessingException e) {
            LOG.error("Failed to convert Pokemon sighting to JSON.", e);
        }
    }
}
