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

    private static final int ONE = 7;
    private static final int OTHER = 8;

    private ShellLocations locations;

    @BeforeEach
    void setUp() {
        locations = new ShellLocations();
    }

    @Test
    void moveTo_keepsOnlySoManyWindows() {
        for (int terminal = 1; terminal <= ShellLocations.MOST_WINDOWS + 1; terminal++) {
            locations.moveTo(terminal, at('C', "notes"));
        }
        assertNull(locations.spotOf(1), "the window longest unused is let go");
        assertNotNull(locations.spotOf(2), "and the others stay");
        assertNotNull(locations.spotOf(ShellLocations.MOST_WINDOWS + 1));
    }

    @Test
    void moveTo_tellsTwoTerminalsApart() {
        locations.moveTo(ONE, at('C', "one"));
        locations.moveTo(OTHER, at('C', "other"));
        assertEquals("one", locations.where(ONE, null).storagePath());
        assertEquals("other", locations.where(OTHER, null).storagePath());
    }

    @Test
    void moveTo_atThePromptMovesTheCommandLine() {
        locations.moveTo(AtTerminal.PROMPT, at('C', "shared"));
        assertEquals("shared", locations.dir());
        assertEquals("shared", locations.where(ONE, null).storagePath(), "a window that has not moved is there too");
    }

    @Test
    void switchDrive_inAWindowLeavesThePromptWhereItWas() {
        locations.switchDrive(ONE, 'd');
        assertEquals('D', locations.where(ONE, null).drive());
        assertEquals('C', locations.where(AtTerminal.PROMPT, null).drive());
        assertEquals('C', locations.where(OTHER, null).drive());
    }

    @Test
    void megashell_isOfOneWindowAndItsCmdReturnsToIt() {
        locations.enterMegashell(ONE, true);
        assertTrue(locations.megashell(ONE) && locations.megashellWindow(ONE));
        assertFalse(locations.megashell(OTHER), "another terminal is not in it");
        locations.cmdInMegashell(ONE);
        assertFalse(locations.megashell(ONE));
        assertTrue(locations.returnsToMegashell(ONE));
        locations.backToMegashell(ONE);
        assertTrue(locations.megashellWindow(ONE), "back in it as it was, a window of its own");
        locations.leaveMegashell(ONE);
        assertFalse(locations.megashell(ONE));
    }

    @Test
    void end_forgetsOneWindowAlone() {
        locations.moveTo(ONE, at('D', "notes"));
        locations.moveTo(OTHER, at('D', "notes"));
        locations.end(ONE);
        assertNull(locations.spotOf(ONE));
        assertNotNull(locations.spotOf(OTHER));
    }

    @Test
    void restore_putsAShellBackAsItWasKept() {
        locations.moveTo(ONE, at('D', "notes"));
        locations.enterMegashell(ONE, true);
        locations.cmdInMegashell(ONE);
        locations.enterNixShell(ONE, List.of("jsc:snake"));
        locations.enterNixShell(ONE, List.of("jsc:paint"));
        final List<ShellLocations.Kept> kept = locations.kept(List.of(ONE, OTHER));
        assertEquals(1, kept.size(), "a terminal with nothing of its own is not written down");
        final ShellLocations again = new ShellLocations();
        kept.forEach(again::restore);
        assertEquals("notes", again.where(ONE, null).storagePath());
        assertTrue(again.returnsToMegashell(ONE));
        assertEquals(List.of("jsc:paint"), again.leaveNixShell(ONE), "the last one started is left first");
        assertEquals(List.of("jsc:snake"), again.leaveNixShell(ONE));
    }

    @Test
    void clear_forgetsEveryWindow() {
        locations.moveTo(ONE, at('D', "notes"));
        locations.clear();
        assertEquals(DosPath.Location.root('C'), locations.where(ONE, null));
    }

    private static DosPath.Location at(final char drive, final String folder) {
        return new DosPath.Location(drive, List.of(folder));
    }
}
