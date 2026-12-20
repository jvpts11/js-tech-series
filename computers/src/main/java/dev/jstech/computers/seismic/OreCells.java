/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The ore blocks a survey found, each packed in a number (its place across the area, its height and its kind), and
 * the bodies they make: the blocks of one kind that touch, face, edge or corner, as an ore vein lies. A body tells its
 * centre, how deep it lies, how far it spans and how many blocks it holds.
 *
 * <p>Pure: no part of the game.
 */
public final class OreCells {

    /** The lowest height a survey reaches, the bottom of the world; heights are kept counted up from it. */
    public static final int BOTTOM = -64;
    private static final int SIDE_BITS = 9;
    private static final int HEIGHT_BITS = 10;
    private static final int KIND_BITS = 8;
    private static final long SIDE_MASK = (1L << SIDE_BITS) - 1;
    private static final long HEIGHT_MASK = (1L << HEIGHT_BITS) - 1;
    private static final long KIND_MASK = (1L << KIND_BITS) - 1;

    private OreCells() {
    }

    /** An ore block {@code dx}, {@code dz} into the area at height {@code y}, of the survey's kind {@code kind}. */
    public static long pack(final int dx, final int dz, final int y, final int kind) {
        return (dx & SIDE_MASK) | (dz & SIDE_MASK) << SIDE_BITS | ((y - BOTTOM) & HEIGHT_MASK) << (2 * SIDE_BITS)
                | (kind & KIND_MASK) << (2 * SIDE_BITS + HEIGHT_BITS);
    }

    public static int dx(final long cell) {
        return (int) (cell & SIDE_MASK);
    }

    public static int dz(final long cell) {
        return (int) (cell >>> SIDE_BITS & SIDE_MASK);
    }

    public static int y(final long cell) {
        return (int) (cell >>> (2 * SIDE_BITS) & HEIGHT_MASK) + BOTTOM;
    }

    public static int kind(final long cell) {
        return (int) (cell >>> (2 * SIDE_BITS + HEIGHT_BITS) & KIND_MASK);
    }

    /** The bodies {@code cells} make, the deepest first. */
    public static List<Body> bodies(final List<Long> cells) {
        final Map<Long, Long> byPlace = new HashMap<>();
        for (final long cell : cells) {
            byPlace.put(place(cell), cell);
        }
        final Set<Long> seen = new HashSet<>();
        final List<Body> bodies = new ArrayList<>();
        for (final long start : cells) {
            if (!seen.add(place(start))) {
                continue;
            }
            final int kind = kind(start);
            long sx = 0;
            long sy = 0;
            long sz = 0;
            int count = 0;
            int lowX = Integer.MAX_VALUE;
            int highX = Integer.MIN_VALUE;
            int lowY = Integer.MAX_VALUE;
            int highY = Integer.MIN_VALUE;
            int lowZ = Integer.MAX_VALUE;
            int highZ = Integer.MIN_VALUE;
            final ArrayDeque<Long> open = new ArrayDeque<>();
            open.add(start);
            while (!open.isEmpty()) {
                final long cell = open.poll();
                final int x = dx(cell);
                final int y = y(cell);
                final int z = dz(cell);
                sx += x;
                sy += y;
                sz += z;
                count++;
                lowX = Math.min(lowX, x);
                highX = Math.max(highX, x);
                lowY = Math.min(lowY, y);
                highY = Math.max(highY, y);
                lowZ = Math.min(lowZ, z);
                highZ = Math.max(highZ, z);
                for (int ox = -1; ox <= 1; ox++) {
                    for (int oy = -1; oy <= 1; oy++) {
                        for (int oz = -1; oz <= 1; oz++) {
                            if (x + ox < 0 || z + oz < 0 || y + oy < BOTTOM) {
                                continue;
                            }
                            final long near = place(pack(x + ox, z + oz, y + oy, 0));
                            final Long other = byPlace.get(near);
                            if (other != null && kind(other) == kind && seen.add(near)) {
                                open.add(other);
                            }
                        }
                    }
                }
            }
            bodies.add(new Body(kind, (int) Math.round((double) sx / count), (int) Math.round((double) sy / count),
                    (int) Math.round((double) sz / count), lowY, highY, highX - lowX + 1, highZ - lowZ + 1, count));
        }
        bodies.sort((a, b) -> Integer.compare(a.lowY(), b.lowY()));
        return List.copyOf(bodies);
    }

    /* A cell's place, its kind left out. */
    private static long place(final long cell) {
        return cell & ~(KIND_MASK << (2 * SIDE_BITS + HEIGHT_BITS));
    }

    /**
     * A body of ore: its kind, its centre in the area ({@code x}, {@code z} into it, {@code y} its height), the
     * heights it spans, how wide and deep it lies, and how many blocks it holds.
     */
    public record Body(int kind, int x, int y, int z, int lowY, int highY, int spanX, int spanZ, int blocks) {
    }
}
