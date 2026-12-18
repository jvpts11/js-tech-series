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

/** Virtual Studio's Install as Service window: nothing overlaps and nothing leaves the window. */
class StudioInstallLayoutTest {

    @Test
    void layout_isClean() {
        final GuiLayout layout = StudioInstallLayout.layout();
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }

    @Test
    void layout_theChoicesStandAboveTheButtons() {
        assertTrue(StudioInstallLayout.RESTART_Y + StudioInstallLayout.BOX_H < StudioInstallLayout.BUTTON_Y);
    }
}
