/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class RotationalInterfaceLayoutTest {

    @Test
    void layout_isCleanAtItsLargest() {
        final GuiLayout layout = RotationalInterfaceLayout.layout();
        assertTrue(layout.isClean(), layout.overlaps() + " " + layout.outOfBounds());
    }

    @Test
    void wheelAt_findsEachDrumFromTheLeftAndNothingBeside() {
        final int y = RotationalInterfaceLayout.WHEELS_Y + 1;
        for (int wheel = 0; wheel < RotationalInterfaceLayout.WHEELS; wheel++) {
            final int x = RotationalInterfaceLayout.WHEELS_X + wheel * RotationalInterfaceLayout.WHEEL_PITCH + 2;
            assertEquals(wheel, RotationalInterfaceLayout.wheelAt(x, y));
        }
        assertEquals(-1, RotationalInterfaceLayout.wheelAt(RotationalInterfaceLayout.WHEELS_X - 1, y));
        assertEquals(-1, RotationalInterfaceLayout.wheelAt(RotationalInterfaceLayout.WHEELS_X
                + RotationalInterfaceLayout.WHEELS * RotationalInterfaceLayout.WHEEL_PITCH, y));
        assertEquals(-1, RotationalInterfaceLayout.wheelAt(RotationalInterfaceLayout.WHEELS_X + 2,
                RotationalInterfaceLayout.WHEELS_Y + RotationalInterfaceLayout.WHEEL_H));
    }

    @Test
    void upperHalf_turnsADrumUpAboveItsMiddleAndDownBelow() {
        assertTrue(RotationalInterfaceLayout.upperHalf(RotationalInterfaceLayout.WHEELS_Y));
        assertFalse(RotationalInterfaceLayout.upperHalf(RotationalInterfaceLayout.WHEELS_Y
                + RotationalInterfaceLayout.WHEEL_H - 1));
    }

    @Test
    void onKnob_andOnRocker_coverTheirControlsAlone() {
        assertTrue(RotationalInterfaceLayout.onKnob(RotationalInterfaceLayout.KNOB_X,
                RotationalInterfaceLayout.KNOB_Y));
        assertFalse(RotationalInterfaceLayout.onKnob(RotationalInterfaceLayout.KNOB_X
                + RotationalInterfaceLayout.KNOB_SKIRT + 2, RotationalInterfaceLayout.KNOB_Y));
        assertTrue(RotationalInterfaceLayout.onRocker(RotationalInterfaceLayout.ROCKER_X + 1,
                RotationalInterfaceLayout.ROCKER_Y + 1));
        assertFalse(RotationalInterfaceLayout.onRocker(RotationalInterfaceLayout.ROCKER_X
                + RotationalInterfaceLayout.ROCKER_W, RotationalInterfaceLayout.ROCKER_Y));
    }
}
