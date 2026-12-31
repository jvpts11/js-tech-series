/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import java.util.Arrays;
import org.jetbrains.annotations.Nullable;

/**
 * The light of one source spread through the places around it: from a place to each beside it, through what lets it by,
 * never through a wall, round corners by the way it can go; and its colour taken from every block it passes that tints
 * it, as stained glass does, so light through a red pane is red on the far side and white on the near.
 *
 * <p>Each place holds how long the light's way there is, and by it two things: the level the game's own light would have
 * there, one less each place it goes into ({@link #level}), and the share of the source's light the Core's gives it
 * ({@link #share}), which falls in a circle about the source ({@link LightFall}). Where the way is longer than the
 * straight one, round a wall, the light falls by as much more. Pure; colours are {@code 0xRRGGBB}.
 */
public final class LightFlood {

    private final int x;
    private final int y;
    private final int z;
    private final int level;
    private final int colour;
    private final int reach;
    private final int side;
    /* How long the way to each place is, and one more; 0 where the light does not get. */
    private final byte[] ways;
    /* The share of the light each place gets, its square root in 255ths, so a faint one is told as finely. */
    private final byte[] shares;
    @Nullable
    private final int[] colours;
    private final boolean tinted;

    /** The most a block dims light: a wall's, which none goes through. */
    public static final int OPAQUE = LightMath.BRIGHTEST;

    /** How many shares a place's is told in. */
    static final int SHARES = 256;

    private static final int[][] STEPS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
    /* A place straight across a corner of a cube is this much farther by steps than straight. */
    private static final double BY_STEPS = Math.sqrt(3);
    private static final ThreadLocal<int[]> SCRATCH = ThreadLocal.withInitial(() -> new int[0]);

