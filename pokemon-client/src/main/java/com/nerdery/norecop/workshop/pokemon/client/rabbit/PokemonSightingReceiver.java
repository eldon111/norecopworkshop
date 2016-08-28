package com.nerdery.norecop.workshop.pokemon.client.rabbit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.client.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.client.service.PokemonService;
import org.apache.log4j.Logger;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

public class PokemonSightingReceiver {
    private static final Logger LOG = Logger.getLogger(PokemonSightingReceiver.class);

    @Autowired
    private PokemonService pokemonService;

    @Autowired
    private ObjectMapper objectMapper;

    public void receiveMessage(Message message) {
        try {
            PokemonSighting pokemonSighting = objectMapper.readValue(message.getBody(), PokemonSighting.class);
            pokemonService.processPokemonSighting(pokemonSighting);
        } catch (IOException e) {
            String body = new String(message.getBody());
            LOG.error("failed to parse messages: " + body, e);
        }

    }
}