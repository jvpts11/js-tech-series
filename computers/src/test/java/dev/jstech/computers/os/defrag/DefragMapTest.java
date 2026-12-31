/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.defrag;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.defrag.DefragMap.Cell;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The map of a disk's clusters: scattered before a pass, together behind its head, all together once it is done. */
class DefragMapTest {

    private static final int CELLS = 400;
    private static final DefragState.Disk DISK = new DefragState.Disk(0, "C:", 0, "FAT", 500, 250, 500, 40, 20, false,
            3, 0, 5);

    @Test
    void cells_scatterADiskNoPassWentOver() {
        final Cell[] cells = DefragMap.cells(DISK, null, null, CELLS);

        assertEquals(Cell.UNMOVABLE, cells[0]);
        assertFalse(Arrays.asList(cells).contains(Cell.DONE));
        assertArrayEquals(cells, DefragMap.cells(DISK, null, null, CELLS), "the same disk is drawn the same");
    }

    @Test
    void cells_bringTheDataTogetherBehindThePass() {
        final Cell[] cells = DefragMap.cells(DISK, new DefragState.Run(0, 50, 0, 0, 0, 20, false), null, CELLS);

        assertTrue(together(cells, CELLS / 2), Arrays.toString(cells));
        assertTrue(Arrays.asList(cells).subList(CELLS / 2, CELLS / 2 + 5).contains(Cell.READING));
        assertTrue(Arrays.asList(cells).subList(CELLS / 2 + 5, CELLS).contains(Cell.USED), "the rest is as it was");
    }

    @Test
    void cells_areAllTogetherOnceAPassIsDone() {
        final Cell[] cells = DefragMap.cells(DISK, null, new DefragState.Result(0, 0, 0, 0, 20, 20), CELLS);

        assertTrue(together(cells, CELLS), Arrays.toString(cells));
        final List<Cell> all = Arrays.asList(cells);
        assertFalse(all.contains(Cell.USED) || all.contains(Cell.CORRUPTED) || all.contains(Cell.READING));
        assertTrue(all.contains(Cell.BAD), "a bad sector stays where it is");
    }

    @Test
    void cells_keepAsMuchDataAsTheDiskHolds() {
        final long before = Arrays.stream(DefragMap.cells(DISK, null, null, CELLS))
                .filter(cell -> cell == Cell.USED || cell == Cell.CORRUPTED).count();
        final long after = Arrays.stream(DefragMap.cells(DISK, null, new DefragState.Result(0, 0, 0, 0, 20, 20), CELLS))
                .filter(cell -> cell == Cell.DONE).count();

        assertEquals(before, after);
    }

    @Test
    void cells_ofAnotherDiskAreLeftAsTheyAre() {
        assertArrayEquals(DefragMap.cells(DISK, null, null, CELLS), DefragMap.cells(DISK,
                new DefragState.Run(1, 50, 0, 0, 0, 0, false), new DefragState.Result(1, 0, 0, 0, 0, 0), CELLS));
    }

    /* Whether no data stands after a free cell among the first {@code many}. */
    private static boolean together(final Cell[] cells, final int many) {
        boolean free = false;
        for (int i = 0; i < many; i++) {
            free |= cells[i] == Cell.FREE;
            if (free && cells[i] == Cell.DONE) {
                return false;
            }
        }
        return true;
    }
}
