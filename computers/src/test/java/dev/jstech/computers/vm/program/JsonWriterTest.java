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

    private static String written(final Object value) {
        return JsonWriter.write(value, letters -> { });
    }

    @Test
    void write_writesTextNumbersTruthsAndNothing() {
        assertEquals("\"iron\"", written("iron"));
        assertEquals("3", written(3));
        assertEquals("3", written(3.0));
        assertEquals("2.5", written(2.5));
        assertEquals("true", written(true));
        assertEquals("null", written(null));
    }

    @Test
    void write_escapesWhatJsonEscapes() {
        assertEquals("\"say \\\"hi\\\"\\n\\\\\"", written("say \"hi\"\n\\"));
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

        assertEquals("[\"a\",1]", written(list));
        assertEquals("{\"items\":[\"a\",1],\"ok\":true}", written(map));
        assertEquals("{\"Name\":\"Iron\",\"Count\":64}", written(item));
    }

    @Test
    void write_refusesAValueThatHoldsItself() {
        final Values.ListValue list = new Values.ListValue();
        list.items().add(list);

        assertThrows(JsonWriter.TooDeep.class, () -> written(list));
    }

    @Test
    void write_stopsAValueSharedTooOftenOnceThereIsNoRoom() {
        final Heap heap = new Heap(1L << 20);
        Values.ListValue shared = new Values.ListValue();
        shared.items().add(1);
        for (int i = 0; i < 40; i++) {
            final Values.ListValue twice = new Values.ListValue();
            twice.items().add(shared);
            twice.items().add(shared);
            shared = twice;
        }
        final Values.ListValue all = shared;

        final Halt halt = assertThrows(Halt.class,
                () -> JsonWriter.write(all, letters -> heap.fitsText(letters, 7)));

        assertEquals(Halt.Reason.OUT_OF_MEMORY, halt.reason());
    }
}
