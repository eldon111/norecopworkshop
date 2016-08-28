package com.nerdery.norecop.workshop.pokemon.client.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.client.config.PlayerConfigurationProperties;
import com.nerdery.norecop.workshop.pokemon.client.config.RabbitConfiguration;
import com.nerdery.norecop.workshop.pokemon.client.model.ThrownPokeballEvent;
import org.apache.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

public class ThrownPokeballEventSender {
    private static final Logger LOG = Logger.getLogger(ThrownPokeballEventSender.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlayerConfigurationProperties playerConfiguration;

    public void sendPokemon(final ThrownPokeballEvent thrownPokeballEvent) {
        LOG.info("Sending Pokemon: " + thrownPokeballEvent);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.CLIENT_EXCHANGE_NAME,
                    playerConfiguration.getName(),
                    objectMapper.writeValueAsString(thrownPokeballEvent));
        } catch (JsonProcessingException e) {
            LOG.error("Could not write to json: " + thrownPokeballEvent, e);
        }
    }
}
