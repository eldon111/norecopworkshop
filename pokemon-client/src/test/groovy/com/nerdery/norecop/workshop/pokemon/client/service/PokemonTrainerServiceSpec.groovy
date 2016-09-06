package com.nerdery.norecop.workshop.pokemon.client.service

import com.nerdery.norecop.workshop.pokemon.client.model.PokeballThrow
import com.nerdery.norecop.workshop.pokemon.client.rabbit.PokeballThrowSender
import com.nerdery.norecop.workshop.pokemon.client.test.PokemonHelper
import spock.lang.Specification

class PokemonTrainerServiceSpec extends Specification {
    private static final NAME = "Ash Ketchum"

    def sender = Mock(PokeballThrowSender)

    def "throw a Pokeball at any Pokemon the trainer sees"() {
        setup:
        def sighting = PokemonHelper.SIGHTING
        def trainer = new PokemonTrainerService(NAME, sender)

        when:
        trainer.respondToPokemonSighting(sighting)

        then:
        1 * sender.sendPokeballThrowEvent(new PokeballThrow(sighting.getLocation(), NAME))
    }
}