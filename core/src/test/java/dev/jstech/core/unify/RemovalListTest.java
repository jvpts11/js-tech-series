/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class RemovalListTest {

    @Test
    void write_isReadBackAsItWas() {
        final RemovalList list = RemovalList.NONE.with(Map.of("othermod:tin_ingot", "jscore:tin_ingot"));

        assertEquals(list, RemovalList.read(list.write()));
    }

    @Test
    void read_leavesOutWhatCouldLoseAnItemAndSaysWhy() {
        final RemovalList list = RemovalList.read("""
                {"removed": {
                  "othermod:tin_ingot": "jscore:tin_ingot",
                  "othermod:copper_dust": "anothermod:copper_dust",
                  "minecraft:stone": "jscore:tin_ingot",
                  "jscore:tin_dust": "minecraft:stone",
                  "othermod:nameless": "tin",
                  "othermod:number": 4
                }}
                """);

        assertEquals(Map.of("othermod:tin_ingot", "jscore:tin_ingot"), list.removed());
        assertEquals(5, list.faults().size(), list.faults().toString());
        assertTrue(list.faults().stream().anyMatch(fault -> fault.startsWith("othermod:copper_dust: it leads to")));
    }

    @Test
    void read_ofAFileThatIsNoListTakesNothingOut() {
        assertTrue(RemovalList.read("not a list").removed().isEmpty());
        assertTrue(RemovalList.read("{}").removed().isEmpty());
        assertEquals(1, RemovalList.read("[]").faults().size());
    }

    @Test
    void with_keepsWhatWasOnItAlready() {
        final RemovalList one = RemovalList.NONE.with(Map.of("a:x", "jscore:x"));

        assertEquals(Map.of("a:x", "jscore:x", "b:y", "minecraft:y"), one.with(Map.of("b:y", "minecraft:y")).removed());
    }
}
