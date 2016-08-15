package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.model.ThrownPokeballEvent;
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSender;
import org.springframework.beans.factory.annotation.Autowired;

public class PokemonService {
    @Autowired
    PokemonSender pokemonSender;

    public void processThrownPokeballEvent(ThrownPokeballEvent thrownPokeballEvent) {
        //TODO process an incoming event
    }
}
