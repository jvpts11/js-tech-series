/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class QuantumProblemTest {

    @Test
    void qubits_growWithEveryPairOfChoices() {
        assertEquals(0L, craft(0).qubits());
        assertEquals(1L, craft(1).qubits());
        assertEquals(13L, craft(5).qubits());
        assertEquals(140L, craft(18).qubits());
    }

    @Test
    void gates_neverRunPastWhatALongHolds() {
        assertEquals(140L * 140L * 250L, craft(18).gates());
        assertEquals(Long.MAX_VALUE, craft(Integer.MAX_VALUE).gates());
        assertEquals(0, new QuantumProblem(QuantumProblem.Kind.ROUTES, -3).choices());
    }

    @Test
    void fits_eachProcessorTakesMoreThanTheOneBefore() {
        assertEquals(7, most(24, 1_000_000L));
        assertEquals(10, most(48, 5_000_000L));
        assertEquals(21, most(200, 100_000_000L));
        assertEquals(38, most(630, 316_000_000L));
        assertEquals(69, most(2_000, 1_000_000_000L));
        assertEquals(92, most(4_000, 3_000_000_000L));
        assertEquals(124, most(8_000, 10_000_000_000L));
    }

    @Test
    void worthIt_leavesSmallProblemsToThePlanner() {
        assertFalse(craft(4).worthIt());
        assertTrue(craft(5).worthIt());
    }

    @Test
    void ticks_areAFewSecondsAndMoreForMoreGates() {
        assertTrue(ticks(5) >= 40 && ticks(5) < 80, "small: " + ticks(5));
        assertTrue(ticks(100) > ticks(18));
        assertTrue(ticks(100) <= 200, "big: " + ticks(100));
    }

    @Test
    void walletKey_takesAPeregrineTenMinutesAndAnAlbatrossThree() {
        final QuantumProblem key = QuantumProblem.walletKey();

        assertFalse(key.fits(2_000, 1_000_000_000L), "a Blue Jay falls short of 2,330 logical qubits");
        assertTrue(key.fits(4_000, 3_000_000_000L));
        assertTrue(key.fits(8_000, 10_000_000_000L));
        assertEquals(12_000, key.ticks(3_000_000_000L));
        assertEquals(3_600, key.ticks(10_000_000_000L));
    }

    private static QuantumProblem craft(final int choices) {
        return new QuantumProblem(QuantumProblem.Kind.CRAFT_PLAN, choices);
    }

    private static int ticks(final int choices) {
        return craft(choices).ticks(1_000_000_000L);
    }

    private static int most(final int qubits, final long gates) {
        int choices = 0;
        while (craft(choices + 1).fits(qubits, gates)) {
            choices++;
        }
        return choices;
    }
}
