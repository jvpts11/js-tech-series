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
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetMapCardsTest {

    private static final int WIDTH = 400;
    private static final int CORE = 45;

    @Test
    void place_neverCoversACardNorTheMiddle() {
        final List<int[]> sizes = List.of(new int[] {130, 53}, new int[] {60, 53}, new int[] {150, 90},
                new int[] {70, 90}, new int[] {90, 13}, new int[] {120, 53}, new int[] {200, 90});
        final NetMapCards.Placed placed = NetMapCards.place(sizes, WIDTH, CORE);
        for (int i = 0; i < sizes.size(); i++) {
            assertTrue(placed.at().get(i)[1] + sizes.get(i)[1] <= placed.coreY()
                    || placed.at().get(i)[1] >= placed.coreY() + CORE, "card " + i + " leaves the middle free");
            for (int j = i + 1; j < sizes.size(); j++) {
                assertFalse(meet(placed.at().get(i), sizes.get(i), placed.at().get(j), sizes.get(j)),
                        "cards " + i + " and " + j + " stand apart");
            }
        }
    }

    @Test
    void place_keepsEveryCardInTheWidth() {
        final List<int[]> sizes = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            sizes.add(new int[] {60 + i * 7, 53});
        }
        final NetMapCards.Placed placed = NetMapCards.place(sizes, WIDTH, CORE);
        for (int i = 0; i < sizes.size(); i++) {
            assertTrue(placed.at().get(i)[0] >= 0 && placed.at().get(i)[0] + sizes.get(i)[0] <= WIDTH);
            assertTrue(placed.at().get(i)[1] + sizes.get(i)[1] <= placed.height());
        }
    }

    @Test
    void place_runsEveryCableFromTheMiddleToItsCardBehindNoOther() {
        // Two rows over the middle and two under it: a further row's cables have the nearer one to get past.
        final List<int[]> sizes = List.of(new int[] {150, 53}, new int[] {300, 90}, new int[] {290, 53},
                new int[] {110, 53}, new int[] {200, 53}, new int[] {60, 13});
        final NetMapCards.Placed placed = NetMapCards.place(sizes, WIDTH, CORE);
        for (int i = 0; i < sizes.size(); i++) {
            final int[][] run = placed.runs().get(i);
            final int[] first = run[0];
            final int[] last = run[run.length - 1];
            assertEquals(WIDTH / 2, first[0]);
            assertTrue(first[1] == placed.coreY() || first[1] == placed.coreY() + CORE, "starts at the middle");
            final int[] own = placed.at().get(i);
            assertTrue(last[0] > own[0] && last[0] < own[0] + sizes.get(i)[0]
                    && (last[1] == own[1] || last[1] == own[1] + sizes.get(i)[1]), "card " + i + " is reached");
            for (int leg = 1; leg < run.length; leg++) {
                final int[] from = {Math.min(run[leg - 1][0], run[leg][0]), Math.min(run[leg - 1][1], run[leg][1])};
                final int[] size = {Math.abs(run[leg][0] - run[leg - 1][0]) + 1,
                        Math.abs(run[leg][1] - run[leg - 1][1]) + 1};
                assertTrue(from[0] >= 0 && from[0] + size[0] <= WIDTH, "cable " + i + " keeps in the width");
                for (int j = 0; j < sizes.size(); j++) {
                    assertFalse(j != i && meet(from, size, placed.at().get(j), sizes.get(j)),
                            "the cable to card " + i + " goes behind card " + j);
                }
            }
        }
    }

    @Test
    void place_withNoCardsLeavesTheMiddleAlone() {
        final NetMapCards.Placed placed = NetMapCards.place(List.of(), WIDTH, CORE);
        assertEquals(0, placed.coreY());
        assertEquals(CORE, placed.height());
    }

    private static boolean meet(final int[] a, final int[] sizeA, final int[] b, final int[] sizeB) {
        return a[0] < b[0] + sizeB[0] && b[0] < a[0] + sizeA[0] && a[1] < b[1] + sizeB[1] && b[1] < a[1] + sizeA[1];
    }
}
