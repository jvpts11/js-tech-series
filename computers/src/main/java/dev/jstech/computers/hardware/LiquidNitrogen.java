/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

/**
 * Liquid nitrogen as an overclocker's cooler (computers/docs/design/temperature.md, "Overclocking"), in the figures of
 * the real one: it boils at 196 °C under zero, and a litre takes some 160 kJ with it as it goes. Pure arithmetic.
 */
public final class LiquidNitrogen {

    /** What the pot over a processor holds, and what a Dewar carries, in millibuckets. */
    public static final int POT = 1_000;
    public static final int DEWAR = 8_000;
    /** How far under its surroundings the pot keeps a processor with nothing to do, in °C. */
    public static final double CHILL = 170.0;
    /** What the pot takes away while it holds any, in watts, and dry: a copper cup on a processor. */
    public static final int COLD_WATTS = 1_500;
    public static final int DRY_WATTS = 15;
    /* The joules a millibucket takes with it, and what boils off by itself in a second. */
    private static final double JOULES = 160.0;
    private static final double IDLE = 0.4;

    private LiquidNitrogen() {
    }

    /** The millibuckets that boil off in one second under processors making {@code watts}. */
    public static double boiled(final double watts) {
        return IDLE + Math.max(0.0, watts) / JOULES;
    }

    /** The seconds {@code held} millibuckets last under processors making {@code watts}. */
    public static int lasts(final double held, final double watts) {
        return (int) (held / boiled(watts));
    }
}
