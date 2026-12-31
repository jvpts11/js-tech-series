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
import java.util.Locale;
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

    @Test
    void parse_takesACivilRequestForWhatItAsks() {
        for (final String request : List.of("open the calculator please",
                "Hey Autopilot, could you open my calculator?", "please open up the Calculator app for me, thanks!",
                "I'd like to open the calculator")) {
            final List<AutopilotIntents.Intent> found = AutopilotIntents.parse(request);
            assertEquals(1, found.size(), request);
            assertEquals(AutopilotIntents.Kind.OPEN, found.getFirst().kind(), request);
            assertEquals("calculator", found.getFirst().argument().toLowerCase(Locale.ROOT), request);
        }
    }

    @Test
    void parse_findsAProgramAskedForAfterSomethingElse() {
        assertEquals(List.of(new AutopilotIntents.Intent(AutopilotIntents.Kind.DARK_ON, ""),
                new AutopilotIntents.Intent(AutopilotIntents.Kind.OPEN, "Paint")),
                AutopilotIntents.parse("turn on dark mode and open Paint"));
    }

    @Test
    void parse_readsAProgramsNameForNothingElse() {
        assertEquals(List.of(AutopilotIntents.Kind.OPEN), kinds("open Memory Viewer"));
        assertEquals(List.of(AutopilotIntents.Kind.DARK_ON), kinds("start dark mode"));
    }

    @Test
    void parse_makesAFolderWhereItIsAskedFor() {
        assertEquals(List.of(new AutopilotIntents.Intent(AutopilotIntents.Kind.MAKE_FOLDER, "desktop/Rail plans")),
                AutopilotIntents.parse("make a folder called Rail plans on the desktop"));
        assertEquals(List.of(new AutopilotIntents.Intent(AutopilotIntents.Kind.MAKE_FOLDER, "/quarry")),
                AutopilotIntents.parse("Create a new folder named \"quarry\"."));
        assertEquals(List.of(new AutopilotIntents.Intent(AutopilotIntents.Kind.MAKE_FOLDER, "Documents/")),
                AutopilotIntents.parse("add a folder in my Documents"));
    }

    @Test
    void parse_asksForTheTimeAndForAProgramToInstall() {
        assertEquals(List.of(AutopilotIntents.Kind.TIME), kinds("What time is it?"));
        assertEquals(List.of(new AutopilotIntents.Intent(AutopilotIntents.Kind.INSTALL, "WinRAR")),
                AutopilotIntents.parse("can you install WinRAR?"));
    }

    @Test
    void parse_keepsTheFolderAskedForWhole() {
        assertEquals(List.of(new AutopilotIntents.Intent(AutopilotIntents.Kind.MOVE_SCREENSHOTS, "Pictures/Trips")),
                AutopilotIntents.parse("please move my screenshots to Pictures\\Trips, thanks"));
    }

    private static List<AutopilotIntents.Kind> kinds(final String request) {
        return AutopilotIntents.parse(request).stream().map(AutopilotIntents.Intent::kind).toList();
    }
}
