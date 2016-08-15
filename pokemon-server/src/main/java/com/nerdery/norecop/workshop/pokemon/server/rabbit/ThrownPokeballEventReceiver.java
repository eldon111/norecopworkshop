package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.server.service.PokemonService;
import com.nerdery.norecop.workshop.pokemon.server.model.ThrownPokeballEvent;
import org.apache.log4j.Logger;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

public class ThrownPokeballEventReceiver {
    private static final Logger LOG = Logger.getLogger(ThrownPokeballEventReceiver.class);

    @Autowired
    private PokemonService pokemonService;

    @Autowired
    private ObjectMapper objectMapper;

    public void receiveMessage(Message message) {
        try {
            ThrownPokeballEvent thrownPokeballEvent = objectMapper.readValue(message.getBody(), ThrownPokeballEvent.class);
            pokemonService.processThrownPokeballEvent(thrownPokeballEvent);
        } catch (IOException e) {
            String body = new String(message.getBody());
            LOG.error("failed to parse messages: " + body, e);
        }

    }
}