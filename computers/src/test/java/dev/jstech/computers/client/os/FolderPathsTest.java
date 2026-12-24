/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FolderPathsTest {

    @Test
    void from_startsAtTheFolderAndNotAtTheTopOfTheDisk() {
        assertEquals("progs/notes/todo.txt", FolderPaths.from("progs", "notes/todo.txt"));
    }

    @Test
    void from_startsAtTheTopWhenThatIsWhereTheWindowIs() {
        assertEquals("notes/todo.txt", FolderPaths.from("", "notes/todo.txt"));
    }

    @Test
    void from_goesUpForTwoDotsAndNowhereForOne() {
        assertEquals("docs/todo.txt", FolderPaths.from("progs", ".././docs/todo.txt"));
    }

    @Test
    void from_neverLeavesTheDriveItIsOn() {
        assertEquals("media:42/todo.txt", FolderPaths.from("media:42/old", "../../../todo.txt"));
    }

    @Test
    void from_takesAFolderWithItsLastSlashLeftOn() {
        assertEquals("progs/notes", FolderPaths.from("progs", "notes/"));
    }
}
