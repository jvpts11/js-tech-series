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

/** System Properties' Remote tab: nothing overlaps and nothing leaves the page, from its smallest size up. */
class RemoteTabLayoutTest {

    @Test
    void layout_isCleanOnTheSmallestPage() {
        final GuiLayout layout = RemoteTabLayout.layout(RemoteTabLayout.MIN_WIDTH, RemoteTabLayout.MIN_HEIGHT);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the page "
                + layout.outOfBounds());
    }

    @Test
    void layout_theStatusLineEndsAboveTheButtons() {
        assertTrue(RemoteTabLayout.NOW_Y + RemoteTabLayout.LINE
                <= RemoteTabLayout.buttonY(RemoteTabLayout.MIN_HEIGHT));
    }

    @Test
    void layout_theUsersFieldFitsInItsRow() {
        assertTrue(1 + RemoteTabLayout.FIELD_H + RemoteTabLayout.LINE <= RemoteTabLayout.ONLY_H);
    }
}
