/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.gui.ChromoAge;
import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class ChromoShellLayoutTest {

    @Test
    void launcher_everyAge_holdsAFullPageAndItsDashes() {
        for (final ChromoAge age : ChromoAge.values()) {
            final GuiLayout layout = ChromoShellLayout.launcher(age);
            assertTrue(layout.isClean(), () -> age + ": " + layout.overlaps() + layout.outOfBounds());
        }
    }

    @Test
    void panel_withABatteryOrWithout_holdsEverything() {
        for (final boolean battery : new boolean[] {false, true}) {
            final GuiLayout layout = ChromoShellLayout.panel(battery);
            assertTrue(layout.isClean(), () -> battery + ": " + layout.overlaps() + layout.outOfBounds());
        }
    }

    @Test
    void pages_areAsManyAsTheAppsNeedAndOneAtLeast() {
        final ChromoShellLayout.Grid grid = ChromoShellLayout.grid(ChromoAge.EXA);
        assertEquals(12, grid.perPage());
        assertEquals(1, grid.pages(0));
        assertEquals(1, grid.pages(12));
        assertEquals(2, grid.pages(13));
    }

    @Test
    void launcherY_standsOnTheShelfAndNeverLeavesAShortScreen() {
        final ChromoShellLayout.Grid grid = ChromoShellLayout.grid(ChromoAge.STANDARD);
        assertEquals(300 - 4 - grid.h(), ChromoShellLayout.launcherY(grid, 300));
        assertEquals(2, ChromoShellLayout.launcherY(grid, 150));
    }
}
