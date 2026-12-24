/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.power;

/**
 * How a UPS's gauge shows its charge: how many of its lights are lit, and how far its needle has turned. Pure, so what
 * the block says is tested without the game.
 */
public final class UpsGauge {

    /** The percent of a battery with no more to take. */
    public static final int FULL_PERCENT = 100;
    private static final int WHOLE = 1_000;
    /* How far the needle turns to either side of upright, in degrees, as its meter's arc is drawn. */
    private static final float SWING = 56.0F;

    private UpsGauge() {
    }

    /**
     * How many of {@code lights} are lit for a battery {@code permille} full: every one for a full battery, none for an
     * empty one, and at least the lowest while there is anything in it, as a real one's last light says.
     */
    public static int lit(final int permille, final int lights) {
        if (permille <= 0 || lights <= 0) {
            return 0;
        }
        return Math.clamp((long) permille * lights / WHOLE, 1, lights);
    }

    /**
     * How far the needle stands from upright for a battery {@code permille} full, in degrees turned as one looks at the
     * model's front: to the left for an empty battery and to the right for a full one.
     */
    public static float needle(final int permille) {
        return SWING * (2.0F * Math.clamp(permille, 0, WHOLE) / WHOLE - 1.0F);
    }
}
