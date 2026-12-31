/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IqlRefusalWordingTest {

    @Test
    void tryParse_aNameAfterOnIsToldHowANetworkIsNamed() {
        final String said = refusal("QUERY items ON 'Old Iron' LIMIT 5");
        assertTrue(said.contains("ON NETWORK 'Old Iron'"), said);
        // It names the word that was written, never one that was not.
        assertFalse(said.contains("FOR is said"), said);
    }

    @Test
    void tryParse_aFetchWithNoRequestAfterItIsToldWhatItGoesInFrontOf() {
        for (final String statement : new String[] {"LOCK FETCH 300 cobblestone", "FETCH 300 cobblestone"}) {
            final String said = refusal(statement);
            assertTrue(said.contains("FETCH brings"), statement + ": " + said);
            assertFalse(said.contains("unknown verb"), statement + ": " + said);
        }
    }

    @Test
    void tryParse_aFetchInFrontOfARequestIsStillAComposedOperation() {
        final IqlParseResult parsed = IqlParser.tryParse("FETCH CRAFT 64 torch FROM NETWORK 'Base B'");
        assertTrue(parsed.ok() && parsed.isRequest(), () -> String.valueOf(parsed.error()));
    }

    private static String refusal(final String statement) {
        final IqlParseResult parsed = IqlParser.tryParse(statement);
        assertFalse(parsed.ok(), statement + " is refused");
        return parsed.error().english();
    }
}
