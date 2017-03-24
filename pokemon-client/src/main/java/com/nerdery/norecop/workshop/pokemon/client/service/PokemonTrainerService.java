package com.nerdery.norecop.workshop.pokemon.client.service;

import com.nerdery.norecop.workshop.pokemon.client.model.PokeballThrow;
import com.nerdery.norecop.workshop.pokemon.client.model.Pokemon;
import com.nerdery.norecop.workshop.pokemon.client.model.PokemonSighting;
import com.nerdery.norecop.workshop.pokemon.client.model.Trainer;
import com.nerdery.norecop.workshop.pokemon.client.rabbit.PokeballThrowSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * This service is called whenever your trainer receives word that a Pokemon was sighted.
 * The trainer receives the location and information about the Pokemon that was sighted,
 * and can choose how to respond. By default the trainer will attempt to capture any Pokemon
 * that appears.
 */
public class PokemonTrainerService {
    private static final Logger LOG = LoggerFactory.getLogger(PokemonTrainerService.class);

    private TrainerParsingService trainerParsingService = new TrainerParsingService();

    private final String name;
    private final String targetName;
    private final String key;
    private final PokeballThrowSender sender;

    /**
     * Create a new Pokemon Trainer service.
     *
     * @param name The name of the Pokemon trainer.
     * @param sender RabbitMQ sender for Pokeball Throws.
     */
    public PokemonTrainerService(final String name,
                                 final String targetName,
                                 final String key,
                                 final PokeballThrowSender sender) {
        this.name = name;
        this.targetName = targetName;
        this.key = key;
        this.sender = sender;
    }

    /**
     * Called whenever a Pokemon is sighted.
     *
     * @param sighting Information about the Pokemon and where it was seen.
     */
    public void respondToPokemonSighting(final PokemonSighting sighting) {
        LOG.info("{} spotted a {} at location {}!", name, sighting.getPokemon(), sighting.getLocation());
        LOG.info("responding to pokemon..." + sighting.getPokemon());
        List<Trainer> trainers = trainerParsingService.parse(retrieveTrainers());

        Optional<Trainer> me = trainers.stream().filter(t -> t.name.equals(this.targetName)).findFirst();

        me.ifPresent(m -> {
            LOG.info("my crappiest pokemon: {}", m.getCrappiestPokemon());
            LOG.info("my best pokemon: {}", m.getBestPokemon());
        });

        Optional<Pokemon> myCrappiest = me.map(Trainer::getCrappiestPokemon);
        if (myCrappiest.map(Pokemon::getCapturePoints).orElse(-1) < sighting.getPokemon().getCapturePoints()) {
            LOG.info("capturing {}!", sighting.getPokemon());
            throwPokeballAtPokemon(sighting, me.map(Trainer::getCrappiestIndex).orElse(0));
        }
    }

    private String retrieveTrainers() {
        try (InputStream response = new URL("http://pokeserver.nerderylabs.com/teams").openStream()) {
            return new BufferedReader(new InputStreamReader(response)).lines().collect(Collectors.joining());
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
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
        sender.sendPokeballThrowEvent(new PokeballThrow(sighting.getLocation(), targetName, slot, key));
    }
}
