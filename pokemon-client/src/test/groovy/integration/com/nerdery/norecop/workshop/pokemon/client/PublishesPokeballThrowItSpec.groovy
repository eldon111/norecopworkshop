package integration.com.nerdery.norecop.workshop.pokemon.client

import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.client.Application
import com.nerdery.norecop.workshop.pokemon.client.config.PlayerConfigurationProperties
import com.nerdery.norecop.workshop.pokemon.client.config.RabbitConfiguration
import com.nerdery.norecop.workshop.pokemon.client.model.Location
import com.nerdery.norecop.workshop.pokemon.client.model.PokeballThrow
import com.nerdery.norecop.workshop.pokemon.client.rabbit.PokeballThrowSender
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.*
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.SpringApplicationContextLoader
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource
import spock.lang.Specification

@ContextConfiguration(classes = [Application], loader = SpringApplicationContextLoader)
@ActiveProfiles("integration")
@TestPropertySource(locations = "classpath:application-integration.properties")
class PublishesPokeballThrowItSpec extends Specification {
    private static final Logger LOG = LoggerFactory.getLogger(PublishesPokeballThrowItSpec.class)

    @Autowired
    PokeballThrowSender pokemonSender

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
        final PokeballThrow pokeballThrow = new PokeballThrow(new Location(1, 2), playerConfigurationProperties.getName(), 0, null)
        final String queueName = "it.test.queue.${UUID.randomUUID()}"
        createAndBindClientQueue(admin, queueName)

        when:
        pokemonSender.sendPokeballThrowEvent(pokeballThrow)

        then:
        receiveMessage(queueName) == pokeballThrow
        receiveMessage(RabbitConfiguration.THROWN_POKEBALLS_QUEUE_NAME) == pokeballThrow

        cleanup:
        destroyQueues(admin, [queueName])
    }

    private void createAndBindClientQueue(AmqpAdmin admin, String queueName) {
        final Queue clientQueue = new Queue(queueName)
        final TopicExchange clientExchange = new TopicExchange(RabbitConfiguration.CLIENT_EXCHANGE_NAME)
        admin.declareQueue(clientQueue)
        admin.declareBinding(BindingBuilder.bind(clientQueue).to(clientExchange).with(playerConfigurationProperties.name))
    }

    private static boolean destroyQueues(final AmqpAdmin admin, final List<String> queueNames) {
        queueNames.each { admin.deleteQueue(it) }
        return true
    }

    private PokeballThrow receiveMessage(String queueName) {
        final Message message = rabbitTemplate.receive(queueName)
        try {
            return objectMapper.readValue(message.getBody(), PokeballThrow.class)
        } catch (IOException e) {
            LOG.error("Failed to parse message for integration test: {}", new String(message.getBody()), e)
            return null
        }
    }
}
