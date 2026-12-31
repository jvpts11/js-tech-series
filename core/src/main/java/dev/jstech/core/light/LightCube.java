/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import java.util.Arrays;

/**
 * The light on a thing drawn by itself, a machine or a creature, from each of the six sides: a machine between a red
 * lamp and a blue one is red on one side and blue on the other, as the blocks beside it are. A face takes the sides it
 * looks to, each by how much. All of it is drawn at one block light, the least that is enough for the brightest side,
 * and each side's colour takes the rest away ({@link LightCurve}). Pure.
 */
public final class LightCube {

    private final int block;
    private final float[] colours;

    /** The six sides: along x, up and along z, back and forth of each. */
    public static final int SIDES = 6;

    private static final int GREEN = 8;
    private static final int RED = 16;
    private static final int CHANNEL = 0xFF;
    private static final float FULL = 255.0F;

    private LightCube(final int block, final float[] colours) {
        this.block = block;
        this.colours = colours;
    }

    /**
     * The light on a thing whose sides get {@code lamps} from the lamps about it, in the game's own light at its place.
     *
     * @param lamps each side's three channels, as {@link LightCurve#lamps} gives them; worked in
     * @param block the game's block light at each side, from 0 to 15
     * @param known the level the lamps counted have at each side by the game's own light
     * @param sky   the game's sky light on the thing, from 0 to 15
     */
    public static LightCube of(final LightCurve curve, final double[][] lamps, final double[] block,
                               final double[] known, final double sky) {
        final double seen = curve.seen(sky);
        final int parts = (int) Math.round(sky * LightCurve.PARTS);
        int most = 0;
        for (int side = 0; side < SIDES; side++) {
            for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
                final double others = Math.max(0, curve.lamp(channel, block[side]) - curve.lamp(channel,
                        known[side]));
                lamps[side][channel] = curve.sky(channel, sky) + curve.lamp(channel, 0) + others
                        + lamps[side][channel] * seen;
            }
            most = Math.max(most, curve.enough(lamps[side], parts));
        }
        // What is drawn by itself is looked up whole levels at a time.
        most = Math.min(LightCurve.LEVELS, (most + LightCurve.PARTS - 1) / LightCurve.PARTS * LightCurve.PARTS);
        final float[] colours = new float[SIDES * LightCurve.CHANNELS];
        for (int side = 0; side < SIDES; side++) {
            final int colour = curve.colour(lamps[side], parts, most, 1);
            for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
                colours[side * LightCurve.CHANNELS + channel] = (float) LightCurve.channel(colour, channel);
            }
        }
        return new LightCube(most, colours);
    }

    /** The side that looks along {@code dx, dy, dz}, one of which is 1 or -1 and the others 0. */
    public static int side(final int dx, final int dy, final int dz) {
        if (dx != 0) {
            return dx > 0 ? 0 : 1;
        }
        return dy != 0 ? dy > 0 ? 2 : 3 : dz > 0 ? 4 : 5;
    }

    /** The block light to draw the thing at, in {@link LightCurve#PARTS}. */
    public int block() {
        return this.block;
    }

    /** What {@code channel} of a side's faces is multiplied by. */
    public float share(final int side, final int channel) {
        return this.colours[side * LightCurve.CHANNELS + channel];
    }

    /** {@code argb} as a face that looks along {@code nx, ny, nz}, a unit vector, is drawn in. */
    public int tinted(final int argb, final float nx, final float ny, final float nz) {
        final int x = nx >= 0 ? 0 : 1;
        final int y = ny >= 0 ? 2 : 3;
        final int z = nz >= 0 ? 4 : 5;
        final float ofX = nx * nx;
        final float ofY = ny * ny;
        final float ofZ = nz * nz;
        int out = argb & ~LightMath.WHITE;
        for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
            final int shift = RED - GREEN * channel;
            final float share = share(x, channel) * ofX + share(y, channel) * ofY + share(z, channel) * ofZ;
            out |= Math.clamp(Math.round((argb >> shift & CHANNEL) / FULL * share * FULL), 0, CHANNEL) << shift;
        }
        return out;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof LightCube cube && this.block == cube.block && Arrays.equals(this.colours,
                cube.colours);
    }

    @Override
    public int hashCode() {
        return this.block * 31 + Arrays.hashCode(this.colours);
    }
}
