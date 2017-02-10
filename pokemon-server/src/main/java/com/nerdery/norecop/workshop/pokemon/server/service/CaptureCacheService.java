package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Placeholder service that acts as an in-memory database of capture data based on trainer name.
 */
@Service
public class CaptureCacheService {
    private static final org.slf4j.Logger LOG = LoggerFactory.getLogger(CaptureCacheService.class);

    private static final int NUM_SLOTS = 6;

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Pokemon>> captures = new ConcurrentHashMap<>();
    private final Object TRAINER_MUTEX = new Object();

    public CaptureCacheService() {}

    public void capturePokemon(final String trainerName, final Pokemon pokemon, final int slot) {
        if(slot >= 0 && slot < NUM_SLOTS) {
            getOrCreateTrainer(trainerName).set(slot, pokemon);
        } else {
            LOG.warn("{} attempted to place a Pokemon in invalid slot # {}.", trainerName, slot);
        }
    }

    public Set<String> getAllTrainers() {
        return captures.keySet();
    }

    public List<Pokemon> getPokemonForTrainer(final String trainerName) {
        final List<Pokemon> pokemon = new ArrayList<>();
        pokemon.addAll(getOrEmptyTrainer(trainerName));
        return pokemon;
    }

    /**
     * Retrieve the queue for a named trainer. If the queue does not exist, create that queue and associate
     * it with the trainer.
     *
     * @param trainerName The name of the trainer.
     * @return The queue of the trainer.
     */
    private CopyOnWriteArrayList<Pokemon> getOrCreateTrainer(final String trainerName) {
        CopyOnWriteArrayList<Pokemon> party = captures.get(trainerName);
        if (party == null) {
            synchronized (TRAINER_MUTEX) {
                party = captures.computeIfAbsent(trainerName, k -> emptyParty());
            }
        }

        return party;
    }

    private CopyOnWriteArrayList<Pokemon> getOrEmptyTrainer(final String trainerName) {
        CopyOnWriteArrayList<Pokemon> party = captures.get(trainerName);
        if (party == null) {
            return emptyParty();
        } else {
            return party;
        }
    }

    private CopyOnWriteArrayList<Pokemon> emptyParty() {
        Pokemon[] partyArray = new Pokemon[6];
        Arrays.fill(partyArray, Pokemon.NONE);
        return new CopyOnWriteArrayList<>(partyArray);
    }
}
