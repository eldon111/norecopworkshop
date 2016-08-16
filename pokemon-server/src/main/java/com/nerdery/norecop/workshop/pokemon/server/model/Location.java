package com.nerdery.norecop.workshop.pokemon.server.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.io.Serializable;

public class Location implements Serializable {
    private static final long serialVersionUID = 2089845572378890963L;

    private final int x;
    private final int y;

    @JsonCreator
    public Location(@JsonProperty("x") final int x,
                    @JsonProperty("y") final int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean equals(Object other) {
        if (other != null && other instanceof Location) {
            final Location location = (Location)other;
            return (x == location.x) && (y == location.y);
        }

        return false;
    }

    public int hashCode() {
        return new HashCodeBuilder().append(x).append(y).toHashCode();
    }

    public String toString() {
        return "(" + x + "," + y + ")";
    }
}