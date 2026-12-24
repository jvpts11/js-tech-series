/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.fs.StoredFile;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A text kept in as many files as it needs, each one but the last full. */
class FilePartsTest {

    /* A character that takes two units, which no file may be cut through. */
    private static final String WIDE = "\uD83D\uDCBE";

    @Test
    void of_keepsAShortTextInOneFile() {
        assertEquals(List.of("a set"), FileParts.of("a set"));
        assertEquals(List.of(""), FileParts.of(""));
        assertFalse(FileParts.full("a set"));
    }

    @Test
    void of_splitsALongTextIntoFilesThatHoldItAll() {
        final String text = "0123456789".repeat(StoredFile.MOST_CHARS / 4);
        final List<String> parts = FileParts.of(text);
        assertEquals(3, parts.size());
        assertEquals(text, String.join("", parts));
        for (int i = 0; i < parts.size(); i++) {
            assertTrue(parts.get(i).length() <= StoredFile.MOST_CHARS);
            assertEquals(i < parts.size() - 1, FileParts.full(parts.get(i)));
        }
    }

    @Test
    void of_neverCutsACharacterInTwo() {
        final String text = "x".repeat(StoredFile.MOST_CHARS - 1) + WIDE + "end";
        final List<String> parts = FileParts.of(text);
        assertEquals(StoredFile.MOST_CHARS - 1, parts.getFirst().length());
        assertTrue(FileParts.full(parts.getFirst()));
        assertEquals(WIDE + "end", parts.getLast());
    }

    @Test
    void pathOf_numbersTheFilesAfterTheFirst() {
        assertEquals("/data/shop_4.bkp", FileParts.pathOf("/data/shop_4.bkp", 0));
        assertEquals("/data/shop_4.bkp.2", FileParts.pathOf("/data/shop_4.bkp", 1));
        assertEquals("/data/shop_4.bkp.3", FileParts.pathOf("/data/shop_4.bkp", 2));
    }
}
