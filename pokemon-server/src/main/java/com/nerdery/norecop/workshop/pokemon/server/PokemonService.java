package com.nerdery.norecop.workshop.pokemon.server;

import com.nerdery.norecop.workshop.pokemon.server.model.ThrownPokeballEvent;
import com.nerdery.norecop.workshop.pokemon.server.model.WildPokemonEvent;
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSender;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

public class PokemonService {
    @Autowired
    PokemonSender pokemonSender;

    public void processThrownPokeballEvent(ThrownPokeballEvent thrownPokeballEvent) {
        //TODO process an incoming event
    }

    public void runPokemonGeneration() throws InterruptedException {
        while(true) {
            //TODO make this more clever
            Thread.sleep(3000);
            sendWildPokemonEvent();
        }
    }

    public void sendWildPokemonEvent() {
        //TODO create the event more creatively
        WildPokemonEvent wildPokemonEvent = new WildPokemonEvent(UUID.randomUUID(), "Magikarp");
        pokemonSender.sendPokemon(wildPokemonEvent);
    }
}
