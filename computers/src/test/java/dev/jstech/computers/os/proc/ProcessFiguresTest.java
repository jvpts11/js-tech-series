/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
