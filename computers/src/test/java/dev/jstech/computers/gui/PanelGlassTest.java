/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PanelGlassTest {

    @Test
    void of_oneMonitorIsTheGlassItAlwaysHad() {
        final PanelGlass one = flat(1, 1);

        assertEquals(new PanelGlass(3, 3, 61, 50, 14, MonitorGlass.WIDTH), one);
        assertEquals(MonitorGlass.WIDTH, flat(1, 2).desktop(), "a monitor over another keeps the desktop's width");
    }

    @Test
    void of_twoSideBySideShowAWiderDesktopOnAThinnerChin() {
        final PanelGlass two = flat(2, 1);

        assertTrue(two.desktop() > MonitorGlass.WIDTH, two.toString());
        assertEquals(125, two.right(), "the glass crosses the seam to the far monitor's edge");
        assertTrue(two.chin() < 14 && two.chin() >= PanelGlass.LEAST_CHIN, two.toString());
    }

    @Test
    void of_aPanelInTheShapeOfOneMonitorKeepsItsDesktopNearIt() {
        final PanelGlass square = flat(2, 2);
        final PanelGlass row = flat(3, 1);

        assertTrue(square.desktop() < row.desktop(), square + " beside " + row);
        assertEquals(MonitorGlass.WIDEST, row.desktop(), "a long row stops at the widest a desktop goes");
    }

    /** The desktop has the shape of the glass, so its picture fills it with nothing stretched. */
    @Test
    void of_theDesktopHasTheShapeOfItsGlass() {
        for (int wide = 2; wide <= 4; wide++) {
            for (int tall = 1; tall <= 3; tall++) {
                final PanelGlass panel = flat(wide, tall);
                final double glass = (double) (panel.right() - panel.left()) / (panel.bottom() - panel.top());
                final double desktop = (double) panel.desktop() / MonitorGlass.HEIGHT;
                if (panel.desktop() > MonitorGlass.WIDTH && panel.desktop() < MonitorGlass.WIDEST) {
                    assertEquals(glass, desktop, 0.01, wide + " by " + tall);
                }
            }
        }
    }

    @Test
    void of_keepsTheChinItsMonitorsNeed() {
        assertEquals(12, PanelGlass.of(3, 3, 61, 50, 2, 1, 12).chin());
        assertEquals(14, PanelGlass.of(3, 3, 61, 50, 2, 1, 14).chin());
    }

    private static PanelGlass flat(final int wide, final int tall) {
        return PanelGlass.of(3, 3, 61, 50, wide, tall, PanelGlass.LEAST_CHIN);
    }
}
