/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OpenPagesTest {

    private static final int ROOM = 20_000;

    @Test
    void read_givesBackWhatWasWritten() {
        final OpenPages open = new OpenPages(List.of(
                page("C:\\Users\\Public\\Desktop\\help.txt", "help.txt", true, "First line\nSecond\tline\n"),
                page("", "untitled.txt", true, ""),
                page("notes.txt", "notes.txt", false, "3\t1\nlike a head\n")), 2);
        assertEquals(open, OpenPages.read(open.write(ROOM)));
    }

    @Test
    void write_tellsThePageInFrontAndTheUnsavedBeforeTheRest() {
        final OpenPages open = new OpenPages(List.of(page("saved.txt", "saved.txt", false, "s".repeat(100)),
                page("", "unsaved.txt", true, "u".repeat(100)), page("front.txt", "front.txt", false,
                "f".repeat(100))), 2);
        final OpenPages back = OpenPages.read(open.write(400));
        assertEquals(3, back.pages().size());
        assertEquals("f".repeat(100), back.pages().get(2).text());
        assertEquals("u".repeat(100), back.pages().get(1).text());
        assertNull(back.pages().get(0).text(), "the saved one is read from its file");
        assertEquals("saved.txt", back.pages().get(0).path());
    }

    @Test
    void write_neverRunsPastItsRoom() {
        final OpenPages open = new OpenPages(List.of(page("a.txt", "a.txt", true, "x".repeat(5_000)),
                page("b.txt", "b.txt", true, "y".repeat(5_000))), 0);
        for (final int room : new int[] {0, 10, 60, 5_100, 9_999, 10_200}) {
            assertTrue(open.write(room).length() <= room, "in " + room);
        }
    }

    @Test
    void write_tellsEachPageByItself() {
        final String one = new OpenPages(List.of(page("a.txt", "a.txt", true, "one"), page("b.txt", "b.txt", true,
                "two")), 0).write(ROOM);
        final String other = new OpenPages(List.of(page("a.txt", "a.txt", true, "one"), page("b.txt", "b.txt", true,
                "two and more")), 0).write(ROOM);
        final Map<String, String> before = KeptFields.of(one);
        final Map<String, String> after = KeptFields.of(other);
        final List<String> changed = after.keySet().stream()
                .filter(name -> !after.get(name).equals(before.get(name))).toList();
        assertEquals(1, changed.size(), "only what is written on the second page: " + changed);
    }

    @Test
    void read_takesWhatNoEditorWroteForNoPages() {
        assertEquals(0, OpenPages.read("").pages().size());
        assertEquals(0, OpenPages.read("C:\\Users\nhelp.txt").pages().size());
        assertEquals(0, OpenPages.read("2\t0\nshort").pages().size());
    }

    private static OpenPages.Page page(final String path, final String name, final boolean changed,
                                       final String text) {
        return new OpenPages.Page(path, name, 1, 2, 0, changed, text);
    }
}
