/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SeismicReachTest {

    @Test
    void nodesFor_growsWithTheSquare() {
        assertEquals(4, SeismicReach.nodesFor(32));
        assertEquals(16, SeismicReach.nodesFor(64));
        assertEquals(48, SeismicReach.nodesFor(128));
    }

    @Test
    void needsExa_onlyTheWidestSquare() {
        assertTrue(SeismicReach.needsExa(256));
        assertFalse(SeismicReach.needsExa(128));
    }

    @Test
    void sureThousandths_moreNodesAreSurer() {
        assertTrue(SeismicReach.sureThousandths(100, 48, 64) >= SeismicReach.sureThousandths(100, 16, 64));
        assertTrue(SeismicReach.sureThousandths(100, 16, 64) <= 1000);
    }

    @Test
    void columnsPerStrike_coversTheSquareInItsStrikes() {
        final int side = 64;
        assertTrue(SeismicReach.columnsPerStrike(side) * SeismicReach.STRIKES >= side * side);
    }
}
