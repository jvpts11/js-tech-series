/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

/**
 * How a delivery capsule flies (computers/docs/design/survival.md, "The software catalogue"): where it is and how it
 * stands at each tick of its life, worked out from its age alone, so the server and every player's game agree on it
 * with nothing sent. It falls burning, is stopped by its rockets, opens round the parcel, and once that is taken shuts
 * and climbs away.
 *
 * <p>{@code age} is the ticks since it was let go of; {@code taken} those since its parcel was taken, below zero while
 * it is there.
 */
public final class CapsuleFlight {

    /** When, in ticks of its age, its rockets light, it lands, its petals begin to open, and they are open. */
    public static final int BRAKES = 40;
    public static final int LANDS = 82;
    public static final int OPENS = 98;
    public static final int OPEN = 120;
    /** When, in ticks since its parcel was taken, its petals begin to shut, are shut, it lifts off, and it is gone. */
    public static final int SHUTS = 10;
    public static final int SHUT = 26;
    public static final int LIFTS = 36;
    public static final int GONE = 130;
    /** The {@code taken} of a capsule whose parcel is still there. */
    public static final double NOT_TAKEN = -1.0;

    private static final double SECOND = 20.0;
    /* How high its rockets light, in blocks, and how it falls until then: its speed there, and what it had over it. */
    private static final double BRAKES_AT = 24.0;
    private static final double FALLS = 48.0;
    private static final double SLOWS = 12.0;
    /* The climb: so many blocks in its first second, and how it gathers speed. */
    private static final double CLIMBS = 3.2;
    private static final double GATHERS = 2.4;
    /* How far to its side it comes down from, and how that closes over the last blocks of the fall. */
    private static final double ASIDE = 12.0;
    private static final double CLOSES = 13.0;
    private static final double CURVE = 1.6;
    private static final double SLANT = 0.04;
    private static final double AHEAD = 0.24;
    private static final double AHEAD_CLOSES = 0.2;
    /* The legs: when they begin to swing down after the rockets light, and how long they take, in ticks. */
    private static final double LEGS_AFTER = 10.0;
    private static final double LEGS_TAKE = 16.0;
    private static final double LEGS_FOLD_AFTER = 14.0;
    /* How long its feet give as it lands, in ticks. */
    private static final double GIVES = 10.0;

    private CapsuleFlight() {
    }

    /** How high over the ground it is, in blocks. */
    public static double height(final double age, final double taken) {
        if (taken > LIFTS) {
            return CLIMBS * Math.pow((taken - LIFTS) / SECOND, GATHERS);
        }
        if (age < BRAKES) {
            final double left = (BRAKES - age) / SECOND;
            return BRAKES_AT + FALLS * left + SLOWS * left * left;
        }
        if (age < LANDS) {
            final double left = (LANDS - age) / (LANDS - BRAKES);
            return BRAKES_AT * left * left;
        }
        return 0.0;
    }

    /** How far to the east of where it lands it is, in blocks, still falling. */
    public static double east(final double age) {
        if (age >= LANDS) {
            return 0.0;
        }
        final double height = height(age, NOT_TAKEN);
        return ASIDE * (1.0 - Math.exp(-Math.pow(height / CLOSES, CURVE))) + height * SLANT;
    }

    /** How far to the south of where it lands it is, in blocks, still falling. */
    public static double south(final double age) {
        return age >= LANDS ? 0.0 : height(age, NOT_TAKEN) * AHEAD + east(age) * AHEAD_CLOSES;
    }

    /** How far open its petals are, 0 shut to 1 flat. */
    public static double open(final double age, final double taken) {
        if (taken > SHUTS) {
            return 1.0 - ease((taken - SHUTS) / (SHUT - SHUTS));
        }
        final double x = clamp((age - OPENS) / (OPEN - OPENS));
        // They swing past a little and back, as anything on a spring does.
        return ease(x) + 0.05 * Math.sin(x * Math.PI * 3.0) * (1.0 - x);
    }

    /** How far down its legs are, 0 folded along its sides to 1 standing. */
    public static double legs(final double age, final double taken) {
        return taken > LIFTS ? 1.0 - ease((taken - LIFTS - LEGS_FOLD_AFTER) / LEGS_TAKE)
                : ease((age - BRAKES - LEGS_AFTER) / LEGS_TAKE);
    }

    /** How far its feet have given under it, 0 to 1: a moment as it lands. */
    public static double sinks(final double age) {
        final double x = (age - LANDS) / GIVES;
        return x <= 0.0 || x >= 1.0 ? 0.0 : Math.sin(x * Math.PI) * (1.0 - x);
    }

    /** Whether its rockets burn. */
    public static boolean burns(final double age, final double taken) {
        return age >= BRAKES && age < LANDS || taken >= LIFTS - 4;
    }

    /** Whether it is falling with its fire round it, before its rockets light. */
    public static boolean enters(final double age) {
        return age < BRAKES;
    }

    /** Whether its parcel can be taken: open, and there. */
    public static boolean offers(final double age, final double taken) {
        return age >= OPEN && taken < 0.0;
    }

    private static double ease(final double x) {
        final double t = clamp(x);
        return t * t * (3.0 - 2.0 * t);
    }

    private static double clamp(final double x) {
        return Math.clamp(x, 0.0, 1.0);
    }
}
