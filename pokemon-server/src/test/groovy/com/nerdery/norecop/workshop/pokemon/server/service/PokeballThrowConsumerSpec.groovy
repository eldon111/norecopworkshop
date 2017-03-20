package com.nerdery.norecop.workshop.pokemon.server.service

import com.nerdery.norecop.workshop.pokemon.server.model.PokeballThrow
import com.nerdery.norecop.workshop.pokemon.server.test.PokemonHelper
import spock.lang.Specification

class PokeballThrowConsumerSpec extends Specification {
    private static final String TRAINER = "TRAINER"

    def sightingService = Mock(SightingCacheService)
    def captureService = Mock(CaptureCacheService)
    def playerKeyService = Mock(PlayerKeyCacheService)
    def service = new PokeballThrowConsumer(sightingService, captureService, playerKeyService)

    def "capture a Pokemon given a valid throw"() {
        setup:
        def pokeballThrow = new PokeballThrow(PokemonHelper.LOCATION, TRAINER, 0, "foo!")
        def expectedSighting = PokemonHelper.SIGHTING

        when:
        service.handlePokeballThrow(pokeballThrow)

        then:
        1 * sightingService.checkLocation(PokemonHelper.LOCATION) >> Optional.of(expectedSighting)
        1 * playerKeyService.validate(pokeballThrow) >> true
        1 * captureService.capturePokemon(TRAINER, expectedSighting.getPokemon(), 0)
    }

    def "fail to capture a Pokemon at an empty location"() {
        setup:
        def pokeballThrow = new PokeballThrow(PokemonHelper.LOCATION, TRAINER, 0, "foo!")

        when:
        service.handlePokeballThrow(pokeballThrow)

        then:
        1 * sightingService.checkLocation(PokemonHelper.LOCATION) >> Optional.empty()
        0 * playerKeyService.validate(_)
        0 * sightingService.checkLocation(_)
    }

    def "fail to capture a Pokemon for an invalid key"() {
        setup:
        def pokeballThrow = new PokeballThrow(PokemonHelper.LOCATION, TRAINER, 0, "foo!")
        def expectedSighting = PokemonHelper.SIGHTING

        when:
        service.handlePokeballThrow(pokeballThrow)

        then:
        1 * sightingService.checkLocation(PokemonHelper.LOCATION) >> Optional.of(expectedSighting)
        1 * playerKeyService.validate(pokeballThrow) >> false
        0 * sightingService.checkLocation(_)
    }
}