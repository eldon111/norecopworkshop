package integration.com.nerdery.norecop.workshop.pokemon.server

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.server.Application
import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration
import com.nerdery.norecop.workshop.pokemon.server.model.Location
import com.nerdery.norecop.workshop.pokemon.server.model.PokeballThrow
import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting
import com.nerdery.norecop.workshop.pokemon.server.rabbit.ThrownPokeballEventReceiver
import com.nerdery.norecop.workshop.pokemon.server.service.CaptureCacheService
import com.nerdery.norecop.workshop.pokemon.server.service.PokeballThrowConsumer
import com.nerdery.norecop.workshop.pokemon.server.service.SightingCacheService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.AmqpAdmin
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.SpringApplicationContextLoader
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource
import spock.lang.Specification
import spock.lang.Stepwise

@ContextConfiguration(classes = [Application])
@ActiveProfiles("integration")
@TestPropertySource(locations = "classpath:application-integration.properties")
class ReceiveThrownPokeballsItSpec extends Specification {
    private static final Logger LOG = LoggerFactory.getLogger(ReceiveThrownPokeballsItSpec.class);

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    RabbitTemplate rabbitTemplate

    @Autowired
    SightingCacheService sightingCacheService

    @Autowired
    CaptureCacheService captureCacheService

    def "make wild pokemon available on an arbitrary queue with bindings"() {
        given:
        final Location location = new Location(1, 1)
        final Pokemon pokemon = Pokemon.newPokemon("Charmander").withCapturePoints(99).build()
        final String trainer = "trainer"
        final PokeballThrow pokeballThrow = new PokeballThrow(location, trainer)
        final PokemonSighting sighting = PokemonSighting.newSighting()
                .withRandomId()
                .withLocation(location)
                .withPokemon(pokemon)
                .withNow()
                .build()

        sightingCacheService.registerSighting(sighting)

        when:
        throwPokeball(pokeballThrow)

        then:
        trainerCapturedPokemon(trainer, pokemon, 5000L, 50L)
    }

    private void throwPokeball(final PokeballThrow pokeballThrow) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.CLIENT_EXCHANGE_NAME,
                    RabbitConfiguration.SIGHTING_ROUTING_KEY,
                    objectMapper.writeValueAsString(pokeballThrow)
            );
            Thread.sleep(100L);
        } catch (final IOException e) {
            throw new RuntimeException(e)
        }
    }

    private boolean trainerCapturedPokemon(final String trainer,
                                           final Pokemon pokemon,
                                           final long timeout,
                                           final long increment) {
        boolean isCaptured = false;
        long elapsedSleep = 0L;

        while (!isCaptured && elapsedSleep < timeout) {
            isCaptured = captureCacheService.getPokemonForTrainer(trainer).contains(pokemon)
            if (!isCaptured) {
                Thread.sleep(increment)
                elapsedSleep += increment
            }
        }

        return isCaptured;
    }
}
