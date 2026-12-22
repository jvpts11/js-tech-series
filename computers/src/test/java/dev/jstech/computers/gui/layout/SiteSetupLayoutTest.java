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

/** A ready-made website's Setup wizard: on both pages nothing overlaps and nothing leaves the window. */
class SiteSetupLayoutTest {

    @Test
    void first_isClean() {
        final GuiLayout layout = SiteSetupLayout.first();
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }

    @Test
    void last_isClean() {
        final GuiLayout layout = SiteSetupLayout.last();
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }

    @Test
    void first_theNoteEndsAboveTheFoot() {
        assertTrue(SiteSetupLayout.NOTE_Y + SiteSetupLayout.NOTE_LINES * SiteSetupLayout.NOTE_LINE
                <= SiteSetupLayout.footY(SiteSetupLayout.HEIGHT));
    }
}
