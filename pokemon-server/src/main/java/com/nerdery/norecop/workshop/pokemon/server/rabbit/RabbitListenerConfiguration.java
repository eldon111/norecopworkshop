package com.nerdery.norecop.workshop.pokemon.server.rabbit;

import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration;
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

    @Bean
    public SimpleMessageListenerContainer container(ConnectionFactory connectionFactory, MessageListenerAdapter listenerAdapter) {
        return createSimpleMessageListenerContainer(connectionFactory, listenerAdapter, RabbitConfiguration.THROWN_POKEBALLS_QUEUE_NAME);
    }

    @Bean
    public ThrownPokeballEventReceiver receiver() {
        return new ThrownPokeballEventReceiver();
    }

    @Bean
    public MessageListenerAdapter listenerAdapter(ThrownPokeballEventReceiver receiver) {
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
