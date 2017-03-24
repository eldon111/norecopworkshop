package com.nerdery.norecop.workshop.pokemon.client.config;

import com.nerdery.norecop.workshop.pokemon.client.rabbit.PokemonSightingReceiver;
import com.nerdery.norecop.workshop.pokemon.client.rabbit.PokeballThrowSender;
import com.nerdery.norecop.workshop.pokemon.client.service.PokemonTrainerService;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.inject.Inject;

@Configuration
public class RabbitListenerConfiguration {
    @Inject
    private Environment env;

    @Bean
    public SimpleMessageListenerContainer container(final ConnectionFactory connectionFactory,
                                                    final MessageListenerAdapter listenerAdapter,
                                                    final PlayerConfigurationProperties playerConfigurationProperties) {
        return createSimpleMessageListenerContainer(
                connectionFactory,
                listenerAdapter,
                RabbitConfiguration.POKEMON_SIGHTINGS_QUEUE_NAME
        );
    }

    @Bean
    public PokemonTrainerService getPokemonTrainerService(final PokeballThrowSender sender) {
        return new PokemonTrainerService(
            env.getRequiredProperty("player.name"),
            env.getRequiredProperty("player.targetName"),
            env.getRequiredProperty("player.key"),
            sender);
    }

    @Bean
    public MessageListenerAdapter listenerAdapter(final PokemonSightingReceiver receiver) {
        MessageListenerAdapter adapter =  new MessageListenerAdapter(receiver, "receiveMessage");
        adapter.setMessageConverter(null);
        return adapter;
    }

    public static SimpleMessageListenerContainer createSimpleMessageListenerContainer(final ConnectionFactory connectionFactory,
                                                                                      final MessageListenerAdapter listenerAdapter,
                                                                                      final String queueName) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setQueueNames(queueName);
        container.setMessageListener(listenerAdapter);
        return container;
    }

}
