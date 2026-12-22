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
    void read_waitForOperationNamesTheOperationAndHasNoTimeout() {
        final IqlWait.Wait wait = IqlWait.read("WAIT FOR OPERATION @last");
        assertEquals(IqlWait.Until.Kind.OPERATION, wait.until().kind());
        assertEquals("@last", wait.until().operation());
        assertEquals(IqlWait.NO_TIMEOUT, wait.ticks());
    }

    @Test
    void read_waitUntilStockReadsTheItemComparisonAmountAndTimeout() {
        final IqlWait.Wait wait = IqlWait.read("wait until stock iron_ingot >= 64 timeout 10m");
        assertEquals(IqlWait.Until.Kind.STOCK, wait.until().kind());
        assertEquals("iron_ingot", wait.until().item());
        assertEquals(IqlWait.Compare.AT_LEAST, wait.until().compare());
        assertEquals(64L, wait.until().amount());
        assertEquals(12_000L, wait.ticks());
    }

    @Test
    void read_aTimedWaitHasNoCondition() {
        final IqlWait.Wait wait = IqlWait.read("WAIT 30");
        assertEquals(600L, wait.ticks());
        assertEquals(null, wait.until());
    }

    @Test
    void read_refusesAnUnknownComparisonAndWordsAfterTheTimeout() {
        assertThrows(IqlError.class, () -> IqlWait.read("WAIT UNTIL STOCK coal ~ 5"));
        assertThrows(IqlError.class, () -> IqlWait.read("WAIT FOR OPERATION 3f2a TIMEOUT 5m AND MORE"));
        assertThrows(IqlError.class, () -> IqlWait.read("WAIT FOR 3f2a"));
    }

    @Test
    void compare_holdsAsItsSymbolSays() {
        assertTrue(IqlWait.Compare.AT_LEAST.holds(64L, 64L));
        assertFalse(IqlWait.Compare.MORE.holds(64L, 64L));
        assertTrue(IqlWait.Compare.AT_MOST.holds(3L, 64L));
        assertTrue(IqlWait.Compare.LESS.holds(3L, 4L));
        assertTrue(IqlWait.Compare.EQUAL.holds(0L, 0L));
        assertEquals(IqlWait.Compare.MORE, IqlWait.Compare.read(">"));
    }

    @Test
    void paused_keepsItsOwnCopyOfTheStatements() {
        final List<String> rest = new ArrayList<>(List.of("CRAFT 64 torch"));
        final IqlWait.Paused paused = new IqlWait.Paused(1200L, "restock", rest, "job:auto");
        rest.add("DROP TABLE t");
        assertEquals(List.of("CRAFT 64 torch"), paused.statements());
    }
}
