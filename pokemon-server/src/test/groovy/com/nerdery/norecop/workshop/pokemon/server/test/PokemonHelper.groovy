package com.nerdery.norecop.workshop.pokemon.server.test

import com.nerdery.norecop.workshop.pokemon.server.model.Location
import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting

public final class PokemonHelper {
    public static final def POKEMON = Pokemon.newPokemon("Charmander", "FIRE").withCapturePoints(10).build()
    public static final def LOCATION = new Location(3, 7)
    public static final def SIGHTING = PokemonSighting.newSighting()
                .withRandomId()
                .withLocation(LOCATION)
                .withPokemon(POKEMON)
                .withNow()
                .build()
}
