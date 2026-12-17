/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WorkloadsTest {

    @Test
    void cpuOn_asksAQuarterForMediaWithAltivec() {
        final int without = Workloads.cpuOn("qtunes", false);
        assertEquals(without / 4, Workloads.cpuOn("qtunes", true));
    }

    @Test
    void cpuOn_leavesOtherProgramsAsTheyAre() {
        assertEquals(Workloads.cpuOn("calculator", false), Workloads.cpuOn("calculator", true));
    }

    @Test
    void media_knowsThePictureFilmAndMusicPrograms() {
        assertTrue(Workloads.media("qtunes"));
        assertTrue(Workloads.media("exposure"));
        assertFalse(Workloads.media("calculator"));
    }

    @Test
    void craftMb_growsWithTheSteps() {
        assertTrue(Workloads.craftMb(100) > Workloads.craftMb(1));
    }

    @Test
    void slowdown_isNoneWhileTheCoresCarryTheDemand() {
        assertEquals(1.0, Workloads.slowdown(500, 2));
    }
}
