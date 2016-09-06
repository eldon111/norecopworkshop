package com.nerdery.norecop.workshop.pokemon.client.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nerdery.norecop.workshop.pokemon.client.config.PlayerConfigurationProperties;
import com.nerdery.norecop.workshop.pokemon.client.config.RabbitConfiguration;
import com.nerdery.norecop.workshop.pokemon.client.model.PokeballThrow;
import org.apache.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PokeballThrowSender {
    private static final Logger LOG = Logger.getLogger(PokeballThrowSender.class);

    private RabbitTemplate rabbitTemplate;
    private ObjectMapper objectMapper;
    private PlayerConfigurationProperties playerConfiguration;

    @Autowired
    public PokeballThrowSender(final RabbitTemplate rabbitTemplate,
                               final ObjectMapper objectMapper,
                               final PlayerConfigurationProperties playerConfiguration) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.playerConfiguration = playerConfiguration;
    }

    public void sendPokeballThrowEvent(final PokeballThrow pokeballThrow) {
        LOG.info("Sending Pokemon: " + pokeballThrow);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.CLIENT_EXCHANGE_NAME,
                    playerConfiguration.getName(),
                    objectMapper.writeValueAsString(pokeballThrow));
        } catch (JsonProcessingException e) {
            LOG.error("Could not write to json: " + pokeballThrow, e);
        }
    }
}
