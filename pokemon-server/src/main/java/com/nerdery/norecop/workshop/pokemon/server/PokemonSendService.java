package com.nerdery.norecop.workshop.pokemon.server;

import com.nerdery.norecop.workshop.pokemon.server.rabbit.RabbitConfiguration;
import org.apache.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public class PokemonSendService {
    private static final Logger LOG = Logger.getLogger(PokemonSendService.class);

    @Autowired
    RabbitTemplate rabbitTemplate;

    public void sendPokemon() throws Exception {
        LOG.info("Sending Magikarp...");
        rabbitTemplate.convertAndSend(RabbitConfiguration.SERVER_EXCHANGE_NAME, "", "{\"name\":\"Magikarp\"}");
    }
}
