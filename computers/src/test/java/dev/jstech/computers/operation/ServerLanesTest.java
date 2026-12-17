/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ServerLanesTest {

    @Test
    void of_givesALaneACore() {
        assertEquals(new ServerLanes(4, 1.0), ServerLanes.of(4, "x86_64"));
    }

    @Test
    void of_givesASparcTFourLanesACoreAtHalfPace() {
        assertEquals(new ServerLanes(32, 0.5), ServerLanes.of(8, "niagara"));
    }

    @Test
    void of_givesFreeBsdTwiceTheLanesAtFullPace() {
        assertEquals(new ServerLanes(8, 1.0), ServerLanes.of(4, "x86_64", true));
        assertEquals(new ServerLanes(64, 0.5), ServerLanes.of(8, "niagara", true));
    }
}
