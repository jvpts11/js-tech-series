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
        everyTabClean(ClusterSectionsLayout.WIDTH, ClusterSectionsLayout.HEIGHT);
    }

    @Test
    void layout_everyTabIsCleanInTheLeastRoomADesktopHas() {
        everyTabClean(ClusterSectionsLayout.LEAST_WIDTH, ClusterSectionsLayout.LEAST_HEIGHT);
    }

    @Test
    void layout_everyTabIsCleanMaximized() {
        everyTabClean(800, 420);
    }

    @Test
    void rows_aTallerWindowShowsMoreOfEveryList() {
        final int drawn = ClusterSectionsLayout.HEIGHT;
        final int tall = 420;
        assertTrue(ClusterSectionsLayout.jobsRows(tall) > ClusterSectionsLayout.jobsRows(drawn));
        assertTrue(ClusterSectionsLayout.serversRows(tall, 2) > ClusterSectionsLayout.serversRows(drawn, 2));
        assertTrue(ClusterSectionsLayout.groupsShown(tall) > ClusterSectionsLayout.groupsShown(drawn));
        assertTrue(ClusterSectionsLayout.alertsRows(tall) > ClusterSectionsLayout.alertsRows(drawn));
    }

    @Test
    void columns_aNarrowerWindowKeepsTheLastColumnsRoom() {
        final int[] drawn = ClusterSectionsLayout.JOBS_COLUMNS;
        final int[] closer = ClusterSectionsLayout.columns(drawn, ClusterSectionsLayout.LEFT,
                ClusterSectionsLayout.LEAST_WIDTH);
        assertTrue(closer[closer.length - 1] + ClusterSectionsLayout.JOBS_BAR_W <= ClusterSectionsLayout.LEAST_WIDTH);
        for (int i = 1; i < closer.length; i++) {
            assertTrue(closer[i] > closer[i - 1]);
        }
    }

    @Test
    void x_mapsTheDrawingsPixelsToTheContents() {
        assertEquals(0, ClusterSectionsLayout.y(92));
        assertEquals(0, ClusterSectionsLayout.x(104));
        assertEquals(12, ClusterSectionsLayout.STRIP_H);
        assertEquals(ClusterSectionsLayout.WIDTH, ClusterSectionsLayout.right(ClusterSectionsLayout.WIDTH));
    }

    private static void everyTabClean(final int w, final int h) {
        clean(ClusterSectionsLayout.jobs(w, h));
        clean(ClusterSectionsLayout.inventory(w, h));
        clean(ClusterSectionsLayout.images(w, h));
        clean(ClusterSectionsLayout.alerts(w, h));
        clean(ClusterSectionsLayout.monitoring(w, h));
    }

    private static void clean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", outside " + layout.outOfBounds());
    }
}
