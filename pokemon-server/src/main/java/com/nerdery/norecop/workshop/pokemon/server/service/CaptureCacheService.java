package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Placeholder service that acts as an in-memory database of capture data based on trainer name.
 */
@Service
public class CaptureCacheService {
    private final ConcurrentHashMap<String, ConcurrentLinkedQueue<Pokemon>> captures = new ConcurrentHashMap<>();
    private final Object TRAINER_MUTEX = new Object();

    public CaptureCacheService() {}

    public void capturePokemon(final String trainerName, final Pokemon pokemon) {
        getOrCreateTrainer(trainerName).offer(pokemon);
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
    private ConcurrentLinkedQueue<Pokemon> getOrCreateTrainer(final String trainerName) {
        ConcurrentLinkedQueue<Pokemon> trainerQueue = captures.get(trainerName);
        if (trainerQueue == null) {
            synchronized (TRAINER_MUTEX) {
                trainerQueue = captures.get(trainerName);
                if (trainerQueue == null) {
                    trainerQueue = new ConcurrentLinkedQueue<>();
                    captures.put(trainerName, trainerQueue);
                }
            }
        }

        return trainerQueue;
    }

    private ConcurrentLinkedQueue<Pokemon> getOrEmptyTrainer(final String trainerName) {
        ConcurrentLinkedQueue<Pokemon> trainerQueue = captures.get(trainerName);
        if (trainerQueue == null) {
            return new ConcurrentLinkedQueue<>();
        } else {
            return trainerQueue;
        }
    }
}
