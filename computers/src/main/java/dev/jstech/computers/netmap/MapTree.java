/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.netmap;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Where the Network Manager's Map puts each thing it draws, in its own units before the view's pan and zoom: as a
 * Hierarchy, a tree from the Mainframe down through what each machine hangs from, the leaves spread evenly and each
 * parent over its children; or as a Floor plan, each machine where it stands in the world seen from above. A group
 * that is closed stands as one thing and hides what is in it; an open one stands with its members under it.
 */
public final class MapTree {

    /** How far apart the tree's leaves stand, and its levels, in the Map's units. */
    public static final double LEAF_GAP = 1.0;
    public static final double LEVEL_GAP = 1.0;
    /* The least scale a fit gives, for a view too small for its own margins. */
    private static final double LEAST_SCALE = 1.0E-3;

    private MapTree() {
    }

    /**
     * The tree's places: the root at the top, each level a row under the last, each leaf a column; a thing whose parent
     * is not on the Map hangs from the root. What a closed group holds is left out.
     */
    public static Map<String, double[]> hierarchy(final Collection<Item> items, final Set<String> open) {
        final Map<String, Item> shown = shown(items, open);
        final Map<String, List<String>> children = new LinkedHashMap<>();
        String root = null;
        for (final Item item : shown.values()) {
            if (item.parent().isEmpty() || !shown.containsKey(item.parent())) {
                if (root == null && item.parent().isEmpty()) {
                    root = item.id();
                    continue;
                }
            }
            children.computeIfAbsent(parentOrRoot(item, shown), k -> new ArrayList<>()).add(item.id());
        }
        final Map<String, double[]> places = new LinkedHashMap<>();
        if (root == null) {
            // With no root, the things stand in one row, as they come.
            int column = 0;
            for (final Item item : shown.values()) {
                places.put(item.id(), new double[] {column++ * LEAF_GAP, 0.0});
            }
            return places;
        }
        // The things hanging from nothing on the Map hang from the root.
        final List<String> loose = children.remove("");
        if (loose != null) {
            children.computeIfAbsent(root, k -> new ArrayList<>()).addAll(loose);
        }
        place(root, 0, children, places, new double[] {0.0});
        return places;
    }

    /** The Floor plan's places: each thing where it stands across and in depth; one with no place beside the root. */
    public static Map<String, double[]> floorPlan(final Collection<Item> items, final Set<String> open) {
        final Map<String, Item> shown = shown(items, open);
        final Map<String, double[]> places = new LinkedHashMap<>();
        double[] root = {0.0, 0.0};
        for (final Item item : shown.values()) {
            if (item.parent().isEmpty() && item.placed()) {
                root = new double[] {item.x(), item.z()};
            }
        }
        int loose = 0;
        for (final Item item : shown.values()) {
            places.put(item.id(), item.placed() ? new double[] {item.x(), item.z()}
                    : new double[] {root[0] + 2 + loose++, root[1] - 2});
        }
        return places;
    }

    /** The box the places fill: lowest x, lowest y, highest x, highest y; all zero when there are none. */
    public static double[] bounds(final Collection<double[]> places) {
        if (places.isEmpty()) {
            return new double[4];
        }
        final double[] box = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (final double[] at : places) {
            box[0] = Math.min(box[0], at[0]);
            box[1] = Math.min(box[1], at[1]);
            box[2] = Math.max(box[2], at[0]);
            box[3] = Math.max(box[3], at[1]);
        }
        return box;
    }

    /**
     * The scale and the offset that fit the places' box into a view {@code width} by {@code height} pixels with
     * {@code margin} pixels round it: pixels a unit, then the offsets across and down.
     */
    public static double[] fit(final Collection<double[]> places, final int width, final int height,
                               final int margin) {
        final double[] box = bounds(places);
        final double spanX = Math.max(1.0, box[2] - box[0]);
        final double spanY = Math.max(1.0, box[3] - box[1]);
        final double scale = Math.min((width - 2.0 * margin) / spanX, (height - 2.0 * margin) / spanY);
        // Below a pixel a unit when the places spread wider than the view, as a minimap's do; never nothing or less.
        final double used = Math.max(LEAST_SCALE, scale);
        return new double[] {used, (width - (box[2] - box[0]) * used) / 2.0 - box[0] * used,
            (height - (box[3] - box[1]) * used) / 2.0 - box[1] * used};
    }

    /* The things the Map shows: everything but what a closed group holds, nested or not. */
    private static Map<String, Item> shown(final Collection<Item> items, final Set<String> open) {
        final Map<String, Item> all = new LinkedHashMap<>();
        for (final Item item : items) {
            all.putIfAbsent(item.id(), item);
        }
        final Map<String, Item> shown = new LinkedHashMap<>();
        for (final Item item : all.values()) {
            if (!insideClosed(item, all, open)) {
                shown.put(item.id(), item);
            }
        }
        return shown;
    }

    private static boolean insideClosed(final Item item, final Map<String, Item> all, final Set<String> open) {
        Item at = all.get(item.parent());
        int steps = 0;
        while (at != null && steps++ < all.size()) {
            if (at.group() && !open.contains(at.id())) {
                return true;
            }
            at = all.get(at.parent());
        }
        return false;
    }

    private static String parentOrRoot(final Item item, final Map<String, Item> shown) {
        return shown.containsKey(item.parent()) ? item.parent() : "";
    }

    /* Places {@code id} and what hangs from it; the next free column is {@code next[0]}. */
    private static double place(final String id, final int depth, final Map<String, List<String>> children,
                                final Map<String, double[]> places, final double[] next) {
        final List<String> under = children.getOrDefault(id, List.of());
        final double x;
        if (under.isEmpty() || places.containsKey(id)) {
            x = next[0];
            next[0] += LEAF_GAP;
        } else {
            places.put(id, new double[] {0.0, depth * LEVEL_GAP});
            double sum = 0.0;
            for (final String child : under) {
                sum += place(child, depth + 1, children, places, next);
            }
            x = sum / under.size();
        }
        places.put(id, new double[] {x, depth * LEVEL_GAP});
        return x;
    }

    /**
     * A thing on the Map.
     *
     * @param id     its id: a node's, a group's or a federated network's
     * @param parent what it hangs from, empty for the root
     * @param group  whether it is a group that opens
     * @param placed whether it has a place in the world
     * @param x      its place across, in blocks
     * @param z      its place in depth
     */
    public record Item(String id, String parent, boolean group, boolean placed, double x, double z) {
    }
}
