package com.nerdery.norecop.workshop.pokemon.server.test

import com.nerdery.norecop.workshop.pokemon.server.PokemonRegistry

public final class RegistryHelper {
    public static final String REGISTRY_RESOURCE = "test-registry"
    public static final Set<PokemonRegistry.PokemonSpecification> EXPECTED_POKEMON = loadExpectedPokemon()

    private static Set<PokemonRegistry.PokemonSpecification> loadExpectedPokemon() {
        final Set<PokemonRegistry.PokemonSpecification> specifications = new HashSet<>()
        specifications.add(new PokemonRegistry.PokemonSpecification(1, "Squirtle", 1, 100, 10, "WATER"))
        specifications.add(new PokemonRegistry.PokemonSpecification(2, "Charmander", 2, 100, 10, "FIRE"))
        specifications.add(new PokemonRegistry.PokemonSpecification(3, "Bulbasaur", 3, 100, 10, "GRASS-POISON"))
        return specifications
    }

    public static final PokemonRegistry REGISTRY = PokemonRegistry.fromSpecifications(EXPECTED_POKEMON);
}