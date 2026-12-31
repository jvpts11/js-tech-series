/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

/**
 * How the Core's light falls with distance, and how light of several lamps meets. A lamp's light is as bright a few
 * steps away in every direction, a circle about it, where the game's falls as a diamond, a level less each block. It
 * goes to nothing before the game's own would, softly. Lights add as light does, channel by channel, and the sum is
 * eased, so many lamps together never burn white. Pure; colours are {@code 0xRRGGBB}.
 */
public final class LightFall {

    /** What one whole channel of a lamp's light counts as in a sum: sums are kept as whole numbers of these. */
    public static final int WHOLE = 2048;

    /* How far a level carries, in blocks, and how quickly its light thins on the way. */
    private static final double BLOCKS_A_LEVEL = 0.92;
    private static final double THINS = 0.16;
    private static final double THINS_LESS = 0.05;
    /* The least a channel gets of a colour that has none of it, so a pure red still shows the block it lights. */
    private static final double PALEST = 0.12;
    /* How strong a lamp is beside itself, and how soon a sum of lamps is as bright as light gets. */
    private static final double BESIDE = 1.12;
    private static final double EASE = 1.12;
    private static final int CHANNEL = 0xFF;
    private static final int RED = 16;
    private static final int GREEN = 8;

    private LightFall() {
    }

    /** How far a lamp of {@code level} lights, in blocks. */
    public static double reach(final int level) {
        return level * BLOCKS_A_LEVEL;
    }

    /** The share of its light a lamp of {@code level} gives {@code distance} blocks along the way it goes, 0 to 1. */
    public static double at(final double distance, final int level) {
        final double reach = reach(level);
        if (distance >= reach) {
            return 0;
        }
        final double along = distance / reach;
        final double left = 1 - along * along;
        final double square = distance * distance;
        return left * left / (1 + THINS * square / (1 + THINS_LESS * square));
    }

    /** How strong a lamp of {@code level} is when nothing says otherwise: a dim one is dim beside itself too. */
    public static double strength(final int level) {
        return (double) Math.clamp(level, 0, LightMath.BRIGHTEST) / LightMath.BRIGHTEST;
    }

    /**
     * What a lamp of {@code colour} and {@code strength} gives a place that gets {@code share} of its light: the three
     * channels in {@link #WHOLE}ths, packed for a {@link LightField}. A colour counts by its hue, its brightest channel
     * whole.
     */
    static long given(final int colour, final double strength, final double share) {
        final int red = colour >> RED & CHANNEL;
        final int green = colour >> GREEN & CHANNEL;
        final int blue = colour & CHANNEL;
        final double most = Math.max(red, Math.max(green, blue));
        final double all = strength * share * BESIDE * WHOLE;
        if (most <= 0) {
            return LightField.packed(Math.round(all), Math.round(all), Math.round(all));
        }
        return LightField.packed(Math.round(channel(red / most) * all), Math.round(channel(green / most) * all),
                Math.round(channel(blue / most) * all));
    }

    /** How bright a sum of lamps looks, from 0 to 1, its brightest channel being {@code sum} whole lamps. */
    public static double eased(final double sum) {
        return sum <= 0 ? 0 : 1 - Math.exp(-EASE * sum);
    }

    private static double channel(final double share) {
        return PALEST + (1 - PALEST) * share;
    }
}
