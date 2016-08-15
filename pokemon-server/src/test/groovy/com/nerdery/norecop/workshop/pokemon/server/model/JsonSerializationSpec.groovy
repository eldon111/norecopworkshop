package com.nerdery.norecop.workshop.pokemon.server.model

import com.fasterxml.jackson.databind.ObjectMapper
import com.nerdery.norecop.workshop.pokemon.server.test.JsonHelper
import spock.lang.Specification

class JsonSerializationSpec extends Specification {
    private static final ObjectMapper OBJECT_MAPPER = JsonHelper.OBJECT_MAPPER;

    private final def pokemon = Pokemon.newPokemon("Charmander").withCapturePoints(10).build()
    private final def location = new Location(3, 7)

    def "serialize a Pokemon to bytes, and parse those bytes"() {
        setup:
        def bytes = OBJECT_MAPPER.writeValueAsBytes(pokemon)
        def parsed = OBJECT_MAPPER.readValue(bytes, Pokemon.class)

        expect:
        parsed == pokemon
    }

    def "serialize a Location to bytes, and parse those bytes"() {
        setup:
        def bytes = OBJECT_MAPPER.writeValueAsBytes(location)
        def parsed = OBJECT_MAPPER.readValue(bytes, Location.class)

        expect:
        parsed == location
    }

    def "serialize a PokemonSighting to bytes, and parse those bytes"() {
        setup:
        def sighting = PokemonSighting.newSighting()
                .withRandomId()
                .withLocation(location)
                .withPokemon(pokemon)
                .withNow()
                .build()
        def bytes = OBJECT_MAPPER.writeValueAsBytes(sighting)
        def parsed = OBJECT_MAPPER.readValue(bytes, PokemonSighting.class)

        expect:
        parsed == sighting
    }
}