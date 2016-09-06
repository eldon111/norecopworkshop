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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {

    public static final String CLIENT_EXCHANGE_NAME = "client.ex";
    public static final String SERVER_EXCHANGE_NAME= "server.ex";
    public static final String POKEMON_SIGHTINGS_QUEUE_NAME = "pokemon-sightings";
    public static final String THROWN_POKEBALLS_QUEUE_NAME = "thrown-pokeballs";

    @Bean
    public ConnectionFactory connectionFactory(final RabbitConfigurationProperties rabbitConfigurationProperties) {
        return new CachingConnectionFactory(rabbitConfigurationProperties.getHost());
    }

    @Bean
    public AmqpAdmin amqpAdmin(final ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory) {
        return new RabbitTemplate(connectionFactory);
    }

    @Bean(name = "server-exchange")
    public FanoutExchange serverExchange() {
        return new FanoutExchange(SERVER_EXCHANGE_NAME);
    }

    @Bean(name = "client-exchange")
    public TopicExchange clientExchange() {
        return new TopicExchange(CLIENT_EXCHANGE_NAME);
    }

    @Bean(name = "pokemon-sightings-queue")
    public Queue pokemonSightingsQueue() {
        return new Queue(POKEMON_SIGHTINGS_QUEUE_NAME);
    }

    @Bean(name = "thrown-pokeballs-queue")
    public Queue pokeballQueue() {
        return new Queue(THROWN_POKEBALLS_QUEUE_NAME);
    }

    @Bean
    public Binding inboundPokemonSightingsBinding(@Qualifier("pokemon-sightings-queue") final Queue playerSightingQueue,
                                                  @Qualifier("server-exchange") final FanoutExchange serverExchange) {
        return BindingBuilder.bind(playerSightingQueue).to(serverExchange);
    }

    @Bean
    public Binding outboundPokeballThrowBinding(@Qualifier("thrown-pokeballs-queue") final Queue queue,
                                                @Qualifier("client-exchange") final TopicExchange exchange,
                                                final PlayerConfigurationProperties playerConfigurationProperties) {
        return BindingBuilder.bind(queue).to(exchange).with(playerConfigurationProperties.getName());
    }
}
