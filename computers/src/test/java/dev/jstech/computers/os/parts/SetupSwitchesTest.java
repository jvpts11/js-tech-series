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
import java.util.Set;
import org.junit.jupiter.api.Test;

class SetupSwitchesTest {

    @Test
    void read_nothingSaidLeavesTheSetupToAsk() {
        assertTrue(SetupSwitches.read(List.of()).asks());
        assertFalse(SetupSwitches.read(List.of("/s")).asks());
        assertEquals("/X", SetupSwitches.read(List.of("/X", "/S")).unknown());
    }

    @Test
    void parts_ofAQuietSetupAreTheUsualOnes() {
        assertEquals(ProgramParts.usual(ProgramParts.AUTODECK),
                SetupSwitches.read(List.of("/S")).parts(ProgramParts.AUTODECK, Set.of()));
    }

    @Test
    void parts_namedOnesAreAddedToWhatIsThere() {
        final Set<String> there = Set.of("program");
        assertEquals(Set.of("program", ProgramParts.ASSIST), SetupSwitches.read(List.of("/ADD:Assist"))
                .parts(ProgramParts.AUTODECK, there));
        assertEquals(Set.of("core", ProgramParts.FEDERATION, ProgramParts.RELAY),
                SetupSwitches.read(List.of("/add:relay")).parts(ProgramParts.BORDERLINK, Set.of("core")));
    }

    @Test
    void parts_whatIsNeededIsNeverTakenOut() {
        final SetupSwitches said = SetupSwitches.read(List.of("/ALL", "/REMOVE:program,samples"));
        final Set<String> parts = said.parts(ProgramParts.AUTODECK, Set.of());
        assertTrue(parts.contains("program"));
        assertFalse(parts.contains(ProgramParts.SAMPLES));
        assertTrue(parts.contains(ProgramParts.ASSIST));
    }

    @Test
    void stranger_isTheFirstNameNoPartHas() {
        assertEquals("", SetupSwitches.read(List.of("/ADD:blocks")).stranger(ProgramParts.AUTODECK));
        assertEquals("wheels", SetupSwitches.read(List.of("/ADD:blocks,wheels")).stranger(ProgramParts.AUTODECK));
    }
}
