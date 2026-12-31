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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ProgramPartsTest {

    private static final List<String> SPLIT = List.of(ProgramParts.AUTODECK, ProgramParts.IQL_SERVER,
            ProgramParts.VIRTUAL_STUDIO, ProgramParts.PROPHET_DATABASE, ProgramParts.YOURIQL, ProgramParts.BORDERLINK,
            ProgramParts.LITHOGRAPHY);

    @Test
    void of_everyParentIsListedBeforeWhatStandsUnderIt() {
        for (final String program : SPLIT) {
            final Set<String> seen = new HashSet<>(Set.of(""));
            for (final ProgramPart part : ProgramParts.of(program)) {
                assertTrue(seen.contains(part.parent()), program + "'s " + part.id() + " comes before its parent");
                assertTrue(seen.add(part.id()), program + " has two parts called " + part.id());
            }
        }
    }

    @Test
    void of_everySplitProgramHasAPartItCannotGoWithout() {
        for (final String program : SPLIT) {
            assertTrue(ProgramParts.of(program).stream().anyMatch(ProgramPart::required), program);
        }
        assertTrue(ProgramParts.of("jsc:calculator").isEmpty());
    }

    @Test
    void settled_keepsWhatIsNeededAndDropsAChildWhoseParentStaysOut() {
        assertEquals(Set.of("engine", ProgramParts.BOOKS),
                ProgramParts.settled(ProgramParts.IQL_SERVER, List.of(ProgramParts.BOOKS, "studio", "nothing")));
        assertEquals(Set.of("core"), ProgramParts.settled(ProgramParts.BORDERLINK, List.of(ProgramParts.RELAY)));
    }

    @Test
    void sizeMb_roundsAPartOfAMegabyteUp() {
        // 7,680 KB of the usual parts, and 8,192 KB of them all, which is eight megabytes to the byte.
        assertEquals(8, ProgramParts.sizeMb(ProgramParts.AUTODECK, ProgramParts.usual(ProgramParts.AUTODECK)));
        assertEquals(8, ProgramParts.sizeMb(ProgramParts.AUTODECK, ProgramParts.whole(ProgramParts.AUTODECK)));
        assertEquals(1, ProgramParts.sizeMb(ProgramParts.LITHOGRAPHY, List.of("core")));
        assertEquals(2, ProgramParts.sizeMb(ProgramParts.LITHOGRAPHY, List.of("core", ProgramParts.FILMS)));
    }

    @Test
    void folder_takesAFolderOfTheSystemDiskOnly() {
        assertEquals("ACADR10", SetupChoice.folder("C:\\ACADR10", "Frames"));
        assertEquals("Program Files/Midsoft IQL Server",
                SetupChoice.folder("c:\\Program Files\\Midsoft IQL Server\\", "Frames"));
        assertNull(SetupChoice.folder("D:\\Tools", "Frames"));
        assertNull(SetupChoice.folder("C:\\", "Frames"));
        assertNull(SetupChoice.folder("C:\\Frames\\System", "Frames"));
        assertNull(SetupChoice.folder("C:\\Tools\\..\\Frames", "Frames"));
        assertNull(SetupChoice.folder("C:\\What?", "Frames"));
    }

    @Test
    void pace_goesThroughThePartsInOrderBySize() {
        final List<ProgramPart> parts = ProgramParts.of(ProgramParts.AUTODECK);
        assertEquals(new SetupPace(0, "ADK.EXE"), SetupPace.at(parts, ProgramPart::sizeKb, 0));
        assertEquals(new SetupPace(0, "ADK.OVL"), SetupPace.at(parts, ProgramPart::sizeKb, 400));
        assertEquals("BLOCKS.LIB", SetupPace.at(parts, ProgramPart::sizeKb, 600).file());
        assertEquals(parts.size(), SetupPace.at(parts, ProgramPart::sizeKb, 1_000).part());
    }

    @Test
    void has_isFalseOnlyForWhatWasLeftOut() {
        final InstalledCopy copy = new InstalledCopy(ProgramParts.without(ProgramParts.AUTODECK,
                ProgramParts.usual(ProgramParts.AUTODECK)), "", 8);
        assertFalse(copy.has(ProgramParts.ASSIST));
        assertTrue(copy.has(ProgramParts.BLOCKS));
        assertTrue(InstalledCopy.WHOLE.has(ProgramParts.ASSIST));
    }
}
