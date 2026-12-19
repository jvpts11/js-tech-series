/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

/**
 * What the network's index weighs in memory (computers/docs/design/databases.md): a row for each kind of item on each
 * server (10,000 diamonds on one server are one row), and the player's tables' rows by their bytes. A frame lends its
 * index a quarter of its own memory and the whole of its Memory Expansion Modules'; when the index needs more, the
 * part that does not fit lies on disk and the Operations slow toward the disk's pace, and nothing breaks. Subframes
 * add their memory and split the index among the frames by kind of item, an Operation whose kind lies in another
 * frame's part paying a hop over the data cable.
 *
 * <p>Pure: no part of the game.
 */
public final class IndexWeight {

    /** What a row of the index weighs: a kind of item on a server, its key, its count and where it lies. */
    public static final long ITEM_ROW_BYTES = 128L;
    /** The memory one item of buffer is: 4 MB, as one item of data. */
    public static final long BYTES_PER_ITEM = 4L * 1024L * 1024L;
    /** The share of a frame's own memory its index may hold; a Memory Expansion Module's is all the index's. */
    public static final double FRAME_SHARE = 0.25;
    /* The cable throughputs, in items a tick, a hop is quicker over. */
    private static final long FAST_CABLE = 1_000L;
    private static final long MEDIUM_CABLE = 100L;
    private static final int FAST_HOP = 1;
    private static final int MEDIUM_HOP = 2;
    /** The hop over the slowest cables, an access line's: what a network's map warns of. */
    public static final int SLOW_HOP = 4;
    private static final int LETTERS = 26;

    private IndexWeight() {
    }

    /** What the index needs, in bytes: {@code itemRows} rows of items, and the player's rows' {@code rowBytes}. */
    public static long neededBytes(final long itemRows, final long rowBytes) {
        return Math.max(0L, itemRows) * ITEM_ROW_BYTES + Math.max(0L, rowBytes);
    }

    /** What a frame holds of the index, in bytes: a share of its {@code ramItems}, all its {@code moduleItems}. */
    public static long frameBytes(final long ramItems, final long moduleItems) {
        return Math.round(Math.max(0L, ramItems) * BYTES_PER_ITEM * FRAME_SHARE)
                + Math.max(0L, moduleItems) * BYTES_PER_ITEM;
    }

    /**
     * The pace the Operations keep, from 1 down: 1 while the index fits in {@code capacity}; else the part in memory
     * at full pace and the rest at {@code diskSpeed}, the disk's share of it.
     */
    public static double pace(final long needed, final long capacity, final double diskSpeed) {
        if (needed <= capacity || needed <= 0L) {
            return 1.0;
        }
        final double inMemory = Math.max(0L, capacity) / (double) needed;
        return inMemory + (1.0 - inMemory) * Math.max(0.0, Math.min(1.0, diskSpeed));
    }

    /**
     * The frame whose part of the index holds a kind of item, by its name ({@code diamond}): the kinds split from a to
     * z, each frame a run of letters as large as its {@code weights} (the memory it lends), the orchestrating
     * Mainframe's first.
     */
    public static int partOf(final String name, final long[] weights) {
        if (weights.length <= 1) {
            return 0;
        }
        final int letter = letterOf(name);
        for (int part = 0; part < weights.length; part++) {
            if (letter <= lastLetter(part, weights)) {
                return part;
            }
        }
        return weights.length - 1;
    }

    /** The first letter of the kinds in {@code part}, 0 for a and 25 for z. */
    public static int firstLetter(final int part, final long[] weights) {
        return part <= 0 ? 0 : Math.min(LETTERS - 1, lastLetter(part - 1, weights) + 1);
    }

    /** The last letter of the kinds in {@code part}, 0 for a and 25 for z; the last part ends at z. */
    public static int lastLetter(final int part, final long[] weights) {
        long total = 0L;
        for (final long weight : weights) {
            total += Math.max(0L, weight);
        }
        if (total <= 0L || part >= weights.length - 1) {
            return LETTERS - 1;
        }
        long upTo = 0L;
        for (int i = 0; i <= part; i++) {
            upTo += Math.max(0L, weights[i]);
        }
        return (int) Math.max(0L, Math.min(LETTERS - 1, Math.round(upTo * LETTERS / (double) total) - 1));
    }

    /* A kind's letter by its name: a to z as 0 to 25, anything else with a. */
    private static int letterOf(final String name) {
        final char first = name.isEmpty() ? 'a' : Character.toLowerCase(name.charAt(0));
        return first >= 'a' && first <= 'z' ? first - 'a' : 0;
    }

    /** The ticks a hop to another frame costs over a cable carrying {@code throughput} items a tick. */
    public static int hopTicks(final long throughput) {
        if (throughput >= FAST_CABLE) {
            return FAST_HOP;
        }
        return throughput >= MEDIUM_CABLE ? MEDIUM_HOP : SLOW_HOP;
    }
}
