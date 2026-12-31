/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

/**
 * How a hologram's light moves at one moment, for the picture in the air and the frame round the open screen alike: a
 * band of light that goes through it, fine lines drifting down, a glow at its foot, its rules breathing, motes rising
 * from the emitter, and, twice a turn, a tear that lasts a blink. Every part of it ends a turn where it began it, so
 * the loop has no seam. Plain numbers, with nothing of the game's.
 *
 * @param share how far through its turn it is, from 0 to 1
 * @param turn  which turn it is, so that no two tear in the same places
 */
public record HoloMotion(double share, long turn) {

    /** How long a turn takes. */
    public static final long TURN_MS = 4_000L;
    /** Into how many strips the picture is cut while it tears. */
    public static final int STRIPS = 40;
    /* The band of light starts over the picture and leaves under it. */
    private static final double SWEEP_FROM = -0.15;
    private static final double SWEEP_RUN = 1.35;
    /* How many of its own spacings the lines drift in a turn. */
    private static final int DRIFTS = 8;
    /* The two moments of a turn at which it tears. */
    private static final double FIRST_TEAR = 38.0 / 60;
    private static final double FIRST_MENDED = 40.0 / 60;
    private static final double SECOND_TEAR = 52.0 / 60;
    private static final double SECOND_MENDED = 53.0 / 60;
    private static final double TEAR_STEP = 1.0 / 900;
    private static final int[] TEARS = {-7, -4, 5, 8};
    private static final int ONE_IN = 13;

    /** The moment {@code millis} is, for a hologram whose turn starts {@code offset} of them later than another's. */
    public static HoloMotion at(final long millis, final int offset) {
        final long now = millis + Math.floorMod(offset, TURN_MS);
        return new HoloMotion(Math.floorMod(now, TURN_MS) / (double) TURN_MS, Math.floorDiv(now, TURN_MS));
    }

    /** Where the band of light is, in shares of the picture's height from its top; past both ends for a while. */
    public double sweep() {
        return SWEEP_FROM + SWEEP_RUN * this.share;
    }

    /** How far the lines have drifted down, in shares of the room from one to the next. */
    public double drift() {
        return this.share * DRIFTS % 1.0;
    }

    /** How strong the glow along the picture's foot is. */
    public double foot() {
        return 0.13 + 0.04 * this.wave(2);
    }

    /** How bright the picture is, about 1. */
    public double flicker() {
        return 1.0 + 0.018 * this.wave(5) - (this.torn() ? 0.10 : 0.0);
    }

    /** How bright its rules are, about 0.8. */
    public double pulse() {
        return 0.82 + 0.18 * this.wave(2);
    }

    /** Whether it is torn just now. */
    public boolean torn() {
        return this.share >= FIRST_TEAR && this.share < FIRST_MENDED
                || this.share >= SECOND_TEAR && this.share < SECOND_MENDED;
    }

    /** How far to a side a strip of the picture is torn, in shares of its width; most are not. */
    public double tear(final int strip) {
        if (!this.torn()) {
            return 0.0;
        }
        final long seed = mixed(this.turn * 31 + strip + (this.share < SECOND_TEAR ? 0 : STRIPS));
        return Math.floorMod(seed, ONE_IN) != 0 ? 0.0
                : TEARS[(int) Math.floorMod(seed >>> 8, (long) TEARS.length)] * TEAR_STEP;
    }

    /** How far up a mote is that began at {@code from}, going up {@code times} in a turn. */
    public double rise(final double from, final int times) {
        return (from + this.share * times) % 1.0;
    }

    /** How far out one of the emitter's two rings is, from its middle at 0 to its edge at 1. */
    public double ring(final int which) {
        return (this.share * 2 + which / 2.0) % 1.0;
    }

    /** How far along the rules the glint that runs on them is. */
    public double glint() {
        return this.share * 2 % 1.0;
    }

    /* A wave that comes and goes {@code times} in a turn, from -1 to 1. */
    private double wave(final int times) {
        return Math.sin(2 * Math.PI * times * this.share);
    }

    /* A number with nothing of the one it is made from left to be seen. */
    private static long mixed(final long of) {
        long x = of * 0x9E3779B97F4A7C15L;
        x = (x ^ x >>> 30) * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 27) * 0x94D049BB133111EBL;
        return x ^ x >>> 31;
    }
}
