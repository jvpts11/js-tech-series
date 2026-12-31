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
 * Where the cards of the Network Manager's Map stand: in rows, half of them over the Mainframe and half under it, each
 * row as full as its width lets it and its cards spread evenly, so none ever covers another; and the way of the cable
 * from the Mainframe to each. Pure.
 */
public final class NetMapCards {

    /** The least room between two cards of a row. */
    public static final int GAP = 8;
    /** The room between two rows, and between the rows and the middle, where the cables turn. */
    public static final int BETWEEN = 24;
    /** The room kept at each side for the cables of the rows further off, when there are any. */
    public static final int LANES = 20;

    /* How far from the middle the cables turn: a further row's nearest to it, then the nearest row's by turns. */
    private static final int FAR_TURN = 4;
    private static final int TURN = 9;
    private static final int TURN_STEP = 5;
    /* How far past the nearer rows' cards the cables of the next row go by, and how much further each row's after. */
    private static final int LANE = 6;
    private static final int LANE_STEP = 5;

    private NetMapCards() {
    }

    /**
     * Lays out cards of those sizes, each a width and a height, in {@code width} pixels round a middle {@code core}
     * pixels tall. A card wider than all that room has a row of its own.
     */
    public static Placed place(final List<int[]> sizes, final int width, final int core) {
        final List<List<Integer>> close = rows(sizes, width);
        // One row over the middle and one under it reach it straight; any more need room at the sides to go by.
        final int aside = close.size() > 2 ? LANES : 0;
        final List<List<Integer>> rows = aside == 0 ? close : rows(sizes, width - 2 * aside);
        final int above = (rows.size() + 1) / 2;
        final int[][] at = new int[sizes.size()][];
        int y = 0;
        int coreY = 0;
        for (int r = 0; r < rows.size(); r++) {
            if (r == above) {
                coreY = y;
                y += core + BETWEEN;
            }
            final List<Integer> row = rows.get(r);
            int used = 0;
            int tall = 0;
            for (final int card : row) {
                used += sizes.get(card)[0];
                tall = Math.max(tall, sizes.get(card)[1]);
            }
            final int room = width - 2 * aside;
            final double gap = Math.max(GAP, (room - used) / (row.size() + 1.0));
            double x = aside + (row.size() == 1 ? (room - used) / 2.0 : gap);
            for (final int card : row) {
                // Over the middle a row stands on its foot, so the cables under it are all as long.
                at[card] = new int[] {(int) Math.round(x), r < above ? y + tall - sizes.get(card)[1] : y};
                x += sizes.get(card)[0] + gap;
            }
            y += tall + BETWEEN;
        }
        if (rows.size() <= above) {
            coreY = y;
            y += core + BETWEEN;
        }
        return new Placed(List.of(at), runs(sizes, rows, at, above, new int[] {width / 2, coreY, core}), coreY,
                Math.max(core, y - BETWEEN));
    }

    /*
     * The way of each card's cable, from the middle to the card's edge that faces it. The row next to the middle is
     * reached straight. A row further off is reached round the side of every row nearer than it, so its cable never
     * runs behind another card, which read as that card being what it was plugged into.
     */
    private static List<int[][]> runs(final List<int[]> sizes, final List<List<Integer>> rows, final int[][] at,
                                      final int above, final int[] middle) {
        final int[][][] out = new int[sizes.size()][][];
        for (int r = 0; r < rows.size(); r++) {
            final boolean over = r < above;
            final int depth = over ? above - 1 - r : r - above;
            // Away from the middle is up over it and down under it.
            final int away = over ? -1 : 1;
            final int from = over ? middle[1] : middle[1] + middle[2];
            int least = Integer.MAX_VALUE;
            int most = Integer.MIN_VALUE;
            for (int nearer = 1; nearer <= depth; nearer++) {
                for (final int card : rows.get(r - away * nearer)) {
                    least = Math.min(least, at[card][0]);
                    most = Math.max(most, at[card][0] + sizes.get(card)[0]);
                }
            }
            for (final int card : rows.get(r)) {
                final int mid = at[card][0] + sizes.get(card)[0] / 2;
                final int edge = over ? at[card][1] + sizes.get(card)[1] : at[card][1];
                final int turn = TURN + TURN_STEP * (card % 2);
                if (depth == 0) {
                    out[card] = new int[][] {{middle[0], from}, {middle[0], from + away * turn},
                            {mid, from + away * turn}, {mid, edge}};
                    continue;
                }
                final int past = LANE + LANE_STEP * (depth - 1);
                final int lane = mid <= middle[0] ? least - past : most + past;
                out[card] = new int[][] {{middle[0], from}, {middle[0], from + away * FAR_TURN},
                        {lane, from + away * FAR_TURN}, {lane, edge - away * turn}, {mid, edge - away * turn},
                        {mid, edge}};
            }
        }
        return List.of(out);
    }

    /* The cards in as few rows as they fit in, in the order they came. */
    private static List<List<Integer>> rows(final List<int[]> sizes, final int width) {
        final List<List<Integer>> rows = new ArrayList<>();
        int used = 0;
        for (int i = 0; i < sizes.size(); i++) {
            final int wide = sizes.get(i)[0];
            if (rows.isEmpty() || used + GAP + wide + GAP > width) {
                rows.add(new ArrayList<>());
                used = GAP;
            }
            rows.getLast().add(i);
            used += wide + GAP;
        }
        return rows;
    }

    /**
     * Where everything stands.
     *
     * @param at     each card's left and top, in the order they were given
     * @param runs   the turns of each card's cable, from the middle to the card
     * @param coreY  the top of the middle
     * @param height how tall it all is
     */
    public record Placed(List<int[]> at, List<int[][]> runs, int coreY, int height) {
    }
}
