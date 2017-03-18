package com.nerdery.norecop.workshop.pokemon.server.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.io.Serializable;

public class Pokemon implements Serializable {
    private static final long serialVersionUID = 1634538729184759015L;

    public static Pokemon NONE = new Pokemon(0, "", 0, "");

    private final int id;
    private final String name;
    private final int capturePoints;
    private final String type;

    @JsonCreator
    public Pokemon(@JsonProperty("id") final int id,
                   @JsonProperty("name") final String name,
                   @JsonProperty("capturePoints") final int capturePoints,
                   @JsonProperty("type") final String type) {
        this.id = id;
        this.name = name;
        this.capturePoints = capturePoints;
        this.type = type;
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

    public String getType() {
      return type;
    }

    public boolean equals(Object other) {
        if (other != null && other instanceof Pokemon) {
            final Pokemon pokemon = (Pokemon)other;
            return new EqualsBuilder()
                    .append(id, pokemon.id)
                    .append(name, pokemon.name)
                    .append(capturePoints, capturePoints)
                    .append(type, pokemon.type)
                    .isEquals();
        }

        return false;
    }

    public int hashCode() {
        return new HashCodeBuilder().append(id).append(name).append(capturePoints).append(type).toHashCode();
    }

    public static Builder newPokemon(final String name, final String type) {
        return new Builder().withName(name).withType(type);
    }

    public static final class Builder {
        private int id = 0;
        private String name;
        private int capturePoints = 0;
        private String type = "";

        public Pokemon build() {
            return new Pokemon(id, name, capturePoints, type);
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

        public Builder withType(final String type) {
          this.type = type;
          return this;
        }
    }
}
