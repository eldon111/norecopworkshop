package integration.com.nerdery.norecop.workshop.pokemon.server

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.server.Application
import com.nerdery.norecop.workshop.pokemon.server.service.PokemonService
import com.nerdery.norecop.workshop.pokemon.server.model.ThrownPokeballEvent
import com.nerdery.norecop.workshop.pokemon.server.config.RabbitConfiguration
import com.nerdery.norecop.workshop.pokemon.server.rabbit.ThrownPokeballEventReceiver
import org.apache.log4j.Logger
import org.springframework.amqp.core.AmqpAdmin
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import spock.lang.Specification

import java.util.concurrent.CountDownLatch

@ContextConfiguration(classes = [Application])
@ActiveProfiles("integration")
class ReceiveThrownPokeballsItSpec extends Specification {
    Logger LOG = Logger.getLogger(ReceiveThrownPokeballsItSpec.class);

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    RabbitTemplate rabbitTemplate

    @Autowired
    AmqpAdmin admin

    @Autowired
    ThrownPokeballEventReceiver thrownPokeballEventReceiver

    ITPokemonService itPokemonService = new ITPokemonService()

    def "make wild pokemon available on an arbitrary queue with bindings"() {
        given:
        thrownPokeballEventReceiver.pokemonService = itPokemonService
        itPokemonService.latch = new CountDownLatch(1)
        itPokemonService.events = []

        ThrownPokeballEvent event = new ThrownPokeballEvent(UUID.randomUUID(), "Pikachu")

        when:
        sendPokeball(event)

        then:
        itPokemonService.latch.await()
        itPokemonService.events.contains(event)
        itPokemonService.events.size() == 1
    }

    void sendPokeball(ThrownPokeballEvent thrownPokemonEvent) {
        LOG.info("Sending Pokemon: " + thrownPokemonEvent);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfiguration.CLIENT_EXCHANGE_NAME,
                    "couldbeanything",
                    objectMapper.writeValueAsString(thrownPokemonEvent));
        } catch (JsonProcessingException e) {
            LOG.error("Could not write to json: " + thrownPokemonEvent, e);
        }
    }
}

class ITPokemonService extends PokemonService {
    CountDownLatch latch

    List<ThrownPokeballEvent> events = []

    @Override
    void processThrownPokeballEvent(ThrownPokeballEvent thrownPokemonEvent) {
        events += thrownPokemonEvent
        latch.countDown()
    }
}