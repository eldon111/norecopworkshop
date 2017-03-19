package com.nerdery.norecop.workshop.pokemon.server.service;

import com.nerdery.norecop.workshop.pokemon.server.model.PokeballThrow;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class PlayerKeyCacheService {

    private final ConcurrentHashMap<String, String> keys = new ConcurrentHashMap<>();

    public PlayerKeyCacheService() {}

    public boolean validate(PokeballThrow pokeballThrow) {
        return validate(pokeballThrow.getTrainerName(), pokeballThrow.getKey());
    }

    public synchronized boolean validate(final String trainerName, final String requestKey) {
        String registeredKey = keys.get(trainerName);
        if(registeredKey == null) {
            if(requestKey != null) { keys.put(trainerName, requestKey); }
            return true;
        } else return registeredKey.equals(requestKey);
    }

    public synchronized boolean register(final String trainerName, final String requestKey) {
        String registeredKey = keys.get(trainerName);
        if(registeredKey == null) {
            if(requestKey != null) {
                keys.put(trainerName, requestKey);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public synchronized boolean isValid(final String trainerName, final String requestKey) {
        String registeredKey = keys.get(trainerName);
        if(registeredKey == null) {
            return requestKey == null;
        } else {
            return registeredKey.equals(requestKey);
        }
    }
}
