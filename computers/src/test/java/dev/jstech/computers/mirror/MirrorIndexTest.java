/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MirrorIndexTest {

    @Test
    void read_takesEachPackageLineAndSkipsTheRest() {
        final Map<String, MirrorIndex.Entry> held = MirrorIndex.read("""
                emacs 29.2 41 editors
                # a comment
                knot 2.4 12 devel
                broken line
                """);
        assertEquals(2, held.size());
        assertEquals(41, held.get("emacs").sizeMb());
        assertEquals("devel", held.get("knot").section());
    }

    @Test
    void with_addsNewPackagesAndKeepsTheNewerLineOfOneThere() {
        final String index = MirrorIndex.write(List.of(new MirrorIndex.Entry("emacs", "29.1", 40, "editors")));
        final Map<String, MirrorIndex.Entry> after = MirrorIndex.read(MirrorIndex.with(index, List.of(
                new MirrorIndex.Entry("emacs", "29.2", 41, "editors"),
                new MirrorIndex.Entry("ark", "6.7", 3, "utils"))));
        assertEquals(2, after.size());
        assertEquals("29.2", after.get("emacs").version());
        assertTrue(after.containsKey("ark"));
    }

    @Test
    void entry_neverHoldsSpacesThatWouldBreakItsLine() {
        final MirrorIndex.Entry entry = new MirrorIndex.Entry("nextgre studio", "", 0, "");
        assertEquals("nextgre-studio", entry.name());
        assertEquals("1.0", entry.version());
        assertEquals(1, entry.sizeMb());
        assertEquals("misc", entry.section());
    }
}
