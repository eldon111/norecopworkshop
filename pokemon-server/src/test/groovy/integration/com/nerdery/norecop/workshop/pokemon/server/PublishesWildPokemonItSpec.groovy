package integration.com.nerdery.norecop.workshop.pokemon.server

import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.server.Application
import com.nerdery.norecop.workshop.pokemon.server.model.Location
import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSightingSender
import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.AmqpAdmin
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.FanoutExchange
import org.springframework.amqp.core.Message
import org.springframework.amqp.core.Queue;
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
class PublishesWildPokemonItSpec extends Specification {
    private static final Logger LOG = LoggerFactory.getLogger(PublishesWildPokemonItSpec.class);

    @Autowired
    PokemonSightingSender pokemonSender

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    RabbitTemplate rabbitTemplate

    @Autowired
    AmqpAdmin admin

    private final Location location = new Location(1, 1)
    private final Pokemon pokemon = Pokemon.newPokemon("Charmander").withCapturePoints(99).build()
    private final PokemonSighting sighting = PokemonSighting.newSighting()
            .withRandomId()
            .withLocation(location)
            .withPokemon(pokemon)
            .withNow()
            .build()

    def "make wild pokemon available on an arbitrary queue with bindings"() {
        given:
        final String queueName = "it.test.queue.${UUID.randomUUID()}"
        createAndBindClientQueue(admin, queueName)

        when:
        pokemonSender.sendPokemon(sighting)

        then:
        receiveMessage(queueName) == sighting
        receiveMessage(RabbitConfiguration.POKEMON_SIGHTINGS_QUEUE_NAME) == sighting

        cleanup:
        destroyQueues(admin, [queueName])
    }

    def "make wild pokemon available on many arbitrary queues with bindings"() {
        given:
        final List<String> queues = [
                "it.test.queue.${UUID.randomUUID()}",
                "it.test.queue.${UUID.randomUUID()}",
                "it.test.queue.${UUID.randomUUID()}",
                "it.test.queue.${UUID.randomUUID()}",
                "it.test.queue.${UUID.randomUUID()}"
        ]

        queues.each { createAndBindClientQueue(admin, it) }

        final List<PokemonSighting> received = []

        when:
        pokemonSender.sendPokemon(sighting)
        queues.each { received += receiveMessage(it) }

        then:
        received.size() == queues.size()
        received.inject(true) { result, next -> result && (next == sighting) }
        receiveMessage(RabbitConfiguration.POKEMON_SIGHTINGS_QUEUE_NAME) == sighting
        destroyQueues(admin, queues)
    }

    private static void createAndBindClientQueue(final AmqpAdmin admin, final String queueName) {
        final Queue clientQueue = new Queue(queueName)
        final FanoutExchange serverExchange = new FanoutExchange(RabbitConfiguration.SERVER_EXCHANGE_NAME)
        admin.declareQueue(clientQueue);
        admin.declareBinding(BindingBuilder.bind(clientQueue).to(serverExchange))
    }

    private static boolean destroyQueues(final AmqpAdmin admin, final List<String> queueNames) {
        queueNames.each { admin.deleteQueue(it) }
        return true
    }

    private PokemonSighting receiveMessage(final String queue) {
        final Message message = rabbitTemplate.receive(queue)
        try {
            return objectMapper.readValue(message.getBody(), PokemonSighting.class)
        } catch (final IOException e) {
            LOG.error("Failed to parse message as a Pokemon Sighting.", e)
            return null
        }
    }
}