    private LightFlood(final int x, final int y, final int z, final int level, final int colour, final int reach,
                       final byte[] ways, final byte[] shares, @Nullable final int[] colours, final boolean tinted) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.level = level;
        this.colour = colour;
        this.reach = reach;
        this.side = 2 * reach + 1;
        this.ways = ways;
        this.shares = shares;
        this.colours = colours;
        this.tinted = tinted;
    }

    /** The light of a source of {@code level} and {@code colour} at {@code x, y, z}, spread through {@code passage}. */
    public static LightFlood spread(final int x, final int y, final int z, final int level, final int colour,
                                    final IPassage passage) {
        final int strength = Math.clamp(level, 0, LightMath.BRIGHTEST);
        final int reach = Math.max(0, strength - 1);
        final int side = 2 * reach + 1;
        final byte[] ways = new byte[side * side * side];
        final int[] colours = scratch(ways.length);
        final double far = LightFall.reach(strength);
        final double farSquare = far * far;
        // Places the game's light gives up on are gone on to while they are within the circle the Core's falls in.
        final int longest = strength == 0 ? 0 : Math.max(strength - 1, (int) Math.ceil(far * BY_STEPS));
        // A bucket of places for each length of way, the nearest worked out first, so each keeps its shortest.
        final int[][] buckets = new int[longest + 1][];
        final int[] counts = new int[longest + 1];
        final int origin = cell(reach, reach, reach, side);
        boolean tinted = false;
        if (strength > 0) {
            ways[origin] = 1;
            colours[origin] = colour;
            push(buckets, counts, 0, origin);
        }
        for (int way = 0; way < longest; way++) {
            for (int i = 0; i < counts[way]; i++) {
                final int at = buckets[way][i];
                if (ways[at] != way + 1) {
                    continue;
                }
                final int cx = at / (side * side);
                final int cy = at / side % side;
                final int cz = at % side;
                for (final int[] step : STEPS) {
                    final int nx = cx + step[0];
                    final int ny = cy + step[1];
                    final int nz = cz + step[2];
                    if (nx < 0 || ny < 0 || nz < 0 || nx >= side || ny >= side || nz >= side) {
                        continue;
                    }
                    final int there = cell(nx, ny, nz, side);
                    if (ways[there] != 0 && ways[there] <= way + 2) {
                        continue;
                    }
                    final int wx = x + nx - reach;
                    final int wy = y + ny - reach;
                    final int wz = z + nz - reach;
                    final int dims = passage.dims(wx, wy, wz);
                    if (dims >= OPAQUE) {
                        continue;
                    }
                    final int next = way + Math.max(1, dims);
                    if (next > longest || next >= strength
                            && square(nx - reach, ny - reach, nz - reach) >= farSquare
                            || ways[there] != 0 && ways[there] <= next + 1) {
                        continue;
                    }
                    final int tint = passage.tint(wx, wy, wz);
                    ways[there] = (byte) (next + 1);
                    colours[there] = tint == LightMath.WHITE ? colours[at] : LightMath.multiply(colours[at], tint);
                    tinted |= colours[there] != colour;
                    push(buckets, counts, next, there);
                }
            }
        }
        // Light that kept its colour all the way keeps no colours of its own: each place is lit in the source's.
        return new LightFlood(x, y, z, strength, colour, reach, ways, shares(ways, reach, strength),
                tinted ? litColours(colours, ways) : null, tinted);
    }

    /** The level the game's own light would have at {@code x, y, z}, 0 where it does not reach. */
    public int level(final int px, final int py, final int pz) {
        final int at = index(px, py, pz);
        return at < 0 ? 0 : levelAt(at);
    }

    /** The share of the source's light the place {@code x, y, z} gets, from 0 to 1. */
    public double share(final int px, final int py, final int pz) {
        final int at = index(px, py, pz);
        return at < 0 ? 0 : shareOf(shareAt(at));
    }

    /** The colour the place {@code x, y, z} is lit in; the source's own where the light does not reach. */
    public int colour(final int px, final int py, final int pz) {
        final int at = index(px, py, pz);
        return at < 0 || this.colours == null || this.ways[at] == 0 ? this.colour : this.colours[at];
    }

    /** Whether any place is lit in another colour than the source's, the light having passed a block that tints. */
    public boolean tinted() {
        return this.tinted;
    }

    /** How far the light can go from its source along each axis. */
    public int reach() {
        return this.reach;
    }

    /** The level of the source. */
    public int level() {
        return this.level;
    }

    int x() {
        return this.x;
    }

    int y() {
        return this.y;
    }

    int z() {
        return this.z;
    }

    /* Where the place that far from the source is kept, for one within its reach. */
    int at(final int dx, final int dy, final int dz) {
        return cell(dx + this.reach, dy + this.reach, dz + this.reach, this.side);
    }

    int levelAt(final int at) {
        return this.ways[at] == 0 ? 0 : Math.max(0, this.level - this.ways[at] + 1);
    }

    /* The share the place gets, one of SHARES. */
    int shareAt(final int at) {
        return this.shares[at] & 0xFF;
    }

    int colourAt(final int at) {
        return this.colours == null ? this.colour : this.colours[at];
    }

    /* What one of SHARES is worth. */
    static double shareOf(final int told) {
        final double root = (double) told / (SHARES - 1);
        return root * root;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof LightFlood that && this.x == that.x && this.y == that.y && this.z == that.z
                && this.level == that.level && this.colour == that.colour && Arrays.equals(this.ways, that.ways)
                && Arrays.equals(this.colours, that.colours);
    }

    @Override
    public int hashCode() {
        return ((this.x * 31 + this.y) * 31 + this.z) * 31 + Arrays.hashCode(this.ways);
    }

    private int index(final int px, final int py, final int pz) {
        final int dx = px - this.x + this.reach;
        final int dy = py - this.y + this.reach;
        final int dz = pz - this.z + this.reach;
        if (dx < 0 || dy < 0 || dz < 0 || dx >= this.side || dy >= this.side || dz >= this.side) {
            return -1;
        }
        return cell(dx, dy, dz, this.side);
    }

    /*
     * The share each place gets: by the straight way to it, longer by as much as the light's way there is longer than
     * the shortest by steps, so in the open the light falls in a circle and round a wall it falls sooner.
     */
    private static byte[] shares(final byte[] ways, final int reach, final int level) {
        final int side = 2 * reach + 1;
        final byte[] out = new byte[ways.length];
        for (int at = 0; at < ways.length; at++) {
            if (ways[at] == 0) {
                continue;
            }
            final int dx = at / (side * side) - reach;
            final int dy = at / side % side - reach;
            final int dz = at % side - reach;
            final int steps = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
            final double straight = Math.sqrt(square(dx, dy, dz));
            final double way = steps == 0 ? 0 : straight * Math.max(1.0, (double) (ways[at] - 1) / steps);
            out[at] = (byte) Math.round(Math.sqrt(LightFall.at(way, level)) * (SHARES - 1));
        }
        return out;
    }

    /*
     * The colours of the places lit, none where it does not reach: the array the flood ran in is used again and again,
     * and a place dark now may hold the colour of another flood's.
     */
    private static int[] litColours(final int[] colours, final byte[] ways) {
        final int[] out = new int[ways.length];
        for (int i = 0; i < ways.length; i++) {
            out[i] = ways[i] == 0 ? 0 : colours[i];
        }
        return out;
    }

    /* The colours a spread works in, kept for the next one on its thread: a spread reads only the places it lit. */
    private static int[] scratch(final int size) {
        int[] colours = SCRATCH.get();
        if (colours.length < size) {
            colours = new int[size];
            SCRATCH.set(colours);
        }
        return colours;
    }

    private static double square(final int dx, final int dy, final int dz) {
        return dx * dx + dy * dy + dz * dz;
    }

    private static int cell(final int dx, final int dy, final int dz, final int side) {
        return (dx * side + dy) * side + dz;
    }

    private static void push(final int[][] buckets, final int[] counts, final int way, final int cell) {
        if (buckets[way] == null) {
            buckets[way] = new int[64];
        } else if (counts[way] == buckets[way].length) {
            buckets[way] = Arrays.copyOf(buckets[way], counts[way] * 2);
        }
        buckets[way][counts[way]++] = cell;
    }

    /** What a block does to light going into it. */
    public interface IPassage {

        /** How much the block at a place dims light going into it: 0 for air or glass, {@link #OPAQUE} for a wall. */
        int dims(int x, int y, int z);

        /** The colour the block at a place gives light passing through it; white for none. */
        int tint(int x, int y, int z);
    }
}
