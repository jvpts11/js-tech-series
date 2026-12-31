/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the boxes of a plan stand: the top one over what it needs, each row under the last, a box in the middle of
 * the ones under it, and no two on one another.
 */
public final class PlanBoxes {

    /** How wide a box is, how tall, and the room left between two and between two rows. */
    public static final int WIDTH = 83;
    public static final int HEIGHT = 39;
    public static final int APART = 6;
    public static final int ROWS_APART = 30;

    private PlanBoxes() {
    }

    /** A box's place, from the drawing's corner. */
    public record Box(int x, int y) {
    }

    /**
     * The boxes of a tree, in the order of {@code parents}: for each, the place in the list of the one above it, or -1
     * for one at the top. A box always comes after the one above it.
     */
    public static List<Box> of(final List<Integer> parents) {
        final int n = parents.size();
        final List<List<Integer>> under = new ArrayList<>();
        final int[] depth = new int[n];
        final List<Integer> tops = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            under.add(new ArrayList<>());
            final int parent = parents.get(i);
            if (parent < 0 || parent >= i) {
                tops.add(i);
            } else {
                under.get(parent).add(i);
                depth[i] = depth[parent] + 1;
            }
        }
        final int[] left = new int[n];
        // How far the boxes of each row already reach, so a tree's branch is moved aside rather than laid on another.
        final int[] reach = new int[n + 1];
        for (final int top : tops) {
            place(top, under, depth, left, reach);
        }
        final List<Box> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            out.add(new Box(left[i], depth[i] * (HEIGHT + ROWS_APART)));
        }
        return List.copyOf(out);
    }

    /** How wide and how tall the whole drawing is. */
    public static int[] size(final List<Box> boxes) {
        int w = 0;
        int h = 0;
        for (final Box box : boxes) {
            w = Math.max(w, box.x() + WIDTH);
            h = Math.max(h, box.y() + HEIGHT);
        }
        return new int[] {w, h};
    }

    private static void place(final int at, final List<List<Integer>> under, final int[] depth, final int[] left,
                              final int[] reach) {
        for (final int child : under.get(at)) {
            place(child, under, depth, left, reach);
        }
        final List<Integer> children = under.get(at);
        final int wanted = children.isEmpty() ? reach[depth[at]]
                : (left[children.getFirst()] + left[children.getLast()]) / 2;
        final int x = Math.max(wanted, reach[depth[at]]);
        if (x > wanted) {
            children.forEach(child -> move(child, x - wanted, under, depth, left, reach));
        }
        left[at] = x;
        reach[depth[at]] = x + WIDTH + APART;
    }

    private static void move(final int at, final int by, final List<List<Integer>> under, final int[] depth,
                             final int[] left, final int[] reach) {
        left[at] += by;
        reach[depth[at]] = Math.max(reach[depth[at]], left[at] + WIDTH + APART);
        under.get(at).forEach(child -> move(child, by, under, depth, left, reach));
    }
}
