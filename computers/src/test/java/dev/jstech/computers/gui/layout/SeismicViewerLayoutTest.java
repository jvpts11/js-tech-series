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

class SeismicViewerLayoutTest {

    @Test
    void volume_isCleanAtTheWindowsSize() {
        clean(SeismicViewerLayout.volume(SeismicViewerLayout.WIDTH, SeismicViewerLayout.HEIGHT));
    }

    @Test
    void slices_isCleanAtTheWindowsSize() {
        clean(SeismicViewerLayout.slices(SeismicViewerLayout.WIDTH, SeismicViewerLayout.HEIGHT));
    }

    @Test
    void open_theDialogIsCleanAtTheWindowsSize() {
        clean(SeismicViewerLayout.open(SeismicViewerLayout.WIDTH, SeismicViewerLayout.HEIGHT));
    }

    @Test
    void everyTab_isCleanInTheLeastRoomADesktopHas() {
        everyTabClean(SeismicViewerLayout.LEAST_WIDTH, SeismicViewerLayout.LEAST_HEIGHT);
    }

    @Test
    void everyTab_isCleanAtTheWindowsSizeAndMaximized() {
        everyTabClean(SeismicViewerLayout.WIDTH, SeismicViewerLayout.HEIGHT);
        everyTabClean(800, 420);
    }

    @Test
    void aboveSize_isAsDrawnAtTheWindowsSize() {
        assertEquals(171, SeismicViewerLayout.aboveSize(SeismicViewerLayout.WIDTH, SeismicViewerLayout.HEIGHT));
        assertEquals(216, SeismicViewerLayout.sideH(SeismicViewerLayout.HEIGHT));
        assertEquals(6, SeismicViewerLayout.showRows(SeismicViewerLayout.HEIGHT));
    }

    private static void everyTabClean(final int width, final int height) {
        clean(SeismicViewerLayout.volume(width, height));
        clean(SeismicViewerLayout.slices(width, height));
        clean(SeismicViewerLayout.ores(width, height));
        clean(SeismicViewerLayout.survey(width, height));
        clean(SeismicViewerLayout.open(width, height));
    }

    private static void clean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", outside " + layout.outOfBounds());
    }
}
