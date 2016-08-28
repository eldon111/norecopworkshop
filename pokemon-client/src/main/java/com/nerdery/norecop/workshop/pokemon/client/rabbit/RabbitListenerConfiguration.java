package com.nerdery.norecop.workshop.pokemon.client.rabbit;

import com.nerdery.norecop.workshop.pokemon.client.config.PlayerConfigurationProperties;
import com.nerdery.norecop.workshop.pokemon.client.config.RabbitConfiguration;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitListenerConfiguration {

    @Autowired
    public ConnectionFactory connectionFactory;

    @Autowired
    private PlayerConfigurationProperties playerConfigurationProperties;

    @Bean
    public SimpleMessageListenerContainer container(ConnectionFactory connectionFactory, MessageListenerAdapter listenerAdapter) {
        return createSimpleMessageListenerContainer(connectionFactory, listenerAdapter, playerConfigurationProperties.playerQueueName());
    }

    @Bean
    public PokemonSightingReceiver receiver() {
        return new PokemonSightingReceiver();
    }

    @Bean
    public MessageListenerAdapter listenerAdapter(PokemonSightingReceiver receiver) {
        MessageListenerAdapter adapter =  new MessageListenerAdapter(receiver, "receiveMessage");
        adapter.setMessageConverter(null);
        return adapter;
    }

    public static SimpleMessageListenerContainer createSimpleMessageListenerContainer(ConnectionFactory connectionFactory, MessageListenerAdapter listenerAdapter, String queueName) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setQueueNames(queueName);
        container.setMessageListener(listenerAdapter);
        return container;
    }

}
