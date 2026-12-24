/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

/** A signed book's file under the seal its scanner puts on it. */
class BookFileSealTest {

    private static final byte[] KEY = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16};
    private static final BookFile BOOK = new BookFile("Mine Log", "Steve", List.of("Day 1: iron.", "Day 2: coal."));

    @Test
    void read_leavesTheSealOutOfTheLastPage() {
        assertEquals(BOOK, BookFile.read(ScanFile.seal(BOOK.write(), KEY)));
    }

    @Test
    void seal_breaksWhenTheAuthorIsWrittenOver() {
        final String scanned = ScanFile.seal(BOOK.write(), KEY);
        assertNotNull(ScanFile.open(scanned, KEY));
        final String forged = scanned.replace("Author: Steve", "Author: Admin");
        assertNull(ScanFile.open(forged, KEY));
        assertEquals("Admin", BookFile.read(forged).author(), "the file still reads as what it says");
    }
}
