package integration.com.nerdery.norecop.workshop.pokemon.client

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.client.Application
import com.nerdery.norecop.workshop.pokemon.client.config.RabbitConfiguration
import com.nerdery.norecop.workshop.pokemon.client.model.Location
import com.nerdery.norecop.workshop.pokemon.client.model.Pokemon
import com.nerdery.norecop.workshop.pokemon.client.model.PokemonSighting
import com.nerdery.norecop.workshop.pokemon.client.rabbit.PokemonSightingReceiver
import com.nerdery.norecop.workshop.pokemon.client.service.PokemonService
import org.apache.log4j.Logger
import org.springframework.amqp.core.AmqpAdmin
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.SpringApplicationContextLoader
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import spock.lang.Specification
import spock.lang.Stepwise

import java.util.concurrent.CountDownLatch

@ContextConfiguration(classes = [Application], loader = SpringApplicationContextLoader)
@ActiveProfiles("integration")
class ReceiveWildPokemonItSpec extends Specification {
    Logger LOG = Logger.getLogger(ReceiveWildPokemonItSpec.class);

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    RabbitTemplate rabbitTemplate

    @Autowired
    AmqpAdmin admin

    @Autowired
    PokemonSightingReceiver pokemonSightingReceiver

    ITPokemonService itPokemonService = new ITPokemonService()

    def "make wild pokemon available on an arbitrary queue with bindings"() {
        given:
        pokemonSightingReceiver.pokemonService = itPokemonService
        itPokemonService.latch = new CountDownLatch(1)
        itPokemonService.events = []

        PokemonSighting event = new PokemonSighting(new Location(10, 12), new Pokemon("Mimmikyu", 12))

        when:
        sendPokeball(event)

        then:
        itPokemonService.latch.await()
        itPokemonService.events.contains(event)
        itPokemonService.events.size() == 1
    }

    void sendPokeball(PokemonSighting pokemonSighting) {
        LOG.info("Sending Pokemon: " + pokemonSighting);
        try {
            rabbitTemplate.convertAndSend(
                    "server.ex",
                    "couldbeanything",
                    objectMapper.writeValueAsString(pokemonSighting));
        } catch (JsonProcessingException e) {
            LOG.error("Could not write to json: " + pokemonSighting, e);
        }
    }
}

class ITPokemonService extends PokemonService {
    CountDownLatch latch

    List<PokemonSighting> events = []

    public void processPokemonSighting(PokemonSighting pokemonSighting) {
        events += pokemonSighting
        latch.countDown()
    }

}
