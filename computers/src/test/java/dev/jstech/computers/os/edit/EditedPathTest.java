/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Where a name an editor asks the machine for its file by leads, and how the editor shows it. */
class EditedPathTest {

    @Test
    void beside_aNameTypedInAnEditorIsANeighbourOfTheOpenFileOnItsOwnDrive() {
        assertEquals("media:12/notes/b.txt", EditedPath.beside("media:12/notes/a.txt", "b.txt"));
        assertEquals("media:12/b.txt", EditedPath.beside("media:12/a.txt", "b.txt"));
        assertEquals("ssh@server:etc/passwd", EditedPath.beside("ssh@server:etc/hosts", "passwd"));
        assertEquals("live:/etc/hosts", EditedPath.beside("live:/etc/fstab", "hosts"));
        assertEquals("src/b.sg", EditedPath.beside("src/a.sg", "b.sg"));
    }

    @Test
    void beside_aNameFromTheRootIsAtTheRootOfTheSameDrive() {
        assertEquals("media:12/b.txt", EditedPath.beside("media:12/notes/a.txt", "/b.txt"));
        assertEquals("live:/etc/hosts", EditedPath.beside("live:/root/notes.txt", "/etc/hosts"));
        assertEquals("/etc/hosts", EditedPath.beside("home/player/a.txt", "/etc/hosts"));
    }

    @Test
    void shown_isThePathWithoutWhatSaysWhoseFilesItIsOf() {
        assertEquals("notes/a.txt", EditedPath.shown("media:12/notes/a.txt"));
        assertEquals("/etc/fstab", EditedPath.shown("live:/etc/fstab"));
        assertEquals("pc-7/docs/a.txt", EditedPath.shown("net:pc-7/docs/a.txt"));
        assertEquals("/odd/na:me", EditedPath.shown("/odd/na:me"), "a colon inside a name is part of the name");
    }
}
