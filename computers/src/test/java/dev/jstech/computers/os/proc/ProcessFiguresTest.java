/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.SystemProcesses;
import org.junit.jupiter.api.Test;

/** The numbers a system's own processes run under, which no window, device's work or miner may share. */
class ProcessFiguresTest {

    private static final int CROWD = 400;

    @Test
    void pids_ofFramesStayOutOfTheNumbersKeptForWhatThePlayerRuns() {
        for (long seed = 0; seed < 200; seed++) {
            staysOut(ProcessFigures.pids(CROWD, true, seed), ProcessFigures.FRAMES_KEPT_FROM,
                    ProcessFigures.FRAMES_KEPT_TO);
        }
    }

    @Test
    void pids_ofAUnixStayOutOfTheNumbersKeptForWhatThePlayerRuns() {
        for (long seed = 0; seed < 200; seed++) {
            staysOut(ProcessFigures.pids(CROWD, false, seed), ProcessFigures.UNIX_KEPT_FROM,
                    ProcessFigures.UNIX_KEPT_TO);
        }
    }

    @Test
    void pids_leaveEveryServiceTheNumberItKeeps() {
        for (long seed = 0; seed < 200; seed++) {
            for (final boolean frames : new boolean[] {true, false}) {
                for (final int pid : ProcessFigures.pids(CROWD, frames, seed)) {
                    assertTrue(SystemProcesses.serviceIndex(pid) < 0, pid + " is a service's own number");
                }
            }
        }
    }

    @Test
    void memoryKb_movesByNoMoreThanATenthOfWhatTheProcessHolds() {
        final long base = 100_000L;
        long least = base;
        long most = base;
        for (long second = 0; second < 600; second++) {
            final long now = ProcessFigures.memoryKb(base, 4_812, second);
            assertTrue(Math.abs(now - base) <= base / 10, now + " is too far from " + base);
            least = Math.min(least, now);
            most = Math.max(most, now);
        }
        assertTrue(most - least >= base / 25, "the memory hardly moved");
    }

    @Test
    void burst_isQuietInMostSecondsAndComesToWhatTheProcessMoves() {
        final int seconds = 30_000;
        int quiet = 0;
        long whole = 0L;
        for (long second = 0; second < seconds; second++) {
            final int now = ProcessFigures.burst(600, 5_008, second, 1);
            quiet += now == 0 ? 1 : 0;
            whole += now;
        }
        assertTrue(quiet > seconds / 2, "it moved something in most seconds");
        assertEquals(600.0, (double) whole / seconds, 30.0);
    }

    @Test
    void burst_ofNothingStaysNothing() {
        for (long second = 0; second < 60; second++) {
            assertEquals(0, ProcessFigures.burst(0, 5_008, second, 1));
        }
    }

    @Test
    void memoryKb_ofNothingStaysNothing() {
        assertEquals(0L, ProcessFigures.memoryKb(0L, 4_812, 77L));
    }

    /* Every number is outside the kept ones and above the one before it, so no two are the same. */
    private static void staysOut(final int[] pids, final int from, final int to) {
        int before = 0;
        for (final int pid : pids) {
            assertFalse(pid >= from && pid <= to, pid + " is one of the kept numbers");
            assertTrue(pid > before, pid + " does not come after " + before);
            before = pid;
        }
    }
}
