/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.Test;

/** That a file which says what it weighs never weighs less than the text it is written in. */
class StoredFileWeightTest {

    private static final UUID ID = UUID.fromString("3b1f6a52-0000-4000-8000-0000000000a1");
    private static final String PADDING = "x".repeat(4_000);

    @Test
    void byteSize_ofABackupThatClaimsNothingIsItsText() {
        final String content = new BackupFile(ID, 0L).write();
        assertEquals(content.length(), new StoredFile("night.bak", FileType.BAK, content).byteSize());
    }

    @Test
    void byteSize_ofABackupIsWhatItNamesWhenThatIsMore() {
        assertEquals(1L << 30, new StoredFile("night.bak", FileType.BAK,
                new BackupFile(ID, 1L << 30).write()).byteSize());
    }

    @Test
    void byteSize_ofADatabaseFilePaddedByHandCountsThePadding() {
        final String content = new DatabaseFile(ID, "shop", DatabaseFile.Kind.DATA, 0L).write() + PADDING;
        assertEquals(content.length(), new StoredFile("shop.txt", FileType.TXT, content).byteSize());
    }

    @Test
    void byteSize_ofADatabaseFileIsWhatTheEngineWroteWhenThatIsMore() {
        final String content = new DatabaseFile(ID, "shop", DatabaseFile.Kind.DATA, 1L << 20).write();
        assertEquals(1L << 20, new StoredFile("shop.txt", FileType.TXT, content).byteSize());
    }
}
