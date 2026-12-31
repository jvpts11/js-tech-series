/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ProgramBoxTest {

    private static final ProgramBox BOX = new ProgramBox("/var/lib/harborer/containers/1f3a9c", "app",
            Map.of(9090, 80));

    @Test
    void path_staysInTheContainersFolder() {
        assertEquals("/var/lib/harborer/containers/1f3a9c/app/day.txt", BOX.path("day.txt"));
        assertEquals("/var/lib/harborer/containers/1f3a9c/etc/hosts", BOX.path("/etc/hosts"));
        assertEquals("/var/lib/harborer/containers/1f3a9c/etc/hosts", BOX.path("../../../../etc/hosts"));
        assertEquals("/var/lib/harborer/containers/1f3a9c/Users/a.txt", BOX.path("C:\\Users\\a.txt"));
    }

    @Test
    void path_onAnotherComputerIsThatComputers() {
        assertEquals("\\\\data\\share\\a.txt", BOX.path("\\\\data\\share\\a.txt"));
    }

    @Test
    void ports_leadInOnlyWhenPublished() {
        assertEquals(80, BOX.behind(9090));
        assertEquals(ProgramBox.UNPUBLISHED, BOX.behind(80));
        assertEquals(9090, BOX.outside(80));
        assertEquals(ProgramBox.UNPUBLISHED, BOX.outside(22));
    }
}
