package com.nerdery.norecop.workshop.pokemon.client.service;

import com.nerdery.norecop.workshop.pokemon.client.model.ThrownPokeballEvent;
import com.nerdery.norecop.workshop.pokemon.client.rabbit.ThrownPokeballEventSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PokeballService {
    private static final Logger LOG = LoggerFactory.getLogger(PokeballService.class);

    @Autowired
    ThrownPokeballEventSender pokemonSender;

    public void throwPokeball() {
        //TODO make pokeball creation work
        ThrownPokeballEvent thrownPokeballEvent = new ThrownPokeballEvent(null, UUID.randomUUID());
        pokemonSender.sendPokemon(thrownPokeballEvent);
    }
}
