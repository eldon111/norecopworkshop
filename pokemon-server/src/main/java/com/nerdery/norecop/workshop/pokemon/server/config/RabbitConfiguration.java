package com.nerdery.norecop.workshop.pokemon.server.config;

import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfigurationProperties;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class RabbitConfiguration {
    public static final String SERVER_EXCHANGE_NAME= "pokemon.server.ex";
    public static final String CLIENT_EXCHANGE_NAME = "pokemon.client.ex";
    public static final String POKEMON_SIGHTINGS_QUEUE_NAME = "pokemon-sightings";
    public static final String THROWN_POKEBALLS_QUEUE_NAME = "thrown-pokeballs";
    public static final String SIGHTING_ROUTING_KEY = "sighting";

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

    @Bean
    public Binding inBoundPokeballBinding(@Qualifier("thrown-pokeballs-queue") final Queue queue,
                                          @Qualifier("client-exchange") final TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with("*");
    }

    @Bean
    public Binding outBoundPokemonBinding(@Qualifier("pokemon-queue") final Queue queue,
                                          @Qualifier("server-exchange") final FanoutExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange);
    }


    @Bean(name = "pokemon-queue")
    public Queue pokemonQueue() {
        return new Queue(POKEMON_SIGHTINGS_QUEUE_NAME);
    }

    @Bean(name = "thrown-pokeballs-queue")
    public Queue pokeballQueue() {
        return new Queue(THROWN_POKEBALLS_QUEUE_NAME);
    }
}
