package com.nerdery.norecop.workshop.pokemon.client.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.io.Serializable;


public class PokeballThrow implements Serializable {
    private final Location location;
    private final String trainerName;
    private final int slot;
    private final String key;

    @JsonCreator
    public PokeballThrow(@JsonProperty("location") final Location location,
                         @JsonProperty("trainerName") final String trainerName,
                         @JsonProperty("slot") final int slot,
                         @JsonProperty("key") final String key) {
        this.location = location;
        this.trainerName = trainerName;
        this.slot = slot;
        this.key = key;
    }

    public Location getLocation() {
        return location;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public int getSlot() {
        return slot;
    }

    public String getKey() { return key;}

    public boolean equals(final Object other) {
        if (other != null && other instanceof PokeballThrow) {
            final PokeballThrow pokeballThrow = (PokeballThrow)other;
            return new EqualsBuilder()
                    .append(location, pokeballThrow.location)
                    .append(trainerName, pokeballThrow.trainerName)
                    .append(slot, pokeballThrow.slot)
                    .append(key, pokeballThrow.key)
                    .isEquals();
        }

        return false;
    }

    public int hashCode() {
        return new HashCodeBuilder().append(location).append(trainerName).append(slot).append(key).toHashCode();
    }

    @Override
    public String toString() {
        return "Location => " + location + "; Trainer => " + trainerName + "; Slot => " + slot + "; Key => " + key;
    }
}
