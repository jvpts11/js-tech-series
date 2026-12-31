/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PosixOptionsTest {

    @Test
    void of_readsLettersTogetherApartAndByTheirLongNames() {
        final PosixOptions together = read("-rf", "box");
        final PosixOptions apart = read("box", "-r", "--force");

        assertTrue(together.has('r') && together.has('f'));
        assertEquals(together, apart);
        assertEquals(List.of("box"), apart.names());
    }

    @Test
    void of_takesWhatStandsAfterTheTwoDashesAsNames() {
        final PosixOptions options = read("-r", "--", "-f");

        assertFalse(options.has('f'));
        assertEquals(List.of("-f"), options.names());
        assertEquals("", options.unknown());
    }

    @Test
    void of_saysTheFirstOptionItDoesNotKnow() {
        assertEquals("z", read("-rz", "-q").unknown());
        assertEquals("--gently", read("--gently").unknown());
        assertEquals(List.of("-"), read("-").names(), "a dash alone is a name, the standard input's");
    }

    private static PosixOptions read(final String... args) {
        return PosixOptions.of(List.of(args), "rf", Map.of("force", 'f', "recursive", 'r'));
    }
}
