package com.nerdery.norecop.workshop.pokemon.client.rabbit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.client.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.client.service.PokemonTrainerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PokemonSightingReceiver {
    private static final Logger LOG = LoggerFactory.getLogger(PokemonSightingReceiver.class);

    private final PokemonTrainerService trainerService;
    private final ObjectMapper objectMapper;

    @Autowired
    public PokemonSightingReceiver(final PokemonTrainerService trainerService,
                                   final ObjectMapper objectMapper) {
        this.trainerService = trainerService;
        this.objectMapper = objectMapper;
    }

    public void receiveMessage(Message message) {
        try {
            trainerService.respondToPokemonSighting(objectMapper.readValue(message.getBody(), PokemonSighting.class));
        } catch (IOException e) {
            LOG.error("failed to parse messages: {}", new String(message.getBody()), e);
        }
    }
}