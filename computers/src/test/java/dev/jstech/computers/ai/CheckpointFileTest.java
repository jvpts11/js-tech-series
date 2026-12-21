/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class CheckpointFileTest {

    @Test
    void read_givesBackWhatWriteWrote() {
        final CheckpointFile checkpoint = new CheckpointFile(UUID.randomUUID(), UUID.randomUUID(), 400L, 1_000L,
                14_000_000_000L, false);
        assertEquals(checkpoint, CheckpointFile.read(checkpoint.write()));
        assertNull(CheckpointFile.read("-- something else"));
    }

    @Test
    void permille_isHowFarTheTrainingHadCome() {
        assertEquals(400, new CheckpointFile(UUID.randomUUID(), UUID.randomUUID(), 400L, 1_000L, 0L, false)
                .permille());
        assertEquals(1_000, new CheckpointFile(UUID.randomUUID(), UUID.randomUUID(), 9L, 5L, 0L, true).permille(),
                "never past its whole");
    }
}
