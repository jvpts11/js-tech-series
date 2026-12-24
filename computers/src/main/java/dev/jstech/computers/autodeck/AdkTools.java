/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * AutodeckCAD's drawing tools, each one action Undo takes back whole: a block, a box filled whole or hollow, a wall
 * from one point to another a number of blocks tall, and, on a set of picked cells, Erase, Move, Copy, Mirror and
 * Rotate. Each says how many cells it changed, and what a tool would put outside the drawing's box is left out.
 */
public final class AdkTools {

    /* The longest line walked cell by cell, many times across a drawing; past it only its cells in the box are. */
    private static final int LONGEST_WALK = 4_096;

    private AdkTools() {
    }

    /** One block in one cell. */
    public static int block(final AdkDrawing drawing, final int x, final int y, final int z, final String block) {
        drawing.begin();
        final int changed = drawing.put(x, y, z, block) ? 1 : 0;
        drawing.end();
        return changed;
    }

    /** The box between two corners filled with {@code block}; with {@code hollow}, only its outer shell. */
    public static int fill(final AdkDrawing drawing, final int[] a, final int[] b, final String block,
                           final boolean hollow) {
        final int[] lo = {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2])};
        final int[] hi = {Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2])};
        int changed = 0;
        drawing.begin();
        for (int x = first(lo[0]); x <= last(hi[0]); x++) {
            for (int y = first(lo[1]); y <= last(hi[1]); y++) {
                for (int z = first(lo[2]); z <= last(hi[2]); z++) {
                    final boolean shell = x == lo[0] || x == hi[0] || y == lo[1] || y == hi[1] || z == lo[2]
                            || z == hi[2];
                    if ((!hollow || shell) && drawing.put(x, y, z, block)) {
                        changed++;
                    }
                }
            }
        }
        drawing.end();
        return changed;
    }

    /**
     * A wall from {@code (x0, z0)} to {@code (x1, z1)} along the cells a straight line between them crosses, standing
     * on height {@code y}, {@code tall} blocks tall.
     */
    public static int wall(final AdkDrawing drawing, final int x0, final int z0, final int x1, final int z1,
                           final int y, final int tall, final String block) {
        // No taller than the drawing is, however many blocks were typed.
        final int layers = Math.min(Math.max(1, tall), AdkDrawing.SIDE);
        int changed = 0;
        drawing.begin();
        for (final int[] at : line(x0, z0, x1, z1)) {
            for (int up = 0; up < layers; up++) {
                if (drawing.put(at[0], y + up, at[1], block)) {
                    changed++;
                }
            }
        }
        drawing.end();
        return changed;
    }

    /** The box between two corners emptied. */
    public static int eraseBox(final AdkDrawing drawing, final int[] a, final int[] b) {
        int changed = 0;
        drawing.begin();
        for (int x = first(Math.min(a[0], b[0])); x <= last(Math.max(a[0], b[0])); x++) {
            for (int y = first(Math.min(a[1], b[1])); y <= last(Math.max(a[1], b[1])); y++) {
                for (int z = first(Math.min(a[2], b[2])); z <= last(Math.max(a[2], b[2])); z++) {
                    if (drawing.erase(x, y, z)) {
                        changed++;
                    }
                }
            }
        }
        drawing.end();
        return changed;
    }

    /** The picked cells emptied. */
    public static int erase(final AdkDrawing drawing, final Collection<Integer> picked) {
        int changed = 0;
        drawing.begin();
        for (final int key : picked) {
            if (drawing.erase(AdkDrawing.xOf(key), AdkDrawing.yOf(key), AdkDrawing.zOf(key))) {
                changed++;
            }
        }
        drawing.end();
        return changed;
    }

    /**
     * The picked cells moved, or copied when {@code keep}, by {@code (dx, dy, dz)}; the cells they land in are what is
     * picked after, given back by key.
     */
    public static Set<Integer> shift(final AdkDrawing drawing, final Collection<Integer> picked, final int dx,
                                     final int dy, final int dz, final boolean keep) {
        return transform(drawing, picked, keep, (x, y, z) -> new int[] {x + dx, y + dy, z + dz});
    }

    /** The picked cells mirrored across their own middle, along x when {@code acrossX}, else along z. */
    public static Set<Integer> mirror(final AdkDrawing drawing, final Collection<Integer> picked,
                                      final boolean acrossX) {
        final int[] box = boxOf(picked);
        return transform(drawing, picked, false, (x, y, z) -> acrossX ? new int[] {box[0] + box[3] - x, y, z}
                : new int[] {x, y, box[2] + box[5] - z});
    }

    /** The picked cells turned a number of quarter turns about the upright through their own low corner. */
    public static Set<Integer> rotate(final AdkDrawing drawing, final Collection<Integer> picked,
                                      final int quarters) {
        final int[] box = boxOf(picked);
        final int turns = Math.floorMod(quarters, 4);
        final int width = box[3] - box[0];
        final int depth = box[5] - box[2];
        return transform(drawing, picked, false, (x, y, z) -> {
            final int u = x - box[0];
            final int v = z - box[2];
            return switch (turns) {
                case 1 -> new int[] {box[0] + depth - v, y, box[2] + u};
                case 2 -> new int[] {box[0] + width - u, y, box[2] + depth - v};
                case 3 -> new int[] {box[0] + v, y, box[2] + width - u};
                default -> new int[] {x, y, z};
            };
        });
    }

    /**
     * The cells a straight line from one cell to another crosses, both ends included, in x and z. An end can be typed
     * millions of cells away, so of a line that long only the cells it crosses in the drawing's box are worked out.
     */
    public static List<int[]> line(final int x0, final int z0, final int x1, final int z1) {
        return Math.max(Math.abs((long) x1 - x0), Math.abs((long) z1 - z0)) > LONGEST_WALK
                ? crossing(x0, z0, x1, z1) : walked(x0, z0, x1, z1);
    }

    /* The first cell of the drawing's box at or after {@code from}, and the last at or before {@code to}. */
    private static int first(final int from) {
        return Math.max(0, from);
    }

    private static int last(final int to) {
        return Math.min(AdkDrawing.SIDE - 1, to);
    }

    /* Where a line too long to walk crosses the box, a cell for each row of the box along the way it runs most. */
    private static List<int[]> crossing(final int x0, final int z0, final int x1, final int z1) {
        final List<int[]> cells = new ArrayList<>();
        final double dx = (double) x1 - x0;
        final double dz = (double) z1 - z0;
        final boolean alongX = Math.abs(dx) >= Math.abs(dz);
        for (int at = 0; at < AdkDrawing.SIDE; at++) {
            // How far along the line that row is, from 0 at its start to 1 at its end.
            final double along = alongX ? ((double) at - x0) / dx : ((double) at - z0) / dz;
            final long across = Math.round(alongX ? z0 + along * dz : x0 + along * dx);
            if (along >= 0.0 && along <= 1.0 && across >= 0L && across < AdkDrawing.SIDE) {
                cells.add(alongX ? new int[] {at, (int) across} : new int[] {(int) across, at});
            }
        }
        return cells;
    }

    /* Every cell of a line, one step at a time. */
    private static List<int[]> walked(final int x0, final int z0, final int x1, final int z1) {
        final List<int[]> cells = new ArrayList<>();
        final int dx = Math.abs(x1 - x0);
        final int dz = -Math.abs(z1 - z0);
        final int sx = x0 < x1 ? 1 : -1;
        final int sz = z0 < z1 ? 1 : -1;
        int error = dx + dz;
        int x = x0;
        int z = z0;
        while (true) {
            cells.add(new int[] {x, z});
            if (x == x1 && z == z1) {
                return cells;
            }
            final int twice = 2 * error;
            if (twice >= dz) {
                error += dz;
                x += sx;
            }
            if (twice <= dx) {
                error += dx;
                z += sz;
            }
        }
    }

    /*
     * Moves the picked cells' blocks to where {@code to} sends each, keeping the old ones when {@code keep}; all of
     * them or none: a block that would land outside the drawing space, or a copy the drawing has no room for, leaves
     * the drawing as it was and lands nothing.
     */
    private static Set<Integer> transform(final AdkDrawing drawing, final Collection<Integer> picked,
                                          final boolean keep, final IPlace to) {
        final List<int[]> moved = new ArrayList<>();
        final List<String> what = new ArrayList<>();
        final Map<Integer, Integer> cells = drawing.cells();
        final Set<Integer> targets = new LinkedHashSet<>();
        for (final int key : picked) {
            final Integer kind = cells.get(key);
            if (kind == null) {
                continue;
            }
            final int[] at = to.place(AdkDrawing.xOf(key), AdkDrawing.yOf(key), AdkDrawing.zOf(key));
            if (!AdkDrawing.inside(at[0], at[1], at[2])) {
                return Set.of();
            }
            moved.add(at);
            what.add(drawing.blocks().get(kind));
            targets.add(AdkDrawing.key(at[0], at[1], at[2]));
        }
        if (keep) {
            int added = 0;
            for (final int target : targets) {
                added += cells.containsKey(target) ? 0 : 1;
            }
            if (drawing.count() + added > AdkDrawing.MOST_BLOCKS) {
                return Set.of();
            }
        }
        final Set<Integer> landed = new LinkedHashSet<>();
        drawing.begin();
        if (!keep) {
            for (final int key : picked) {
                drawing.erase(AdkDrawing.xOf(key), AdkDrawing.yOf(key), AdkDrawing.zOf(key));
            }
        }
        for (int i = 0; i < moved.size(); i++) {
            final int[] at = moved.get(i);
            if (drawing.put(at[0], at[1], at[2], what.get(i))) {
                landed.add(AdkDrawing.key(at[0], at[1], at[2]));
            }
        }
        drawing.end();
        return landed;
    }

    /* The box the picked cells fill: low corner then high. */
    private static int[] boxOf(final Collection<Integer> picked) {
        final int[] box = {AdkDrawing.SIDE, AdkDrawing.SIDE, AdkDrawing.SIDE, 0, 0, 0};
        for (final int key : picked) {
            final int[] at = {AdkDrawing.xOf(key), AdkDrawing.yOf(key), AdkDrawing.zOf(key)};
            for (int axis = 0; axis < 3; axis++) {
                box[axis] = Math.min(box[axis], at[axis]);
                box[axis + 3] = Math.max(box[axis + 3], at[axis]);
            }
        }
        return box;
    }

    /* Where a cell's block goes. */
    @FunctionalInterface
    private interface IPlace {

        int[] place(int x, int y, int z);
    }
}
