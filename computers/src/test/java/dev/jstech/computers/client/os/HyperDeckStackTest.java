/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HyperDeckStackTest {

    private static final String DEFAULT = "on mouseUp\nend mouseUp";

    @Test
    void read_bringsBackTheScriptAndEveryNote() {
        final HyperDeckStack stack = new HyperDeckStack("on mouseUp\n  answer \"a\\b\"\nend mouseUp",
                Map.of("minecraft:torch", "for the mine", "minecraft:chest", "two rows"));
        assertEquals(stack, HyperDeckStack.read(stack.write(), DEFAULT));
    }

    @Test
    void read_keepsTheDefaultScriptOfAFileWithNone() {
        assertEquals(new HyperDeckStack(DEFAULT, Map.of()), HyperDeckStack.read("", DEFAULT));
    }

    @Test
    void write_leavesOutANoteRubbedOut() {
        final HyperDeckStack stack = new HyperDeckStack(DEFAULT, Map.of("minecraft:torch", ""));
        assertEquals(Map.of(), HyperDeckStack.read(stack.write(), DEFAULT).notes());
    }
}
