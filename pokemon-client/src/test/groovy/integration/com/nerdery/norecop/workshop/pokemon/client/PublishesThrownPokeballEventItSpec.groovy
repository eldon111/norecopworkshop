package integration.com.nerdery.norecop.workshop.pokemon.client

import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.client.Application
import com.nerdery.norecop.workshop.pokemon.client.config.PlayerConfigurationProperties
import com.nerdery.norecop.workshop.pokemon.client.model.Location
import com.nerdery.norecop.workshop.pokemon.client.model.ThrownPokeballEvent
import com.nerdery.norecop.workshop.pokemon.client.rabbit.ThrownPokeballEventSender
import com.nerdery.norecop.workshop.pokemon.client.config.RabbitConfiguration
import org.apache.log4j.Logger
import org.springframework.amqp.core.AmqpAdmin
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Message
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.SpringApplicationContextLoader
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import spock.lang.Specification

@ContextConfiguration(classes = [Application], loader = SpringApplicationContextLoader)
@ActiveProfiles("integration")
class PublishesThrownPokeballEventItSpec extends Specification {
    Logger LOG = Logger.getLogger(PublishesThrownPokeballEventItSpec.class);

    @Autowired
    ThrownPokeballEventSender pokemonSender

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    RabbitTemplate rabbitTemplate

    @Autowired
    AmqpAdmin admin

    @Autowired
    PlayerConfigurationProperties playerConfigurationProperties

    def "make wild pokemon available on an arbitrary queue with bindings"() {
        given:
        String queueName = "some.queue.${UUID.randomUUID()}"
        createAndBindWildPokemonClientQueue(admin, queueName)

        ThrownPokeballEvent event = new ThrownPokeballEvent(new Location(4, 5), UUID.randomUUID())
        ThrownPokeballEvent received = null

        when:
        pokemonSender.sendPokemon(event)
        received = receiveMessage(queueName)

        then:
        received == event
    }

    private void createAndBindWildPokemonClientQueue(AmqpAdmin admin, String queueName) {
        Queue clientQueue = new Queue(queueName)
        TopicExchange serverExchange = new TopicExchange(RabbitConfiguration.CLIENT_EXCHANGE_NAME)
        admin.declareQueue(clientQueue);
        admin.declareBinding(BindingBuilder.bind(clientQueue).to(serverExchange).with(playerConfigurationProperties.name))
    }

    private ThrownPokeballEvent receiveMessage(String queueName) {
        Message message = rabbitTemplate.receive(queueName)
        try {
            return objectMapper.readValue(message.getBody(), ThrownPokeballEvent.class)
        } catch (IOException e) {
            String body = new String(message.getBody());
            LOG.error("failed to parse messages: " + body, e);
        }
        null
    }
}
