/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class IqlWaitTest {

    @Test
    void isWait_matchesTheWordAlone() {
        assertTrue(IqlWait.isWait("WAIT 30"));
        assertTrue(IqlWait.isWait("  wait 5m"));
        assertTrue(IqlWait.isWait("WAIT"));
        assertFalse(IqlWait.isWait("WAITING 30"));
        assertFalse(IqlWait.isWait("CRAFT 64 torch"));
    }

    @Test
    void ticksOf_readsSecondsTicksAndMinutes() {
        assertEquals(600L, IqlWait.ticksOf("WAIT 30"));
        assertEquals(100L, IqlWait.ticksOf("WAIT 100t"));
        assertEquals(6000L, IqlWait.ticksOf("WAIT 5m"));
        assertEquals(20L, IqlWait.ticksOf("wait 1S"));
    }

    @Test
    void ticksOf_aStatementThatIsNoWaitWaitsNothing() {
        assertEquals(IqlWait.NOT_A_WAIT, IqlWait.ticksOf("QUERY items"));
    }

    @Test
    void ticksOf_refusesAWaitWithNoTime() {
        assertThrows(IqlError.class, () -> IqlWait.ticksOf("WAIT"));
    }

    @Test
    void ticksOf_refusesAnUnknownUnit() {
        assertThrows(IqlError.class, () -> IqlWait.ticksOf("WAIT 3d"));
    }

    @Test
    void paused_keepsItsOwnCopyOfTheStatements() {
        final List<String> rest = new ArrayList<>(List.of("CRAFT 64 torch"));
        final IqlWait.Paused paused = new IqlWait.Paused(1200L, "restock", rest, "job:auto");
        rest.add("DROP TABLE t");
        assertEquals(List.of("CRAFT 64 torch"), paused.statements());
    }
}
