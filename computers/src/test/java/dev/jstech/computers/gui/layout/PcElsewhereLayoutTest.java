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

/** PC Elsewhere's Remote Control window: nothing overlaps and nothing leaves it. */
class PcElsewhereLayoutTest {

    @Test
    void layout_isClean() {
        final GuiLayout layout = PcElsewhereLayout.layout();
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }

    @Test
    void layout_theButtonsFitUnderTheList() {
        assertTrue(PcElsewhereLayout.buttonX(2) + PcElsewhereLayout.BUTTON_W
                <= PcElsewhereLayout.PAD + PcElsewhereLayout.LIST_W);
    }

    @Test
    void layout_theHintSitsUnderTheExtraLine() {
        assertTrue(PcElsewhereLayout.EXTRA_Y + PcElsewhereLayout.FIELD_H <= PcElsewhereLayout.HINT_Y);
    }
}
