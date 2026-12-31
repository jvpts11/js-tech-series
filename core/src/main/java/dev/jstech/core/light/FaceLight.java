/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

/**
 * The light on the faces of one block: each corner of a face takes the light of the places it looks into, blended by
 * how near it is to each, so light falls smoothly across a floor; a place inside a wall gives none, and darkens the
 * corner as walls that meet do. A corner is told the block light and the colour that draw it so ({@link LightCurve}).
 *
 * <p>The places about the block are asked for only as a corner looks into them, and once each: most faces of a world
 * are never drawn. Pure; used by one thread at a time.
 */
public final class FaceLight {

    private final LightCurve curve;
    private final IPlaces places;
    /* What the lamps give each place and channel, and what the game's own light and the sky's are there. */
    private final float[] lamps = new float[PLACES * LightCurve.CHANNELS];
    private final float[] known = new float[PLACES];
    private final byte[] block = new byte[PLACES];
    private final byte[] sky = new byte[PLACES];
    private final int[] glass = new int[PLACES];
    private final byte[] state = new byte[PLACES];
    /* The corner being worked out. */
    private final double[] wanted = new double[LightCurve.CHANNELS];

    /** A corner the lamps leave as the game draws it. */
    public static final long NONE = -1;

    /* The places around a block, three a side, the block's own in the middle. */
    private static final int PLACES = 27;
    private static final byte OPEN = 1;
    private static final byte CLOSED = 2;
    /* How much darker than the game's a corner is that one, two or three of its four places close in on. */
    private static final double[] CLOSING = {1.0, 0.95, 0.87, 0.85, 0.85};
    private static final double QUARTERS = 4;
    private static final double NOTHING = 1e-4;
    private static final double HALF = 0.5;

    /** The faces of a block among {@code places}, drawn as {@code curve} says the game draws. */
    public FaceLight(final LightCurve curve, final IPlaces places) {
        this.curve = curve;
        this.places = places;
    }

    /**
     * What draws the corner at {@code x, y, z} of a face that looks along {@code dx, dy, dz}, in the block's own measure
     * (0 to 1 across it), packed as {@link LightCurve#packed}; {@link #NONE} where no lamp the Core knows of lights it.
     *
     * @param smooth whether the game blends the light over the face, rather than drawing it whole in one light
     */
    public long corner(final double x, final double y, final double z, final int dx, final int dy, final int dz,
                       final boolean smooth) {
        final double u = Math.clamp(x + dx * HALF - HALF, -1.0, 1.0);
        final double v = Math.clamp(y + dy * HALF - HALF, -1.0, 1.0);
        final double w = Math.clamp(z + dz * HALF - HALF, -1.0, 1.0);
        final int i0 = low(u);
        final int j0 = low(v);
        final int k0 = low(w);
        final double fu = u - i0;
        final double fv = v - j0;
        final double fw = w - k0;
        // The place the middle of the face looks into, which stands in for one no light is in, as the game has it.
        final int front = index(front(x, dx), front(y, dy), front(z, dz));
        double red = 0;
        double green = 0;
        double blue = 0;
        double known = 0;
        double open = 0;
        double block = 0;
        double sky = 0;
        double glassRed = 0;
        double glassGreen = 0;
        double glassBlue = 0;
        for (int corner = 0; corner < 8; corner++) {
            final double share = ((corner & 1) == 0 ? 1 - fu : fu) * ((corner >> 1 & 1) == 0 ? 1 - fv : fv)
                    * ((corner >> 2 & 1) == 0 ? 1 - fw : fw);
            if (share <= 0) {
                continue;
            }
            final int at = index(i0 + (corner & 1), j0 + (corner >> 1 & 1), k0 + (corner >> 2 & 1));
            final boolean closed = look(at) == CLOSED;
            final int game = (this.block[at] | this.sky[at]) != 0 ? at : front;
            look(game);
            block += share * this.block[game];
            sky += share * this.sky[game];
            if (closed) {
                continue;
            }
            open += share;
            red += share * this.lamps[at * LightCurve.CHANNELS];
            green += share * this.lamps[at * LightCurve.CHANNELS + 1];
            blue += share * this.lamps[at * LightCurve.CHANNELS + 2];
            known += share * this.known[at];
            glassRed += share * LightCurve.channel(this.glass[at], 0);
            glassGreen += share * LightCurve.channel(this.glass[at], 1);
            glassBlue += share * LightCurve.channel(this.glass[at], 2);
        }
        if (open <= 0) {
            return NONE;
        }
        final double lamps = Math.max(red, Math.max(green, blue)) / open;
        final boolean tinted = sky > 0 && Math.min(glassRed, Math.min(glassGreen, glassBlue)) < open - NOTHING;
        if (lamps < NOTHING && !tinted) {
            return NONE;
        }
        final double flatBlock = smooth ? block : this.block[front];
        final double flatSky = smooth ? sky : this.sky[front];
        this.wanted[0] = red / open;
        this.wanted[1] = green / open;
        this.wanted[2] = blue / open;
        return drawn(this.curve, this.wanted, new double[] {glassRed / open, glassGreen / open, glassBlue / open},
                known / open, flatBlock, flatSky, smooth ? 1 - open : 0);
    }

