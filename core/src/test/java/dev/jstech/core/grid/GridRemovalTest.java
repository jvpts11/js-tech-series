/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Taking many positions out of a grid at once: what is left is what taking them out one by one leaves, and a part none
 * of them was in is not worked out again.
 */
class GridRemovalTest {

    private static final GridMember CABLE = GridMember.cable("test:access", 0, 16, 0);
    private static final int SIDE = 9;
    private static final int ROUNDS = 40;
    private static final long DEVICE = 100_000L;

    @Test
    void removeAll_leavesWhatTakingThemOutOneByOneLeaves() {
        final Random random = new Random(20_260_101L);
        for (int round = 0; round < ROUNDS; round++) {
            final Grid together = sheet();
            final Grid apart = sheet();
            together.bridge(DEVICE, Set.of(0L, (long) SIDE * SIDE - 1));
            apart.bridge(DEVICE, Set.of(0L, (long) SIDE * SIDE - 1));
            final List<Long> gone = new ArrayList<>(together.positions());
            Collections.shuffle(gone, random);
            final List<Long> leaving = gone.subList(0, 1 + random.nextInt(gone.size() - 1));

            together.removeAll(leaving);
            leaving.forEach(apart::remove);

            assertEquals(apart.positions(), together.positions());
            assertEquals(apart.componentCount(), together.componentCount(), "as many parts left");
            final List<Long> left = new ArrayList<>(together.positions());
            for (final long one : left) {
                assertEquals(apart.neighbours(one), together.neighbours(one));
                assertEquals(apart.connected(left.getFirst(), one), together.connected(left.getFirst(), one));
            }
        }
    }

    @Test
    void removeAll_tellsEachPartOnceWithWhatIsLeftOfIt() {
        final Grid grid = new Grid();
        line(grid, 0, 5);
        line(grid, 100, 3);

        final List<Grid.Removal> removals = grid.removeAll(List.of(1L, 3L, 100L, 999L));

        assertEquals(2, removals.size(), "two parts lost cables, the position not in the grid is none");
        assertEquals(new Grid.Removal(Set.of(0L, 1L, 2L, 3L, 4L), 3), removals.get(0));
        assertEquals(new Grid.Removal(Set.of(100L, 101L, 102L), 1), removals.get(1));
        assertTrue(grid.removeAll(List.of(1L)).isEmpty(), "it is out already");
        assertThrows(IllegalStateException.class, () -> grid.remove(1L));
    }

    @Test
    void removeAll_keepsTheRootOfAPartNoneOfThemWasIn() {
        final Grid grid = new Grid();
        line(grid, 0, 4);
        line(grid, 100, 4);
        final int untouched = grid.rootOf(100);

        grid.removeAll(List.of(1L, 2L));

        assertEquals(untouched, grid.rootOf(103), "its root is what its network is known by");
        assertFalse(grid.connected(0, 3));
        assertNotEquals(untouched, grid.rootOf(0));
        assertNotEquals(untouched, grid.rootOf(3));
    }

    @Test
    void removeAll_keepsThePartsADeviceStillJoins() {
        final Grid grid = new Grid();
        line(grid, 0, 3);
        line(grid, 100, 3);
        grid.bridge(DEVICE, Set.of(0L, 1L, 100L));
        assertTrue(grid.connected(2, 102));

        grid.removeAll(List.of(0L));

        assertTrue(grid.connected(2, 102), "the device still touches both runs");
        grid.removeAll(List.of(1L));
        assertFalse(grid.connected(2, 102), "it touches one run alone");
        assertEquals(2, grid.componentCount());
    }

    @Test
    void place_afterARemovalNumbersNewPartsOfTheirOwn() {
        final Grid grid = new Grid();
        line(grid, 0, 40);
        line(grid, 100, 2);
        grid.removeAll(grid.componentPositions(0));
        assertEquals(1, grid.componentCount());

        line(grid, 200, 3);
        line(grid, 300, 3);

        assertEquals(3, grid.componentCount());
        assertEquals(3, Set.of(grid.rootOf(100), grid.rootOf(200), grid.rootOf(300)).size());
        assertTrue(grid.connected(200, 202) && grid.connected(300, 302) && grid.connected(100, 101));
    }

    @Test
    void drop_givesTheIdsOfAWholeSetOutAgain() {
        final DisjointSetUnion sets = new DisjointSetUnion(2);
        final int a = sets.makeSet();
        final int b = sets.makeSet();
        final int kept = sets.makeSet();
        sets.union(a, b);

        sets.drop(a);
        sets.drop(b);

        assertEquals(1, sets.size());
        assertEquals(1, sets.componentCount());
        final int first = sets.makeSet();
        final int second = sets.makeSet();
        assertEquals(Set.of(a, b), Set.of(first, second), "the ids are used again, so they do not grow for ever");
        assertFalse(sets.connected(first, second), "each a set of its own");
        assertFalse(sets.connected(first, kept));
        assertEquals(3, sets.componentCount());
    }

    /* A square sheet of cables, each joined to the four round it. */
    private static Grid sheet() {
        final Grid grid = new Grid();
        for (int row = 0; row < SIDE; row++) {
            for (int column = 0; column < SIDE; column++) {
                final long at = (long) row * SIDE + column;
                final List<Long> beside = new ArrayList<>();
                if (column > 0) {
                    beside.add(at - 1);
                }
                if (row > 0) {
                    beside.add(at - SIDE);
                }
                grid.place(at, CABLE, beside);
            }
        }
        return grid;
    }

    /* A line of {@code length} cables from {@code start} on, each joined to the one before. */
    private static void line(final Grid grid, final long start, final int length) {
        for (int each = 0; each < length; each++) {
            grid.place(start + each, CABLE, each == 0 ? List.of() : List.of(start + each - 1));
        }
    }
}
