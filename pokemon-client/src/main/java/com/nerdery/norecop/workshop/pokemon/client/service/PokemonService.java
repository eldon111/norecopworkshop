package com.nerdery.norecop.workshop.pokemon.client.service;

import com.nerdery.norecop.workshop.pokemon.client.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.client.rabbit.ThrownPokeballEventSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public class PokemonService {

    public void processPokemonSighting(PokemonSighting pokemonSighting) {
        //TODO process an incoming event
    }
}
