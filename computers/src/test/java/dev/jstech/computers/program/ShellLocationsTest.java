/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.cli.DosPath;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShellLocationsTest {

    private static final int ANA = 7;
    private static final int BRUNO = 8;

    private ShellLocations locations;

    @BeforeEach
    void setUp() {
        locations = new ShellLocations();
    }

    @Test
    void moveTo_keepsOnlySoManyWindows() {
        for (int session = 1; session <= ShellLocations.MOST_WINDOWS + 1; session++) {
            locations.moveTo(locations.window(ANA, session), at('C', "notes"));
        }
        assertNull(locations.spotOf(locations.window(ANA, 1)), "the window longest unused is let go");
        assertNotNull(locations.spotOf(locations.window(ANA, 2)), "and the others stay");
        assertNotNull(locations.spotOf(locations.window(ANA, ShellLocations.MOST_WINDOWS + 1)));
    }

    @Test
    void moveTo_tellsTwoPlayersWindowsOfOneNumberApart() {
        locations.moveTo(locations.window(ANA, 1), at('C', "ana"));
        locations.moveTo(locations.window(BRUNO, 1), at('C', "bruno"));
        assertEquals("ana", locations.where(locations.window(ANA, 1), null).storagePath());
        assertEquals("bruno", locations.where(locations.window(BRUNO, 1), null).storagePath());
    }

    @Test
    void window_withNobodyTypingIsTheOneLastTypedIn() {
        locations.moveTo(locations.window(ANA, 1), at('C', "ana"));
        locations.moveTo(locations.window(BRUNO, 1), at('C', "bruno"));
        locations.window(ANA, 1);
        assertEquals("ana", locations.where(locations.window(0, 1), null).storagePath());
    }

    @Test
    void window_numberedNoughtIsTheMachinesOwnPromptForEverybody() {
        locations.moveTo(locations.window(ANA, 0), at('C', "shared"));
        assertEquals("shared", locations.where(locations.window(BRUNO, 0), null).storagePath());
        assertEquals("shared", locations.dir());
    }

    @Test
    void switchDrive_inAWindowLeavesThePromptWhereItWas() {
        locations.switchDrive(locations.window(ANA, 1), 'd');
        assertEquals('D', locations.where(locations.window(ANA, 1), null).drive());
        assertEquals('C', locations.where(ShellLocations.Window.PROMPT, null).drive());
        assertEquals('C', locations.where(locations.window(BRUNO, 1), null).drive());
    }

    @Test
    void megashell_isOfOneWindowAndItsCmdReturnsToIt() {
        final ShellLocations.Window window = locations.window(ANA, 1);
        locations.enterMegashell(window, true);
        assertTrue(locations.megashell(window) && locations.megashellWindow(window));
        assertFalse(locations.megashell(locations.window(BRUNO, 1)), "another player's window of that number is not");
        locations.cmdInMegashell(window);
        assertFalse(locations.megashell(window));
        assertTrue(locations.returnsToMegashell(window));
        locations.backToMegashell(window);
        assertTrue(locations.megashellWindow(window), "back in it as it was, a window of its own");
        locations.leaveMegashell(window);
        assertFalse(locations.megashell(window));
    }

    @Test
    void clear_forgetsEveryWindow() {
        locations.moveTo(locations.window(ANA, 1), at('D', "notes"));
        locations.clear();
        assertEquals(DosPath.Location.root('C'), locations.where(locations.window(ANA, 1), null));
    }

    private static DosPath.Location at(final char drive, final String folder) {
        return new DosPath.Location(drive, List.of(folder));
    }
}
