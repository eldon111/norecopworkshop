package com.nerdery.norecop.workshop.pokemon.server.controller;

import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon;
import com.nerdery.norecop.workshop.pokemon.server.service.CaptureCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/")
public class CaptureController {
    @Autowired
    private CaptureCacheService captureCacheService;

    @RequestMapping(value = "/trainer/{name}", method = RequestMethod.GET, produces = "application/json")
    public List<Pokemon> getCapturedPokemon(@PathVariable("name") final String name) {
        return captureCacheService.getPokemonForTrainer(name);
    }
}
