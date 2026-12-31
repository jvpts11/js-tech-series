/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

/**
 * How a delivery rocket flies (computers/docs/design/survival.md, "The software catalogue"): where it is and how it
 * stands at each tick of its life, worked out from its age alone, so the server and every player's game agree on it
 * with nothing sent. It falls burning, lights its engine, lands on its legs, opens its doors and slides its parcel out,
 * and once that is taken draws its tray in, shuts and climbs away.
 *
 * <p>{@code age} is the ticks since it was let go of; {@code taken} those since its parcel was taken, below zero while
 * it is there.
 */
public final class RocketFlight {

    /** When, in ticks of its age, its engine lights, it lands, its doors begin to open, and its parcel is out. */
    public static final int BRAKES = 44;
    public static final int LANDS = 104;
    public static final int OPENS = 116;
    public static final int OPEN = 148;
    /** When, in ticks since its parcel was taken, its tray goes in, it is shut, it lifts off, and it is gone. */
    public static final int SHUTS = 6;
    public static final int SHUT = 34;
    public static final int LIFTS = 46;
    public static final int GONE = 150;
    /** The {@code taken} of a rocket whose parcel is still there. */
    public static final double NOT_TAKEN = -1.0;

    private static final double SECOND = 20.0;
    /* How high its engine lights, in blocks, and how it falls until then: its speed there, and what it had over it. */
    private static final double BRAKES_AT = 40.0;
    private static final double FALLS = 34.0;
    private static final double SLOWS = 20.0;
    /* The climb: so many blocks in its first second, and how it gathers speed. */
    private static final double CLIMBS = 2.6;
    private static final double GATHERS = 2.4;
    /* How far to its side it comes down from, and how that closes over the last blocks of the fall. */
    private static final double ASIDE = 12.0;
    private static final double CLOSES = 18.0;
    private static final double CURVE = 1.6;
    private static final double SLANT = 0.04;
    private static final double AHEAD = 0.1;
    private static final double AHEAD_CLOSES = 0.2;
    /* How far its nose leans back the way it came, in degrees, and how high it stands upright from down. */
    private static final double LEANS = 13.0;
    private static final double UPRIGHT_BY = 34.0;
    /* The fins and the legs: when each begins to swing out as it falls and to fold as it climbs, and for how long. */
    private static final double FINS_AT = 30.0;
    private static final double FINS_TAKE = 12.0;
    private static final double LEGS_BEFORE = 36.0;
    private static final double LEGS_TAKE = 22.0;
    private static final double FOLD_AFTER = 16.0;
    /* The doors, and the tray that follows them: how long each takes to come out and to go in, in ticks. */
    private static final double DOORS_TAKE = 18.0;
    private static final double TRAY_AFTER = 13.0;
    private static final double TRAY_IN = 14.0;
    private static final double DOORS_SHUT = 16.0;
    /* How long its legs give as it lands, in ticks, and how long before it lifts its engine lights. */
    private static final double GIVES = 12.0;
    private static final double LIGHTS_BEFORE = 6.0;

    private RocketFlight() {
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

    /** How far its nose leans back the way it came, in degrees: upright as it lands, and all the way up. */
    public static double lean(final double age) {
        return age >= LANDS ? 0.0 : LEANS * ease(height(age, NOT_TAKEN) / UPRIGHT_BY);
    }

    /** How far open its doors are, 0 shut to 1 swung back. */
    public static double doors(final double age, final double taken) {
        return taken >= 0.0 ? 1.0 - ease((taken - SHUT + DOORS_SHUT) / DOORS_SHUT) : ease((age - OPENS) / DOORS_TAKE);
    }

    /** How far out its tray is, 0 in the bay to 1 out of the doors. */
    public static double tray(final double age, final double taken) {
        return taken >= 0.0 ? 1.0 - ease((taken - SHUTS) / TRAY_IN)
                : ease((age - OPENS - TRAY_AFTER) / (OPEN - OPENS - TRAY_AFTER));
    }

    /** How far out its grid fins are, 0 folded up along it to 1 out. */
    public static double fins(final double age, final double taken) {
        return taken > LIFTS ? folds(taken, FINS_TAKE) : ease((age - FINS_AT) / FINS_TAKE);
    }

    /** How far down its legs are, 0 folded up along it to 1 standing. */
    public static double legs(final double age, final double taken) {
        return taken > LIFTS ? folds(taken, LEGS_TAKE) : ease((age - LANDS + LEGS_BEFORE) / LEGS_TAKE);
    }

    /** How far its legs have given under it, 0 to 1: a moment as it lands. */
    public static double sinks(final double age) {
        final double x = (age - LANDS) / GIVES;
        return x <= 0.0 || x >= 1.0 ? 0.0 : Math.sin(x * Math.PI) * (1.0 - x);
    }

    /** Whether its engine burns. */
    public static boolean burns(final double age, final double taken) {
        return age >= BRAKES && age < LANDS || taken >= LIFTS - LIGHTS_BEFORE;
    }

    /** Whether it is falling with its fire round it, before its engine lights. */
    public static boolean enters(final double age) {
        return age < BRAKES;
    }

    /** Whether it stands on the ground, in the way of whoever walks there. */
    public static boolean stands(final double age, final double taken) {
        return age >= LANDS && taken < LIFTS;
    }

    /** Whether its parcel can be taken: out on its tray, and there. */
    public static boolean offers(final double age, final double taken) {
        return age >= OPEN && taken < 0.0;
    }

    private static double folds(final double taken, final double takes) {
        return 1.0 - ease((taken - LIFTS - FOLD_AFTER) / takes);
    }

    private static double ease(final double x) {
        final double t = Math.clamp(x, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }
}
