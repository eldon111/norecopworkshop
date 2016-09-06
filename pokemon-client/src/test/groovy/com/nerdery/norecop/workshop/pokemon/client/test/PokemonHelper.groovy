package com.nerdery.norecop.workshop.pokemon.client.test

import com.nerdery.norecop.workshop.pokemon.client.model.Location
import com.nerdery.norecop.workshop.pokemon.client.model.Pokemon
import com.nerdery.norecop.workshop.pokemon.client.model.PokemonSighting

class PokemonHelper {
    public static final def POKEMON = Pokemon.newPokemon("Charmander").withCapturePoints(10).build()
    public static final def LOCATION = new Location(3, 7)
    public static final def SIGHTING = PokemonSighting.newSighting()
            .withLocation(LOCATION)
            .withPokemon(POKEMON)
            .build()
}
