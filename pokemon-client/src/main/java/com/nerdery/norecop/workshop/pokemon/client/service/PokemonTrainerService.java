package com.nerdery.norecop.workshop.pokemon.client.service;

import com.nerdery.norecop.workshop.pokemon.client.model.PokeballThrow;
import com.nerdery.norecop.workshop.pokemon.client.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.client.rabbit.PokeballThrowSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

/**
 * This service is called whenever your trainer receives word that a Pokemon was sighted.
 * The trainer receives the location and information about the Pokemon that was sighted,
 * and can choose how to respond. By default the trainer will attempt to capture any Pokemon
 * that appears.
 */
public class PokemonTrainerService {
    private static final Logger LOG = LoggerFactory.getLogger(PokemonTrainerService.class);

    private final String name;
    private final PokeballThrowSender sender;

    private final Random random = new Random();

    /**
     * Create a new Pokemon Trainer service.
     *
     * @param name The name of the Pokemon trainer.
     * @param sender RabbitMQ sender for Pokeball Throws.
     */
    public PokemonTrainerService(final String name,
                                 final PokeballThrowSender sender) {
        this.name = name;
        this.sender = sender;
    }

    /**
     * Called whenever a Pokemon is sighted.
     *
     * @param sighting Information about the Pokemon and where it was seen.
     */
    public void respondToPokemonSighting(final PokemonSighting sighting) {
        LOG.info("{} spotted a {} at location {}!", name, sighting.getPokemon().getName(), sighting.getLocation());
        LOG.info("responding to pokeon..." + sighting.getPokemon());
        throwPokeballAtPokemon(sighting, random.nextInt(6));
    }

    /**
     * Throw a Pokeball at a sighted Pokemon. Call this method to capture a Pokemon!
     *
     * Sends a message over RabbitMQ to the server indicating that this trainer is trying to catch a Pokemon.
     *
     * @param sighting The sighting to target.
     * @param slot The party slot to keep this Pokemon in. Valid values are 0 to 5; any other value will result
     *             in the Pokemon being released.
     */
    private void throwPokeballAtPokemon(final PokemonSighting sighting, final int slot) {
        LOG.info("{} is throwing a Pokeball at location {} to capture {}!",
                name, sighting.getLocation(), sighting.getPokemon().getName());

        sender.sendPokeballThrowEvent(new PokeballThrow(sighting.getLocation(), name, slot, "mykey"));
    }
}
