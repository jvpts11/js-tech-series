/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class JsonWriterTest {

    @Test
    void write_writesTextNumbersTruthsAndNothing() {
        assertEquals("\"iron\"", JsonWriter.write("iron"));
        assertEquals("3", JsonWriter.write(3));
        assertEquals("3", JsonWriter.write(3.0));
        assertEquals("2.5", JsonWriter.write(2.5));
        assertEquals("true", JsonWriter.write(true));
        assertEquals("null", JsonWriter.write(null));
    }

    @Test
    void write_escapesWhatJsonEscapes() {
        assertEquals("\"say \\\"hi\\\"\\n\\\\\"", JsonWriter.write("say \"hi\"\n\\"));
    }

    @Test
    void write_writesListsMapsAndObjectsByTheirFields() {
        final Values.ListValue list = new Values.ListValue();
        list.items().add("a");
        list.items().add(1);
        final Values.MapValue map = new Values.MapValue();
        map.entries().put("items", list);
        map.entries().put("ok", true);
        final Values.Obj item = new Values.Obj("Item");
        item.set("Name", "Iron");
        item.set("Count", 64);

        assertEquals("[\"a\",1]", JsonWriter.write(list));
        assertEquals("{\"items\":[\"a\",1],\"ok\":true}", JsonWriter.write(map));
        assertEquals("{\"Name\":\"Iron\",\"Count\":64}", JsonWriter.write(item));
    }

    @Test
    void write_refusesAValueThatHoldsItself() {
        final Values.ListValue list = new Values.ListValue();
        list.items().add(list);

        assertThrows(JsonWriter.TooDeep.class, () -> JsonWriter.write(list));
    }
}
