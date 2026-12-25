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
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.fs.FsPaths;
import java.util.List;
import org.junit.jupiter.api.Test;

class StarredFilesTest {

    @Test
    void star_keepsTheOrderAndWhichOfThemAreFolders() {
        final StarredFiles starred = new StarredFiles();
        assertTrue(starred.star(StarredFiles.encode("Documents/v1.2", true)));
        assertTrue(starred.star(StarredFiles.encode("Documents/Makefile", false)));
        assertTrue(starred.star(StarredFiles.encode("Documents/v1.2", true)));
        assertEquals(List.of("d|Documents/v1.2", "f|Documents/Makefile"), starred.encoded());
        assertTrue(StarredFiles.folder("d|Documents/v1.2"));
        assertFalse(StarredFiles.folder("f|Documents/Makefile"));
        starred.unstar("Documents/v1.2");
        assertEquals(List.of("f|Documents/Makefile"), starred.encoded());
    }

    @Test
    void star_refusesWhatIsNoPathAndMoreThanItKeeps() {
        final StarredFiles starred = new StarredFiles();
        assertFalse(starred.star("Documents"));
        assertFalse(starred.star("f|"));
        assertFalse(starred.star("f|" + "x".repeat(FsPaths.MAX_PATH_LENGTH + 1)));
        for (int i = 0; i < StarredFiles.MOST; i++) {
            assertTrue(starred.star("f|file" + i));
        }
        assertFalse(starred.star("f|one more"));
        assertTrue(starred.star("d|file0"));
        assertEquals(StarredFiles.MOST, starred.encoded().size());
    }

    @Test
    void setEncoded_readsBackWhatWasKept() {
        final StarredFiles starred = new StarredFiles();
        starred.setEncoded(List.of("d|Music", "nothing", "f|notes.txt"));
        assertEquals(List.of("d|Music", "f|notes.txt"), starred.encoded());
    }
}
