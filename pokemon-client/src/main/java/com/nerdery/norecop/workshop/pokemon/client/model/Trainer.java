package com.nerdery.norecop.workshop.pokemon.client.model;

import java.util.List;
import java.util.stream.IntStream;

public class Trainer {

    private static final Pokemon crappy = new Pokemon("crappy", -1, "unknown");
    
    public final String name;
    public final List<Pokemon> pokemon;
    
    private final Pokemon bestPokemon;
    private final Pokemon crappiestPokemon;
    
    private final int bestIndex;
    private final int crappiestIndex;

    public Trainer(String name, List<Pokemon> pokemon) {
        this.name = name;
        this.pokemon = pokemon;
        IntStream.range(this.pokemon.size(), 6)
            .forEach(i -> pokemon.add(crappy));
        
        this.bestPokemon = findBestPokemon();
        this.crappiestPokemon = findCrappiestPokemon();

        this.crappiestIndex = pokemon.indexOf(this.crappiestPokemon);
        this.bestIndex = pokemon.indexOf(this.bestPokemon);
    }

    public Pokemon getCrappiestPokemon() {
        return crappiestPokemon;
    }

    public Pokemon getBestPokemon() {
        return bestPokemon;
    }

    private Pokemon findCrappiestPokemon() {
        return pokemon.stream()
            .reduce((pokemon, min) -> (pokemon.getCapturePoints() < min.getCapturePoints()) ? pokemon : min)
            .orElse(crappy);
    }
    
    private Pokemon findBestPokemon() {
        return pokemon.stream()
            .reduce((pokemon, max) -> (pokemon.getCapturePoints() > max.getCapturePoints()) ? pokemon : max)
            .orElse(crappy);
    }

    public int getCrappiestIndex() {
        return crappiestIndex;
    }

    public int getBestIndex() {
        return bestIndex;
    }
}
