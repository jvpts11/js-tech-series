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

/** Requests that name both modes, or refuse one, and folders named after letters that grow in lower case. */
class AutopilotModesTest {

    @Test
    void parse_goesToTheModeNamedLast() {
        assertEquals(AutopilotIntents.Kind.DARK_ON, first("Switch from light mode to dark mode"));
        assertEquals(AutopilotIntents.Kind.DARK_OFF, first("Switch from dark mode to light mode"));
        assertEquals(AutopilotIntents.Kind.DARK_ON, first("Light mode off, dark mode on"));
    }

    @Test
    void parse_readsARefusalAsTheOtherWay() {
        assertEquals(AutopilotIntents.Kind.DARK_ON, first("don't turn off dark mode"));
        assertEquals(AutopilotIntents.Kind.DARK_OFF, first("never use dark mode"));
    }

    @Test
    void folderAfterTo_isWholeAfterALetterThatIsLongerInLowerCase() {
        // A capital dotted I is two characters in lower case, which moved where the folder was cut from.
        assertEquals("Pictures/Shots",
                AutopilotIntents.folderAfterTo("Move the \u0130\u0130 screenshots to Pictures\\Shots."));
    }

    @Test
    void folderAfterTo_readsInWhenNoToSaysWhere() {
        assertEquals("Trips", AutopilotIntents.folderAfterTo("Put my screenshots in Trips"));
        assertEquals("Pictures", AutopilotIntents.folderAfterTo("Move the screenshots in Downloads to Pictures"));
        assertEquals("", AutopilotIntents.folderAfterTo("Tidy my screenshots"));
    }

    private static AutopilotIntents.Kind first(final String request) {
        final List<AutopilotIntents.Intent> found = AutopilotIntents.parse(request);
        return found.getFirst().kind();
    }
}
