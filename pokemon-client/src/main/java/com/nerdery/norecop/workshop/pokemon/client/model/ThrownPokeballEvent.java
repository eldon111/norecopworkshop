package com.nerdery.norecop.workshop.pokemon.client.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class ThrownPokeballEvent {
    private Location location;
    private UUID sightingId;

    @JsonCreator
    public ThrownPokeballEvent(@JsonProperty(value = "location", required = true) Location location,
                               @JsonProperty(value = "sightingId", required = true) UUID sightingId) {
        this.location = location;
        this.sightingId = sightingId;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public UUID getSightingId() {
        return sightingId;
    }

    public void setSightingId(UUID sightingId) {
        this.sightingId = sightingId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ThrownPokeballEvent)) return false;

        ThrownPokeballEvent that = (ThrownPokeballEvent) o;

        if (getLocation() != null ? !getLocation().equals(that.getLocation()) : that.getLocation() != null)
            return false;
        return !(getSightingId() != null ? !getSightingId().equals(that.getSightingId()) : that.getSightingId() != null);

    }

    @Override
    public int hashCode() {
        int result = getLocation() != null ? getLocation().hashCode() : 0;
        result = 31 * result + (getSightingId() != null ? getSightingId().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "ThrownPokeballEvent{" +
                "location=" + location +
                ", sightingId=" + sightingId +
                '}';
    }
}
