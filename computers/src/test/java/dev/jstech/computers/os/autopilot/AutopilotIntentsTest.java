/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.autopilot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class AutopilotIntentsTest {

    @Test
    void parse_turnsDarkModeOnWhenAskedFor() {
        assertEquals(List.of(AutopilotIntents.Kind.DARK_ON), kinds("Turn on dark mode, please"));
    }

    @Test
    void parse_turnsDarkModeOffWhenItIsAskedAway() {
        assertEquals(List.of(AutopilotIntents.Kind.DARK_OFF), kinds("disable dark mode"));
        assertEquals(List.of(AutopilotIntents.Kind.DARK_OFF), kinds("switch off the dark theme"));
        assertEquals(List.of(AutopilotIntents.Kind.DARK_OFF), kinds("light mode"));
    }

    @Test
    void parse_opensAProgramWhoseNameHoldsAnotherWord() {
        final List<AutopilotIntents.Intent> found = AutopilotIntents.parse("open Framer");
        assertEquals(List.of(new AutopilotIntents.Intent(AutopilotIntents.Kind.OPEN, "Framer")), found);
    }

    @Test
    void parse_saysWhatTheComputerIsWhenItsPartsAreNamed() {
        assertEquals(List.of(AutopilotIntents.Kind.ABOUT_PC), kinds("how much RAM does this have?"));
    }

    private static List<AutopilotIntents.Kind> kinds(final String request) {
        return AutopilotIntents.parse(request).stream().map(AutopilotIntents.Intent::kind).toList();
    }
}
