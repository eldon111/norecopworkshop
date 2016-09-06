package com.nerdery.norecop.workshop.pokemon.client.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a sighting that Pokemon Masters can respond to.
 *
 * This contains a unique id, a location within the world, the pokemon sighted at the location, and
 * the timestamp at which this sighting occurred.
 */
public class PokemonSighting implements Serializable {
    private static final long serialVersionUID = 6069330502299923863L;

    private final UUID id;
    private final Location location;
    private final Pokemon pokemon;
    private final LocalDateTime timestamp;

    @JsonCreator
    public PokemonSighting(@JsonProperty("id") final UUID id,
                           @JsonProperty("location") final Location location,
                           @JsonProperty("pokemon") final Pokemon pokemon,
                           @JsonProperty("timestamp") final LocalDateTime timestamp) {
        this.id = id;
        this.location = location;
        this.pokemon = pokemon;
        this.timestamp = timestamp;
    }

    public PokemonSighting(final Location location, final Pokemon pokemon) {
        this.id = UUID.randomUUID();
        this.timestamp = LocalDateTime.now();
        this.location = location;
        this.pokemon = pokemon;
    }

    public UUID getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public Pokemon getPokemon() {
        return pokemon;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public boolean equals(Object other) {
        if (other != null && other instanceof PokemonSighting) {
            final PokemonSighting sighting = (PokemonSighting)other;
            return new EqualsBuilder()
                    .append(id, sighting.id)
                    .append(location, sighting.location)
                    .append(pokemon, sighting.pokemon)
                    .append(timestamp, sighting.timestamp)
                    .isEquals();
        }

        return false;
    }

    public int hashCode() {
        return new HashCodeBuilder().append(id).append(location).append(pokemon).append(timestamp).toHashCode();
    }

    public static Builder newSighting() {
        return new Builder();
    }

    public static final class Builder {
        private UUID id = UUID.randomUUID();
        private Location location;
        private Pokemon pokemon;
        private LocalDateTime timestamp = LocalDateTime.now();

        public Builder() {}

        public PokemonSighting build() {
            return new PokemonSighting(id, location, pokemon, timestamp);
        }

        public Builder withId(final UUID id) {
            this.id = id;
            return this;
        }

        public Builder withRandomId() {
            this.id = UUID.randomUUID();
            return this;
        }

        public Builder withLocation(final Location location) {
            this.location = location;
            return this;
        }

        public Builder withPokemon(final Pokemon pokemon) {
            this.pokemon = pokemon;
            return this;
        }

        public Builder withTimestamp(final LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder withNow() {
            this.timestamp = LocalDateTime.now();
            return this;
        }
    }
}
