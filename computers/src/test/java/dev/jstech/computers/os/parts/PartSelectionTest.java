/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PartSelectionTest {

    @Test
    void toggle_aNeededPartDoesNotChange() {
        final PartSelection setup = usual(ProgramParts.AUTODECK);
        assertFalse(setup.toggle("program"));
        assertTrue(setup.has("program"));
    }

    @Test
    void toggle_aGroupTakesWhatStandsUnderItAndBringsItBack() {
        final PartSelection setup = usual(ProgramParts.IQL_SERVER);
        assertTrue(setup.toggle("tools"));
        assertFalse(setup.has("studio") || setup.has("insights"));
        assertTrue(setup.toggle("tools"));
        assertTrue(setup.has("studio") && setup.has("insights"));
    }

    @Test
    void toggle_theLastOfAGroupTakesTheGroupWithIt() {
        final PartSelection setup = usual(ProgramParts.IQL_SERVER);
        setup.toggle("studio");
        assertTrue(setup.has("tools"));
        setup.toggle("insights");
        assertFalse(setup.has("tools"));
        setup.toggle("insights");
        assertTrue(setup.has("tools"));
        assertFalse(setup.has("studio"));
    }

    @Test
    void toggle_aChildBringsTheRealPartItStandsUnder() {
        final PartSelection setup = new PartSelection(ProgramParts.BORDERLINK, List.of(), List.of());
        assertFalse(setup.has(ProgramParts.FEDERATION));
        setup.toggle(ProgramParts.RELAY);
        assertTrue(setup.has(ProgramParts.FEDERATION));
        setup.toggle(ProgramParts.FEDERATION);
        assertFalse(setup.has(ProgramParts.RELAY));
    }

    @Test
    void blocked_aPartThatCannotGoHereNeverGoesIn() {
        final PartSelection setup = new PartSelection(ProgramParts.IQL_SERVER,
                ProgramParts.usual(ProgramParts.IQL_SERVER), List.of("studio"));
        assertFalse(setup.has("studio"));
        assertFalse(setup.toggle("studio"));
        setup.toggle("tools");
        setup.toggle("tools");
        assertFalse(setup.has("studio"));
        assertTrue(setup.has("insights"));
    }

    @Test
    void sizeMb_leavesOutWhatIsThereAlready() {
        final PartSelection setup = usual(ProgramParts.AUTODECK);
        assertEquals(8, setup.sizeMb(ProgramPart::sizeKb, List.of()));
        assertEquals(1, setup.sizeMb(ProgramPart::sizeKb, List.of("program", ProgramParts.BLOCKS)));
    }

    private static PartSelection usual(final String program) {
        return new PartSelection(program, ProgramParts.usual(program), List.of());
    }
}
