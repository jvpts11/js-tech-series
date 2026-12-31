/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.defrag;

import java.util.Random;
import org.jetbrains.annotations.Nullable;

/**
 * The map of a disk's clusters that DEFRAG and Frames 95's Disk Defragmenter draw (computers/docs/design/storage.md):
 * as many cells used, free, corrupted and bad as the disk's shares say, scattered the same way every time for the same
 * disk, the few cells a pass is reading at its head, and behind it what it went over, its data brought together. A disk
 * a pass has finished with is all brought together.
 *
 * <p>Pure: it says what each cell is, and each screen paints the cells in its own colours.
 */
public final class DefragMap {

    /** What a cell is. */
    public enum Cell { USED, FREE, CORRUPTED, BAD, DONE, READING, UNMOVABLE }

    /* The first cells a system keeps for itself, which no pass moves. */
    private static final int UNMOVABLE_CELLS = 4;
    /* How many cells the head of a pass reads at once. */
    private static final int HEAD_CELLS = 5;

    private DefragMap() {
    }

    /**
     * The {@code count} cells of the map of {@code disk}, with {@code running}'s progress on it when it runs there, or
     * as {@code last}, the last pass to end, left it when that was on it.
     */
    public static Cell[] cells(final DefragState.Disk disk, @Nullable final DefragState.Run running,
                               @Nullable final DefragState.Result last, final int count) {
        final Cell[] cells = scattered(disk, count);
        final boolean here = running != null && running.disk() == disk.index();
        if (here) {
            final int done = (int) ((long) count * running.percent() / 100L);
            bringTogether(cells, done);
            for (int i = done; i < Math.min(count, done + HEAD_CELLS) && !running.paused(); i++) {
                if (takes(cells[i])) {
                    cells[i] = Cell.READING;
                }
            }
        } else if (last != null && last.disk() == disk.index()) {
            bringTogether(cells, count);
        }
        return cells;
    }

    private static Cell[] scattered(final DefragState.Disk disk, final int count) {
        final Cell[] cells = new Cell[count];
        final Random scatter = new Random(31L * disk.index() + disk.capacityMb());
        final double used = disk.used() / 1000.0;
        final double corrupted = used * disk.damage() / 1000.0;
        final double bad = disk.bad() / 1000.0;
        for (int i = 0; i < count; i++) {
            final double roll = scatter.nextDouble();
            cells[i] = i < UNMOVABLE_CELLS ? Cell.UNMOVABLE : roll < bad ? Cell.BAD
                    : roll < bad + corrupted ? Cell.CORRUPTED : roll < bad + used ? Cell.USED : Cell.FREE;
        }
        return cells;
    }

    /* What the first {@code done} cells hold together at their front, whatever cannot move left in its place. */
    private static void bringTogether(final Cell[] cells, final int done) {
        int held = 0;
        for (int i = 0; i < done; i++) {
            if (cells[i] == Cell.USED || cells[i] == Cell.CORRUPTED) {
                held++;
            }
        }
        for (int i = 0; i < done; i++) {
            if (takes(cells[i])) {
                cells[i] = held-- > 0 ? Cell.DONE : Cell.FREE;
            }
        }
    }

    /* Whether a pass can write in a cell: one that is neither the system's own nor bad. */
    private static boolean takes(final Cell cell) {
        return cell != Cell.UNMOVABLE && cell != Cell.BAD;
    }
}
