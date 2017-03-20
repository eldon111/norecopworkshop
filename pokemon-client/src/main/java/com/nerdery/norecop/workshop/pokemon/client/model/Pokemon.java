package com.nerdery.norecop.workshop.pokemon.client.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.io.Serializable;

public class Pokemon implements Serializable {
    private static final long serialVersionUID = 1634538729184759015L;
    private final String name;
    private final int capturePoints;
    private final String type;

    @JsonCreator
    public Pokemon(@JsonProperty("name") final String name,
                   @JsonProperty("capturePoints") final int capturePoints,
                   @JsonProperty("type") final String type) {
        this.name = name;
        this.capturePoints = capturePoints;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public int getCapturePoints() {
        return capturePoints;
    }

    public String getType() { return type; }

    public boolean equals(Object other) {
        if (other != null && other instanceof Pokemon) {
            final Pokemon pokemon = (Pokemon)other;
            return new EqualsBuilder()
                    .append(name, pokemon.name)
                    .append(capturePoints, pokemon.capturePoints)
                    .append(type, pokemon.type)
                    .isEquals();
        }

        return false;
    }

    public int hashCode() {
        return new HashCodeBuilder().append(name).append(capturePoints).toHashCode();
    }

    public static Builder newPokemon(final String name) {
        return new Builder().withName(name);
    }

    @Override
    public String toString() {
        return "Pokemon{" +
                "name='" + name + '\'' +
                ", capturePoints=" + capturePoints +
                ", type='" + type + '\'' +
                '}';
    }

    public static final class Builder {
        private String name;
        private int capturePoints = 0;
        private String type;

        public Pokemon build() {
            return new Pokemon(name, capturePoints, type);
        }

        public Builder withName(final String name) {
            this.name = name;
            return this;
        }

        public Builder withCapturePoints(final int capturePoints) {
            this.capturePoints = capturePoints;
            return this;
        }

        public Builder withType(final String type) {
            this.type = type;
            return this;
        }
    }
}
