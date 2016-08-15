package com.nerdery.norecop.workshop.pokemon.server

import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon
import com.nerdery.norecop.workshop.pokemon.server.test.RegistryHelper
import spock.lang.Shared
import spock.lang.Specification

class PokemonRegistrySpec extends Specification {
    @Shared registry = PokemonRegistry.fromResource(RegistryHelper.REGISTRY_RESOURCE)

    def "load a registry from a list of Pokemon"() {
        expect:
        registry.getLoadedPokemon() == RegistryHelper.EXPECTED_POKEMON
    }

    def "generate a Pokemon with randomized capture points"() {
        setup:
        def generated = registry.randomPokemon()
        def expected = registry.getLoadedPokemon().find({ it.getName() == generated.getName() })

        expect:
        comparePokemonAgainstSpecification(generated, expected)
    }

    def "generate a Pokemon by name"() {
        setup:
        def generated = registry.randomPokemon("Charmander")
        def expected = registry.getLoadedPokemon().find({ it.getName() == "Charmander" })

        expect:
        generated.isPresent()
        comparePokemonAgainstSpecification(generated.get(), expected)
    }

    private static def comparePokemonAgainstSpecification(Pokemon p, PokemonRegistry.PokemonSpecification s) {
        return p.getName() == s.getName() &&
                p.getCapturePoints() <= s.getMaximumCapturePoints() &&
                p.getCapturePoints() >= s.getMinimumCapturePoints()
    }
}
