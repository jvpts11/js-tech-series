/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

/**
 * The quantum computer's dilution refrigerator (computers/docs/design/quantum.md), as numbers only: how cold it is,
 * from the room's temperature to its base, and how far its processor is calibrated. A second at a time it cools while
 * it has its power, its water and its mixture, and warms while it lacks any; it calibrates once at its base, and a
 * processor that warmed is calibrated again, as every one is after its cryostat opened. A real one takes a day or two
 * to cool; here it takes minutes.
 */
public final class Cryostat {

    private double cold;
    private double calibrated;

    /** How long it takes from the room's temperature to its base, in seconds. */
    public static final int COOL_SECONDS = 300;
    /** How long it takes to warm all the way back once its cold is lost, in seconds. */
    public static final int WARM_SECONDS = 600;
    /** How long its processor takes to be calibrated, in seconds. */
    public static final int CALIBRATE_SECONDS = 60;
    /** What it draws while it cools down, of its processor's watts: its compressor and its pumps at full. */
    public static final double COOLING_SHARE = 0.95;
    /** What it draws to stay cold with nothing to solve. */
    public static final double HOLDING_SHARE = 0.60;
    /** The room's temperature, which a warm cryostat stands at, in kelvin. */
    public static final double ROOM = 293.0;

    /** How far a cryostat is from room temperature, or what it is doing about it. */
    public enum Phase {
        /** At the room's temperature, or warming back to it. */
        WARM,
        /** On its way down. */
        COOLING,
        /** At its base, its processor being calibrated. */
        CALIBRATING,
        /** Cold and calibrated. */
        READY
    }

    /** One of its plates, from the top: where in the cool-down it gets to its temperature, and that temperature. */
    public enum Stage {
        FIRST(50.0, 0.55),
        SECOND(4.0, 0.70),
        STILL(0.8, 0.82),
        COLD_PLATE(0.1, 0.92),
        MIXING(0.01, 1.0);

        private final double base;
        private final double reachedAt;

        Stage(final double base, final double reachedAt) {
            this.base = base;
            this.reachedAt = reachedAt;
        }

        /** The temperature it is held at once cold, in kelvin. */
        public double base() {
            return base;
        }

        /**
         * Its temperature, in kelvin, with the cryostat {@code cold} of the way down: every plate comes down together
         * until each one gets to its own, as the plates above cool those below.
         */
        public double kelvin(final double cold) {
            final double down = Math.max(0.0, Math.min(1.0, cold / reachedAt));
            return ROOM * Math.pow(base / ROOM, down);
        }
    }

    /** One second of it, {@code running} saying whether it has its power, its water and its mixture. */
    public void second(final boolean running) {
        if (!running) {
            cold = Math.max(0.0, cold - 1.0 / WARM_SECONDS);
            calibrated = 0.0;
            return;
        }
        if (cold < 1.0) {
            cold = Math.min(1.0, cold + 1.0 / COOL_SECONDS);
            calibrated = 0.0;
            return;
        }
        calibrated = Math.min(1.0, calibrated + 1.0 / CALIBRATE_SECONDS);
    }

    /** Calibrates its processor from the start, as its console's switch asks. */
    public void recalibrate() {
        calibrated = 0.0;
    }

    /** Where it stands, {@code running} saying whether it is being cooled now. */
    public Phase phase(final boolean running) {
        if (!running) {
            return Phase.WARM;
        }
        if (cold < 1.0) {
            return Phase.COOLING;
        }
        return calibrated < 1.0 ? Phase.CALIBRATING : Phase.READY;
    }

    /** How far down it is, from 0 at the room's temperature to 1 at its base. */
    public double cold() {
        return cold;
    }

    /** How far its processor is calibrated, from 0 to 1. */
    public double calibrated() {
        return calibrated;
    }

    /** Puts it back as it was saved. */
    public void restore(final double cold, final double calibrated) {
        this.cold = clamp(cold);
        this.calibrated = this.cold < 1.0 ? 0.0 : clamp(calibrated);
    }

    /**
     * What the whole machine draws, in watts, with a processor of {@code watts}: the most while it cools down, a part
     * of it to stay cold, and all of it while it solves something.
     */
    public static int draw(final int watts, final Phase phase, final boolean solving) {
        final boolean holding = phase == Phase.READY || phase == Phase.CALIBRATING;
        return (int) Math.round(watts * (solving ? 1.0 : holding ? HOLDING_SHARE : COOLING_SHARE));
    }

    /** A temperature as a console writes it: {@code 50 K}, {@code 2.4 K}, {@code 800 mK}. */
    public static String written(final double kelvin) {
        if (kelvin < 1.0) {
            return Math.max(1L, Math.round(kelvin * 1000.0)) + " mK";
        }
        if (kelvin < 10.0) {
            final long tenths = Math.round(kelvin * 10.0);
            return tenths % 10 == 0 ? tenths / 10 + " K" : tenths / 10 + "." + tenths % 10 + " K";
        }
        return Math.round(kelvin) + " K";
    }

    private static double clamp(final double share) {
        return Double.isNaN(share) ? 0.0 : Math.max(0.0, Math.min(1.0, share));
    }
}
