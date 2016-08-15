package integration.com.nerdery.norecop.workshop.pokemon.server

import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.server.Application
import com.nerdery.norecop.workshop.pokemon.server.model.WildPokemonEvent
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSender
import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration
import org.apache.log4j.Logger
import org.springframework.amqp.core.AmqpAdmin
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.FanoutExchange
import org.springframework.amqp.core.Message
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import spock.lang.Specification

@ContextConfiguration(classes = [Application])
@ActiveProfiles("integration")
class PublishesWildPokemonItSpec extends Specification {
    Logger LOG = Logger.getLogger(PublishesWildPokemonItSpec.class);

    @Autowired
    PokemonSender pokemonSender

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    RabbitTemplate rabbitTemplate

    @Autowired
    AmqpAdmin admin

    def "make wild pokemon available on an arbitrary queue with bindings"() {
        given:
        String queueName = "some.queue.${UUID.randomUUID()}"
        createAndBindWildPokemonClientQueue(admin, queueName)

        WildPokemonEvent event = new WildPokemonEvent(UUID.randomUUID(), "Pikachu")
        WildPokemonEvent received = null

        when:
        pokemonSender.sendPokemon(event)
        received = receiveMessage(queueName)

        then:
        received == event
    }

    def "make wild pokemon available on many arbitrary queues with bindings"() {
        given:
        List<String> queues = [
                "some.queue.${UUID.randomUUID()}",
                "some.queue.${UUID.randomUUID()}",
                "some.queue.${UUID.randomUUID()}",
                "some.queue.${UUID.randomUUID()}",
                "some.queue.${UUID.randomUUID()}"]

        queues.each { createAndBindWildPokemonClientQueue(admin, it)}

        WildPokemonEvent event = new WildPokemonEvent(UUID.randomUUID(), "Magikarp")

        List<WildPokemonEvent> received = []

        when:
        pokemonSender.sendPokemon(event)
        queues.each{
            received += receiveMessage(it)
        }

        then:
        received.size() == queues.size()
        received.inject(true) { result, next -> result && (next == event)}
    }

    class EventContainer {
        String queueName
        WildPokemonEvent event
        WildPokemonEvent received
    }

    private void createAndBindWildPokemonClientQueue(AmqpAdmin admin, String queueName) {
        Queue clientQueue = new Queue(queueName)
        FanoutExchange serverExchange = new FanoutExchange(RabbitConfiguration.SERVER_EXCHANGE_NAME)
        admin.declareQueue(clientQueue);
        admin.declareBinding(BindingBuilder.bind(clientQueue).to(serverExchange))
    }

    private WildPokemonEvent receiveMessage(String queueName) {
        Message message = rabbitTemplate.receive(queueName)
        try {
            return objectMapper.readValue(message.getBody(), WildPokemonEvent.class)
        } catch (IOException e) {
            String body = new String(message.getBody());
            LOG.error("failed to parse messages: " + body, e);
        }
        null
    }
}
