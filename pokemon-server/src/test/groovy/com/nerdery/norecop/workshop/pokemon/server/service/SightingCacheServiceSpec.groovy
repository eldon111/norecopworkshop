package com.nerdery.norecop.workshop.pokemon.server.service

import com.google.common.cache.CacheBuilder
import com.nerdery.norecop.workshop.pokemon.server.model.Location
import com.nerdery.norecop.workshop.pokemon.server.test.PokemonHelper
import spock.lang.Specification

class SightingCacheServiceSpec extends Specification {
    private final def sighting = PokemonHelper.SIGHTING

    def "register a sighting and verify it exists"() {
        setup:
        def service = new SightingCacheService(CacheBuilder.newBuilder().build())

        when:
        service.registerSighting(sighting)

        then:
        service.checkLocation(sighting.location).isPresent()
        service.checkLocation(sighting.location).get() == sighting
    }

    def "not find a sighting that does not exist"() {
        setup:
        def service = new SightingCacheService(CacheBuilder.newBuilder().build())

        expect:
        !service.checkLocation(new Location(0, 0)).isPresent()
    }
}