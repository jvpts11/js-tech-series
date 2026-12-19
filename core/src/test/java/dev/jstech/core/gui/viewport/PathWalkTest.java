/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PathWalkTest {

    private static final double[] L_PATH = {0, 0, 0, 4, 0, 0, 4, 0, 3};

    @Test
    void length_addsItsLegs() {
        assertEquals(7.0, PathWalk.length(L_PATH), 1.0E-9);
    }

    @Test
    void at_findsThePointOnTheLegItHasReached() {
        assertArrayEquals(new double[] {2, 0, 0}, PathWalk.at(L_PATH, 2), 1.0E-9);
        assertArrayEquals(new double[] {4, 0, 1}, PathWalk.at(L_PATH, 5), 1.0E-9);
    }

    @Test
    void at_startsAgainFromTheFirstPointPastTheLast() {
        assertArrayEquals(new double[] {1, 0, 0}, PathWalk.at(L_PATH, 8), 1.0E-9);
        assertArrayEquals(new double[] {4, 0, 2}, PathWalk.at(L_PATH, -1), 1.0E-9);
    }
}
