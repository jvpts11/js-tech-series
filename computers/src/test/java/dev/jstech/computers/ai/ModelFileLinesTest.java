/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class ModelFileLinesTest {

    private static final String KNOWS = "knows=minecraft:diamond,10000,1,generates";

    @Test
    void write_aNameOfSeveralLinesTeachesTheModelNothing() {
        final ModelFile model = ModelFile.create(new UUID(0L, 1L), "gems\n" + KNOWS, "gem\r\n" + KNOWS,
                "cyan\n" + KNOWS, Architecture.TRANSFORMER, 1_000L, 4_096L);
        final ModelFile read = ModelFile.read(model.write());
        assertNotNull(read);
        assertFalse(read.trained(), "nothing in a name is something it knows");
        assertEquals("gems " + KNOWS, read.name(), "the name is kept on one line");
    }
}
