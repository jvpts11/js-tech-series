/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KeptFieldsTest {

    private static final int ROOM = 200;

    @Test
    void read_givesBackWhatWasWritten() {
        final KeptFields back = KeptFields.read(new KeptFields().put("path", "C:\\pictures\\cat.pix")
                .put("text", "one\ntwo\tthree\n").put("zoom", 3).put("dirty", true).put("empty", "").write(ROOM));
        assertEquals("C:\\pictures\\cat.pix", back.get("path"));
        assertEquals("one\ntwo\tthree\n", back.get("text"));
        assertEquals(3, back.number("zoom", 0));
        assertTrue(back.on("dirty"));
        assertTrue(back.has("empty"));
    }

    @Test
    void read_ofWhatNobodyWroteHasNothing() {
        assertFalse(KeptFields.read("").has("path"));
        assertFalse(KeptFields.read("C:\\work\nmain.sgs").has("path"));
        assertFalse(KeptFields.read("path\tnine\nC:\\").has("path"));
        assertEquals(7, KeptFields.read("").number("zoom", 7));
    }

    @Test
    void read_stopsAtAFieldCutShort() {
        final String written = new KeptFields().put("path", "a.pix").put("image", "abcdef").write(ROOM);
        final KeptFields back = KeptFields.read(written.substring(0, written.length() - 2));
        assertEquals("a.pix", back.get("path"));
        assertFalse(back.has("image"));
    }

    @Test
    void write_leavesOutWhatDoesNotFitAndKeepsTheRest() {
        final KeptFields back = KeptFields.read(new KeptFields().put("path", "a.pix").put("image", "x".repeat(ROOM))
                .put("zoom", 2).write(40));
        assertEquals("a.pix", back.get("path"));
        assertFalse(back.has("image"));
        assertEquals(2, back.number("zoom", 0));
    }

    @Test
    void put_refusesANameOfTwoLines() {
        assertThrows(IllegalArgumentException.class, () -> new KeptFields().put("a\nb", "x"));
    }
}
