/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class JavaDesktopLayoutTest {

    /* Launch in English and in Portuguese, and the notification area at its narrowest and with a call and a UPS up. */
    private static final int[] WORDS = {38, 46};
    private static final int[] TRAYS = {60, 130};

    @Test
    void panel_isCleanAtEveryWidth() {
        for (final int width : new int[] {384, 480, 512, 640}) {
            for (final int word : WORDS) {
                for (final int tray : TRAYS) {
                    final GuiLayout l = JavaDesktopLayout.panel(width, word, 4, width - tray);
                    assertTrue(l.isClean(), width + "/" + word + "/" + tray + ": " + l.overlaps() + " "
                            + l.outOfBounds());
                }
            }
        }
    }

    @Test
    void tasks_keepRoomForAWindowsNameOnTheSmallestDesktop() {
        final int left = JavaDesktopLayout.tasksX(WORDS[1], 4);
        assertTrue(JavaDesktopLayout.tasksRight(384 - TRAYS[0]) - left >= 60, "a window has room for its name");
    }

    @Test
    void switcher_standsBetweenTheWindowsAndTheNotificationArea() {
        final int tray = 512 - TRAYS[0];
        assertTrue(JavaDesktopLayout.tasksRight(tray) < JavaDesktopLayout.cellX(tray, 0));
        assertTrue(JavaDesktopLayout.cellX(tray, WorkspaceSet.COUNT - 1) + JavaDesktopLayout.CELL_W < tray);
    }
}