    /**
     * What draws a face or a corner lit by lamps that give it {@code lamps} in each channel, in the game's own light
     * {@code block} and {@code sky}.
     *
     * @param lamps  what the lamps give each channel; worked in, and left as what the corner is to be drawn as
     * @param glass  what each channel of the sky's light keeps, come through what tints it
     * @param known  the level the lamps counted would have by the game's own light: what is over it is from others
     * @param closed the share of the places it looks into that are closed, from 0 to 1
     */
    static long drawn(final LightCurve curve, final double[] lamps, final double[] glass, final double known,
                      final double block, final double sky, final double closed) {
        final double seen = curve.seen(sky);
        // The game looks a corner of the world up half a level below its light.
        final double openAt = Math.max(0, sky - HALF);
        final double lampAt = Math.max(0, block - HALF);
        final double knownAt = Math.max(0, known - HALF);
        double own = 0;
        double all = 0;
        for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
            final double lamp = lamps[channel] * seen;
            // Light the Core knows no lamp of, another mod's, stays as the game draws it.
            final double others = Math.max(0, curve.lamp(channel, lampAt) - curve.lamp(channel, knownAt));
            lamps[channel] = curve.sky(channel, openAt) * glass[channel] + curve.lamp(channel, 0) + others + lamp;
            own = Math.max(own, lamp);
            all = Math.max(all, lamps[channel]);
        }
        final double shade = 1 - (1 - closing(closed)) * (all <= 0 ? 0 : own / all);
        final long lit = curve.lit(lamps, (int) Math.round(openAt * LightCurve.PARTS),
                (int) Math.round(lampAt * LightCurve.PARTS), shade);
        final int up = LightCurve.block(lit);
        return LightCurve.packed(up == 0 ? 0 : Math.min(LightCurve.LEVELS, up + LightCurve.PARTS / 2),
                LightCurve.colour(lit));
    }

    /* Looks at a place, once; whether it is open or closed. */
    private byte look(final int at) {
        if (this.state[at] == 0) {
            final int dx = at / 9 - 1;
            final int dy = at / 3 % 3 - 1;
            final int dz = at % 3 - 1;
            final boolean closed = this.places.closed(dx, dy, dz);
            this.state[at] = closed ? CLOSED : OPEN;
            // A lamp as big as its block is closed and lit: the game takes its light for the corners beside it.
            this.block[at] = (byte) this.places.block(dx, dy, dz);
            this.sky[at] = (byte) this.places.sky(dx, dy, dz);
            if (!closed) {
                this.curve.lamps(this.places.lamps(dx, dy, dz), this.lamps, at * LightCurve.CHANNELS);
                this.known[at] = this.places.known(dx, dy, dz);
                this.glass[at] = this.places.glass(dx, dy, dz);
            }
        }
        return this.state[at];
    }

    private static double closing(final double closed) {
        final double at = Math.clamp(closed, 0.0, 1.0) * QUARTERS;
        final int low = Math.min((int) at, CLOSING.length - 2);
        return CLOSING[low] + (CLOSING[low + 1] - CLOSING[low]) * (at - low);
    }

    /* The place a face that far along one way looks into: the next one from the block's side, its own from within. */
    private static int front(final double along, final int faces) {
        if (faces > 0 && along > 1 - NOTHING) {
            return 1;
        }
        return faces < 0 && along < NOTHING ? -1 : 0;
    }

    private static int index(final int dx, final int dy, final int dz) {
        return (dx + 1) * 9 + (dy + 1) * 3 + dz + 1;
    }

    /* The lower of the two places a point between them is blended from, so the upper is at most 1. */
    private static int low(final double along) {
        return Math.min(0, (int) Math.floor(along));
    }

    /** The places around a block, each coordinate -1, 0 or 1 from it. */
    public interface IPlaces {

        /** Whether no light goes through what stands there, a wall. */
        boolean closed(int dx, int dy, int dz);

        /** The light of the lamps the Core knows, a sum as a {@link LightField} keeps it. */
        long lamps(int dx, int dy, int dz);

        /** The level those lamps have there by the game's own light. */
        float known(int dx, int dy, int dz);

        /** The game's block light there, from 0 to 15. */
        int block(int dx, int dy, int dz);

        /** The game's sky light there, from 0 to 15. */
        int sky(int dx, int dy, int dz);

        /** The colour the sky's light has there, come through what tints it; white for none. */
        int glass(int dx, int dy, int dz);
    }
}
