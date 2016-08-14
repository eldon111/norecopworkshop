package com.nerdery.norecop.workshop.pokemon.server.rabbit;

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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class RabbitConfiguration {

    public static final String SERVER_EXCHANGE_NAME= "server.ex";
    public static final String CLIENT_EXCHANGE_NAME = "client.ex";
    public static final String WILD_POKEMON_QUEUE_NAME = "wild-pokemon";
    public static final String THROWN_POKEBALLS_QUEUE_NAME = "thrown-pokeballs";

    @Autowired
    RabbitConfigurationProperties rabbitConfigurationProperties;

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

    /**
     *
     * @return
     */
    @Bean
    public Binding inBoundPokeballBinding() {
        return BindingBuilder.bind(pokeballQueue()).to(clientExchange()).with("*");
    }

    /**
     * TODO. clients will have to set up their own queues and bindings
     *
     * A fanout exchange doens't use a topc, so all users on a queue bound to this queue will get all messages.
     * Could switch to direct exchange
     * @return
     */
    @Bean
    public Binding outBoundPokemonBinding() {
        return BindingBuilder.bind(pokemonQueue()).to(serverExchange());
    }


    @Bean(name = "pokemon-queue")
    public Queue pokemonQueue() {
        return new Queue(WILD_POKEMON_QUEUE_NAME);
    }

    @Bean(name = "thrown-pokeballs-queue")
    public Queue pokeballQueue() {
        return new Queue(THROWN_POKEBALLS_QUEUE_NAME);
    }
}
