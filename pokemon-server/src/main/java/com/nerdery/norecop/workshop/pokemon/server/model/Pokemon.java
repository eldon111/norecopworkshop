package com.nerdery.norecop.workshop.pokemon.server.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.io.Serializable;

public class Pokemon implements Serializable {
    private static final long serialVersionUID = 1634538729184759015L;

    public static Pokemon NONE = new Pokemon(0, "", 0);

    private final int id;
    private final String name;
    private final int capturePoints;

    @JsonCreator
    public Pokemon(@JsonProperty("id") final int id,
                   @JsonProperty("name") final String name,
                   @JsonProperty("capturePoints") final int capturePoints) {
        this.id = id;
        this.name = name;
        this.capturePoints = capturePoints;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapturePoints() {
        return capturePoints;
    }

    public boolean equals(Object other) {
        if (other != null && other instanceof Pokemon) {
            final Pokemon pokemon = (Pokemon)other;
            return new EqualsBuilder()
                    .append(id, pokemon.id)
                    .append(name, pokemon.name)
                    .append(capturePoints, pokemon.capturePoints)
                    .isEquals();
        }

        return false;
    }

    public int hashCode() {
        return new HashCodeBuilder().append(id).append(name).append(capturePoints).toHashCode();
    }

    public static Builder newPokemon(final String name) {
        return new Builder().withName(name);
    }

    public static final class Builder {
        private int id = 0;
        private String name;
        private int capturePoints = 0;

        public Pokemon build() {
            return new Pokemon(id, name, capturePoints);
        }

        public Builder withId(final int id) {
            this.id = id;
            return this;
        }

        public Builder withName(final String name) {
            this.name = name;
            return this;
        }

        public Builder withCapturePoints(final int capturePoints) {
            this.capturePoints = capturePoints;
            return this;
        }
    }
}
