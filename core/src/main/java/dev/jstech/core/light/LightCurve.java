/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

/**
 * How bright the game draws a place, and what is asked of it for a place to be drawn as the Core's light has it. The
 * game looks each corner of a face up by its block light and its sky light in a table of its own, warm for a dim lamp
 * and white for a near one, brighter as the player's brightness setting is; the corner's own colour then takes light
 * away from that, and can never add any. So a corner lit by a red lamp is given a block light bright enough for its red
 * and a colour that takes the rest away ({@link #lit}).
 *
 * <p>Works in the table's own measure before the player's setting is applied: light there adds. Made anew whenever what
 * it is made from changes: the setting, the dimension, the daylight. Pure.
 */
public final class LightCurve {

    /* What the open sky gives each channel at its brightest, now. */
    private final double[] sky = new double[CHANNELS];
    /* The least light a place has in this dimension. */
    private final double ambient;
    private final double gamma;
    private final boolean bright;
    private final double daylight;
    /* What each part of a level of block light gives each channel; and what a brightness was before the setting. */
    private final float[][] block = new float[CHANNELS][LEVELS + 1];
    private final float[] before = new float[SHADES + 1];

    /** Red, green and blue. */
    public static final int CHANNELS = 3;
    /** The parts of a level of light the game's table is looked up by. */
    public static final int PARTS = 16;
    /** The brightest block light, in {@link #PARTS}. */
    public static final int LEVELS = LightMath.BRIGHTEST * PARTS;

    private static final int SHADES = 1024;
    private static final double LAMPS = 1.5;
    private static final double GREY = 0.75;
    private static final double GREYED = 0.04;
    /* A dimension the game draws bright whatever its light, as the End, is drawn this much of the way to these. */
    private static final double[] BRIGHT = {0.99, 1.12, 1.0};
    private static final double BRIGHTENED = 0.25;
    /* The night sky's blue, and how much of the way to white it goes; the least of the sky's light a night keeps. */
    private static final double SKY_WHITE = 0.35;
    private static final double NIGHT = 0.05;
    /* How much of a lamp's light a bright sky drowns. */
    private static final double DROWNED = 0.45;
    private static final double FULL = 255.0;
    private static final int RED = 16;
    private static final int GREEN = 8;
    private static final int WHOLE = 0xFF;

    /**
     * @param gamma    the player's brightness setting, from 0 to 1
     * @param ambient  the light every place of the dimension has, from 0 to 1
     * @param bright   whether the game draws the dimension bright whatever its light
     * @param daylight how much of its light the open sky gives now, from 0 to 1
     */
    public LightCurve(final double gamma, final double ambient, final boolean bright, final double daylight) {
        this.gamma = Math.clamp(gamma, 0.0, 1.0);
        this.ambient = ambient;
        this.bright = bright;
        this.daylight = daylight;
        final double given = daylight * (1 - NIGHT) + NIGHT;
        for (int channel = 0; channel < CHANNELS; channel++) {
            final double hue = channel == CHANNELS - 1 ? 1 : daylight + (1 - daylight) * SKY_WHITE;
            this.sky[channel] = bright ? 0 : hue * given;
        }
        for (int part = 0; part <= LEVELS; part++) {
            final double lamp = brightness((double) part / PARTS) * LAMPS;
            this.block[0][part] = (float) lamp;
            this.block[1][part] = (float) (lamp * ((lamp * 0.6 + 0.4) * 0.6 + 0.4));
            this.block[2][part] = (float) (lamp * (lamp * lamp * 0.6 + 0.4));
        }
        int shade = 0;
        for (int i = 0; i <= SHADES; i++) {
            while (shade < SHADES && set((double) shade / SHADES) < (double) i / SHADES) {
                shade++;
            }
            this.before[i] = (float) shade / SHADES;
        }
    }

    /** What light of {@code level} gives {@code channel}, warm where it is dim, as the game's lamps are. */
    public double lamp(final int channel, final double level) {
        final double at = Math.clamp(level * PARTS, 0, LEVELS);
        final int low = (int) at;
        final float[] of = this.block[channel];
        return low >= LEVELS ? of[LEVELS] : of[low] + (of[low + 1] - of[low]) * (at - low);
    }

    /** What the sky gives {@code channel} at a place of sky light {@code level}. */
    public double sky(final int channel, final double level) {
        return this.sky[channel] * brightness(level);
    }

