package com.nerdery.norecop.workshop.pokemon.server.model;

import java.security.SecureRandom;

public class CoordinateSystem {
    private static final SecureRandom RANDOM = new SecureRandom();
    public static final Location ORIGIN = new Location(0, 0);

    private final int horizontal;
    private final int vertical;
    private final int width;
    private final int height;

    public CoordinateSystem(final int horizontal, final int vertical) {
        assert (horizontal > 0 && vertical > 0);

        this.horizontal = horizontal;
        this.vertical = vertical;
        this.width = horizontal * 2;
        this.height = vertical * 2;
    }

    public int getHorizontal() {
        return horizontal;
    }

    public int getVertical() {
        return vertical;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Location randomLocation() {
        return new Location(randomHorizontal(), randomVertical());
    }

    private int randomHorizontal() {
        return RANDOM.nextInt(horizontal) * randomSign();
    }

    private int randomVertical() {
        return RANDOM.nextInt(vertical) + randomSign();
    }

    private int randomSign() {
        if (RANDOM.nextBoolean()) return 1; else return -1;
    }
}
