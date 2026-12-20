/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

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

    private static void clean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", outside " + layout.outOfBounds());
    }
}
