package com.nerdery.norecop.workshop.pokemon.server.test

import com.nerdery.norecop.workshop.pokemon.server.PokemonRegistry

public class RegistryHelper {
    public static String REGISTRY_RESOURCE = "test-registry"
    public static Set<PokemonRegistry.PokemonSpecification> EXPECTED_POKEMON = loadExpectedPokemon()

    private static Set<PokemonRegistry.PokemonSpecification> loadExpectedPokemon() {
        final Set<PokemonRegistry.PokemonSpecification> specifications = new HashSet<>()
        specifications.add(new PokemonRegistry.PokemonSpecification("Squirtle", 1, 100))
        specifications.add(new PokemonRegistry.PokemonSpecification("Charmander", 2, 100))
        specifications.add(new PokemonRegistry.PokemonSpecification("Bulbasaur", 3, 100))
        return specifications
    }
}