package com.nerdery.norecop.workshop.pokemon.server.model;

import java.util.UUID;

public class WildPokemonEvent {
    /**
     * todo should be a pojo that translates directly to json with a jacksonMapper
     */
    private UUID id;
    private String name;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
