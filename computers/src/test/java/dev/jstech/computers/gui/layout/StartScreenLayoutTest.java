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

class StartScreenLayoutTest {

    @Test
    void quinceClassics_fitTheirWindowsAndTheGlass() {
        assertClean("welcome", StartScreenLayout.welcome());
        assertClean("platinum", StartScreenLayout.platinum());
        assertClean("platinum's screen", StartScreenLayout.platinumScreen());
    }

    @Test
    void quinceOsX_andTheLoginWindows_fit() {
        assertClean("pulp", StartScreenLayout.pulp());
        assertClean("login", StartScreenLayout.login());
        assertClean("glass login", StartScreenLayout.glassLogin());
        assertClean("strip", StartScreenLayout.strip());
    }

    @Test
    void theOthers_fit() {
        assertClean("droidix", StartScreenLayout.droidix());
        assertClean("chromo", StartScreenLayout.chromo());
        assertClean("chromo's repair", StartScreenLayout.chromoRepair());
        assertClean("chromo's sign-in", StartScreenLayout.chromoSignIn());
        assertClean("banner", StartScreenLayout.banner());
        assertClean("card", StartScreenLayout.card());
        assertClean("frames 12's mark", StartScreenLayout.frames12Mark());
        assertClean("frames 12's sign-in", StartScreenLayout.frames12SignIn());
    }

    private static void assertClean(final String what, final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> what + ": " + layout.overlaps() + layout.outOfBounds());
    }
}
