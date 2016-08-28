package com.nerdery.norecop.workshop.pokemon.client.config;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {

    public static final String CLIENT_EXCHANGE_NAME = "client.ex";
    public static final String SERVER_EXCHANGE_NAME= "server.ex";

    @Autowired
    private PlayerConfigurationProperties playerConfigurationProperties;

    @Autowired
    private RabbitConfigurationProperties rabbitConfigurationProperties;

    @Bean
    public ConnectionFactory connectionFactory() {
        return new CachingConnectionFactory(rabbitConfigurationProperties.getHost());
    }

    @Bean
    public AmqpAdmin amqpAdmin() {
        return new RabbitAdmin(connectionFactory());
    }

    @Bean
    public RabbitTemplate rabbitTemplate() {
        return new RabbitTemplate(connectionFactory());
    }

    @Bean(name = "server-exchange")
    public FanoutExchange serverExchange() {
        return new FanoutExchange(SERVER_EXCHANGE_NAME);
    }

    @Bean(name = "client-exchange")
    public TopicExchange clientExchange() {
        return new TopicExchange(CLIENT_EXCHANGE_NAME);
    }

    @Bean(name = "pokemon-queue")
    public Queue playerSighitngQueue() {
        return new Queue(playerConfigurationProperties.playerQueueName());
    }

    @Bean
    public Binding inboundPokemonSightingsQueue() {
        return BindingBuilder.bind(playerSighitngQueue()).to(serverExchange());
    }

}
