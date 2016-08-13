package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.server.PokemonService;
import com.nerdery.norecop.workshop.pokemon.server.model.ThrownPokemonEvent;
import org.apache.log4j.Logger;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;

public class ThrownPokeballEventReceiver {
    private static final Logger LOG = Logger.getLogger(ThrownPokeballEventReceiver.class);

    @Autowired
    private PokemonService pokemonService;

    @Autowired
    private ObjectMapper objectMapper;

    public void receiveMessage(Message message) {
        try {
            ThrownPokemonEvent thrownPokemonEvent = objectMapper.readValue(message.getBody(), ThrownPokemonEvent.class);
            pokemonService.processThrownPokeballEvent(thrownPokemonEvent);
        } catch (IOException e) {
            String body = new String(message.getBody());
            LOG.error("failed to parse messages: " + body, e);
        }

    }
}