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
        WildPokemonEvent wildPokemonEvent = new WildPokemonEvent();
        wildPokemonEvent.setId(UUID.randomUUID());
        wildPokemonEvent.setName("Magikarp");
        pokemonSender.sendPokemon(wildPokemonEvent);
    }
}
