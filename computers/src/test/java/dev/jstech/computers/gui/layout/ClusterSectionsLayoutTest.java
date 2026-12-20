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

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class ClusterSectionsLayoutTest {

    @Test
    void layout_everyTabIsCleanAtTheWindowsSize() {
        final int w = ClusterSectionsLayout.WIDTH;
        final int h = ClusterSectionsLayout.HEIGHT;
        clean(ClusterSectionsLayout.jobs(w, h));
        clean(ClusterSectionsLayout.inventory(w, h));
        clean(ClusterSectionsLayout.images(w, h));
        clean(ClusterSectionsLayout.monitoring(w, h));
    }

    @Test
    void x_mapsTheDrawingsPixelsToTheContents() {
        assertEquals(0, ClusterSectionsLayout.y(92));
        assertEquals(0, ClusterSectionsLayout.x(104));
        assertEquals(12, ClusterSectionsLayout.STRIP_H);
        assertEquals(ClusterSectionsLayout.WIDTH, ClusterSectionsLayout.right(ClusterSectionsLayout.WIDTH));
    }

    private static void clean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", outside " + layout.outOfBounds());
    }
}