    /**
     * What the lamps' {@code sum} at a place gives each channel, into {@code into} from {@code at} on: as bright as the
     * sum looks, its hue kept whatever the player's setting does to the brightness.
     */
    public void lamps(final long sum, final float[] into, final int at) {
        final int red = LightField.red(sum);
        final int green = LightField.green(sum);
        final int blue = LightField.blue(sum);
        final int most = Math.max(red, Math.max(green, blue));
        if (most == 0) {
            into[at] = 0;
            into[at + 1] = 0;
            into[at + 2] = 0;
            return;
        }
        final double drawn = set(Math.min(1.0, LAMPS * LightFall.eased((double) most / LightFall.WHOLE)));
        into[at] = unset(drawn * red / most);
        into[at + 1] = unset(drawn * green / most);
        into[at + 2] = unset(drawn * blue / most);
    }

    /** How much of a lamp's light is left to see at a place of sky light {@code level}, the sky drowning the rest. */
    public double seen(final double level) {
        return 1 - DROWNED * brightness(level) * this.daylight;
    }

    /**
     * What draws a corner in the light {@code wanted}: the block light to give it, at least {@code least}, in
     * {@link #PARTS}, and the colour to draw it in, {@code 0xRRGGBB}, packed by {@link #packed}.
     *
     * @param wanted the light wanted in each channel, in the table's measure, the sky's in it
     * @param sky    the sky light the game draws the corner with, in {@link #PARTS}
     * @param shade  how dark the corner is besides, 1 for not at all
     */
    public long lit(final double[] wanted, final int sky, final int least, final double shade) {
        final int block = Math.max(least, enough(wanted, sky));
        return packed(block, colour(wanted, sky, block, shade));
    }

    /** The least block light, in {@link #PARTS}, that is bright enough for {@code wanted} in every channel. */
    int enough(final double[] wanted, final int sky) {
        int most = 0;
        for (int channel = 0; channel < CHANNELS; channel++) {
            final double lamp = Math.min(wanted[channel], 1.0) - sky(channel, (double) sky / PARTS);
            most = Math.max(most, partFor(channel, lamp));
        }
        return most;
    }

    /** The colour that takes from a corner drawn at {@code block} and {@code sky} light what is not wanted. */
    int colour(final double[] wanted, final int sky, final int block, final double shade) {
        int out = 0;
        for (int channel = 0; channel < CHANNELS; channel++) {
            final double open = sky(channel, (double) sky / PARTS);
            // The table is drawn whole levels at a time, what lies between two of them half-way from one to the other.
            final int low = block / PARTS;
            final double part = (double) (block % PARTS) / PARTS;
            final double from = drawn(channel, open + this.block[channel][low * PARTS]);
            final double to = part == 0 ? from : drawn(channel, open + this.block[channel][(low + 1) * PARTS]);
            final double share = drawn(channel, wanted[channel]) / (from + (to - from) * part) * shade;
            out = out << GREEN | (int) Math.round(Math.clamp(share, 0.0, 1.0) * FULL);
        }
        return out;
    }

    /** A block light in {@link #PARTS} and a colour, as one number. */
    public static long packed(final int block, final int colour) {
        return (long) block << Integer.SIZE | colour;
    }

    /** The block light of {@code lit}, in {@link #PARTS}. */
    public static int block(final long lit) {
        return (int) (lit >> Integer.SIZE);
    }

    /** The colour of {@code lit}, {@code 0xRRGGBB}. */
    public static int colour(final long lit) {
        return (int) lit;
    }

    /** One channel of a colour, from 0 for its red to 2 for its blue, out of 1. */
    static double channel(final int colour, final int channel) {
        return (colour >> RED - GREEN * channel & WHOLE) / FULL;
    }

    private double brightness(final double level) {
        final double share = level / LightMath.BRIGHTEST;
        final double given = share / (4 - 3 * share);
        return this.ambient + (1 - this.ambient) * given;
    }

    /* A channel as the game's table has it, from the light that lies on it. */
    private double drawn(final int channel, final double light) {
        final double greyed = this.bright ? light + (BRIGHT[channel] - light) * BRIGHTENED
                : light + (GREY - light) * GREYED;
        final double shown = set(Math.clamp(greyed, 0.0, 1.0));
        return Math.clamp(shown + (GREY - shown) * GREYED, 0.0, 1.0);
    }

    /* The player's brightness setting laid on a brightness. */
    private double set(final double bright) {
        final double left = 1 - bright;
        final double brighter = 1 - left * left * left * left;
        return bright + (brighter - bright) * this.gamma;
    }

    private float unset(final double bright) {
        final double at = Math.clamp(bright, 0.0, 1.0) * SHADES;
        final int low = (int) at;
        return low >= SHADES ? this.before[SHADES]
                : (float) (this.before[low] + (this.before[low + 1] - this.before[low]) * (at - low));
    }

    /* The least part of a level that gives {@code channel} as much as {@code light}. */
    private int partFor(final int channel, final double light) {
        final float[] of = this.block[channel];
        int low = 0;
        int high = LEVELS;
        while (low < high) {
            final int middle = low + high >>> 1;
            if (of[middle] < light) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }
}
