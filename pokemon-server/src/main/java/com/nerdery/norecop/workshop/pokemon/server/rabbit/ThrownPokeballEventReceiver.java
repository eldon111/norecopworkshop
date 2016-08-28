package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.server.model.PokeballThrow;
import com.nerdery.norecop.workshop.pokemon.server.service.PokeballThrowConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ThrownPokeballEventReceiver {
    private static final Logger LOG = LoggerFactory.getLogger(ThrownPokeballEventReceiver.class);

    private final PokeballThrowConsumer consumer;
    private final ObjectMapper objectMapper;

    @Autowired
    public ThrownPokeballEventReceiver(final PokeballThrowConsumer consumer,
                                       final ObjectMapper objectMapper) {
        this.consumer = consumer;
        this.objectMapper = objectMapper;
    }

    public void receiveMessage(final Message message) {
        try {
            consumer.handlePokeballThrow(objectMapper.readValue(message.getBody(), PokeballThrow.class));
        } catch (IOException e) {
            LOG.error("Failed to parse incoming message as a Pokeball Throw: {}", new String(message.getBody()), e);
        }

    }
}
