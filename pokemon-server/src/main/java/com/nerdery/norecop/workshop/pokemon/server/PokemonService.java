package com.nerdery.norecop.workshop.pokemon.server;

import com.nerdery.norecop.workshop.pokemon.server.model.ThrownPokemonEvent;
import com.nerdery.norecop.workshop.pokemon.server.model.WildPokemonEvent;
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSender;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

public class PokemonService {
    @Autowired
    PokemonSender pokemonSender;

    public void processThrownPokeballEvent(ThrownPokemonEvent thrownPokemonEvent) {

    }

    public void sendWildPokemonEvent() {
        WildPokemonEvent wildPokemonEvent = new WildPokemonEvent();//TODO the thing
        wildPokemonEvent.setId(UUID.randomUUID());
        wildPokemonEvent.setName("Magikarp");
        pokemonSender.sendPokemon(wildPokemonEvent);
    }
}
