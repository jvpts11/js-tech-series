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

class FirmwareLayoutTest {

    @Test
    void vintage_isClean() {
        clean(FirmwareLayout.vintage());
    }

    @Test
    void legacy_isClean() {
        clean(FirmwareLayout.legacyMenu());
        clean(FirmwareLayout.legacyPage());
    }

    @Test
    void transition_isClean() {
        clean(FirmwareLayout.transition());
    }

    @Test
    void standard_isClean() {
        clean(FirmwareLayout.standardEasy());
        clean(FirmwareLayout.standardTuning());
    }

    @Test
    void advanced_isClean() {
        clean(FirmwareLayout.advancedEasy());
        clean(FirmwareLayout.advancedTuning());
    }

    @Test
    void exa_isClean() {
        clean(FirmwareLayout.exaStart());
        clean(FirmwareLayout.exaTuning());
    }

    private static void clean(final GuiLayout l) {
        assertTrue(l.overlaps().isEmpty(), "overlaps: " + l.overlaps());
        assertTrue(l.outOfBounds().isEmpty(), "out of bounds: " + l.outOfBounds());
    }
}
