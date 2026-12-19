/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.autodeck.AutodeckFace;
import dev.jstech.core.gui.layout.GuiLayout;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AutodeckLayoutTest {

    @Test
    void layout_isCleanInEveryFaceAtEverySize() {
        for (final AutodeckFace face : AutodeckFace.values()) {
            for (final int[] size : new int[][] {{AutodeckLayout.MIN_W, AutodeckLayout.MIN_H},
                {AutodeckLayout.DEFAULT_W, AutodeckLayout.DEFAULT_H}, {900, 560}}) {
                final GuiLayout layout = AutodeckLayout.layout(face, size[0], size[1]);
                assertTrue(layout.isClean(), face + " at " + size[0] + "x" + size[1] + ": " + layout.overlaps()
                        + " " + layout.outOfBounds());
            }
        }
    }

    @Test
    void areas_leaveTheViewRoomAtTheSmallestSize() {
        for (final AutodeckFace face : AutodeckFace.values()) {
            final Map<String, AutodeckLayout.Area> areas = AutodeckLayout.areas(face, AutodeckLayout.MIN_W,
                    AutodeckLayout.MIN_H);
            final AutodeckLayout.Area view = areas.get("view");
            assertTrue(view.w() >= 150 && view.h() >= 120, face + " leaves the view " + view);
        }
    }

    @Test
    void groups_fitTheRibbonAtTheSmallestWidth() {
        assertTrue(AutodeckLayout.groupX(AutodeckLayout.GROUP_W.length) <= AutodeckLayout.MIN_W);
    }
}
