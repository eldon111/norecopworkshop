package com.nerdery.norecop.workshop.pokemon.server.config;

import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokeballThrowReceiver;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitListenerConfiguration {
    @Bean
    public SimpleMessageListenerContainer container(final ConnectionFactory connectionFactory,
                                                    final MessageListenerAdapter listenerAdapter) {
        return createSimpleMessageListenerContainer(
                connectionFactory,
                listenerAdapter,
                RabbitConfiguration.THROWN_POKEBALLS_QUEUE_NAME
        );
    }

    @Bean
    public MessageListenerAdapter listenerAdapter(final PokeballThrowReceiver receiver) {
        final MessageListenerAdapter adapter = new MessageListenerAdapter(receiver, "receiveMessage");
        adapter.setMessageConverter(null);
        return adapter;
    }

    private static SimpleMessageListenerContainer createSimpleMessageListenerContainer(
            final ConnectionFactory connectionFactory,
            final MessageListenerAdapter listenerAdapter,
            final String queueName) {
        final SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setQueueNames(queueName);
        container.setMessageListener(listenerAdapter);
        return container;
    }
}
