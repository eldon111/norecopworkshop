package com.nerdery.norecop.workshop.pokemon.server.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class ThrownPokemonEvent {
    /**
     * todo should be a pojo that translates directly to json with a jacksonMapper
     */
    private UUID id;
    private String name;

    /**
     * Constructor is needed to enforce inclusion of json properties.  Without constructor properties are not created
     *
     * @param id
     * @param name
     */
    @JsonCreator
    public ThrownPokemonEvent(@JsonProperty(value = "id", required = true) UUID id, @JsonProperty(value = "name", required = true) String name) {
        this.id = id;
        this.name = name;
    }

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
