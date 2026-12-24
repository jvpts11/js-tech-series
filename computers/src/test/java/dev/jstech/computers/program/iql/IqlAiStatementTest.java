/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class IqlAiStatementTest {

    @Test
    void load_leavesTheWindowToTheNetworkUnlessItIsSaid() {
        final IqlAiStatement load = IqlAiStatement.parse("LOAD MODEL 'gold-gan-v3' ON ai-4");
        assertEquals(IqlAiStatement.Verb.LOAD, load.verb());
        assertEquals("ai-4", load.machine());
        assertEquals(0L, load.quantity());
        assertEquals("LOAD MODEL 'gold-gan-v3' ON ai-4", load.said());
    }

    @Test
    void load_readsTheWindowItAsksFor() {
        final IqlAiStatement load = IqlAiStatement.parse("load gold on 'ai-4' window 600000;");
        assertEquals("gold", load.model());
        assertEquals(600_000L, load.quantity());
        assertEquals("LOAD MODEL 'gold' ON ai-4 WINDOW 600000", load.said());
        assertEquals(load, IqlAiStatement.parse(load.said()), "what the log says reads back as the same");
    }

    @Test
    void load_refusesAWindowThatIsNoCountOfTokens() {
        assertThrows(IqlError.class, () -> IqlAiStatement.parse("LOAD MODEL 'gold' ON ai-4 WINDOW"));
        assertThrows(IqlError.class, () -> IqlAiStatement.parse("LOAD MODEL 'gold' ON ai-4 WINDOW wide"));
        assertThrows(IqlError.class, () -> IqlAiStatement.parse("LOAD MODEL 'gold' ON ai-4 WINDOW 0"));
        assertThrows(IqlError.class, () -> IqlAiStatement.parse("LOAD MODEL 'gold' ON ai-4 WINDOW 600000 now"));
    }

    @Test
    void unload_takesNoWindow() {
        assertThrows(IqlError.class, () -> IqlAiStatement.parse("UNLOAD MODEL 'gold' FROM ai-4 WINDOW 600000"));
    }
}
