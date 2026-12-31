/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DrawingTest {

    @Test
    void read_givesBackWhatWasWritten() {
        final Drawing drawing = drawn();

        final Drawing back = Drawing.read(drawing.write());

        assertNotNull(back);
        assertEquals(drawing.write(), back.write());
        assertEquals("Steel works", back.title());
        assertEquals(List.of("item|minecraft:coal 1", "word|a prayer 2"), back.shape(1).list("takes"));
        assertEquals("One line.\nAnother \\ one.", back.shape(2).says("words"));
        assertEquals("1", back.choice("loads_new", ""));
    }

    @Test
    void remove_takesTheLinesToAShapeWithIt() {
        final Drawing drawing = drawn();

        drawing.remove(drawing.shape(2));

        assertEquals(1, drawing.shapes().size());
        assertTrue(drawing.lines().isEmpty());
    }

    @Test
    void read_whatIsNoDrawing_isNull() {
        assertNull(Drawing.read(""));
        assertNull(Drawing.read("visual paradox 1\nkind sculpture\n"));
        assertNull(Drawing.read("SELECT * FROM orders;\n"));
    }

    @Test
    void code_opensToTheSameDrawing() {
        final String code = DrawingCode.of(drawn());

        final Drawing back = DrawingCode.read("  " + code.substring(0, 20) + "\n" + code.substring(20) + " ");

        assertNotNull(back);
        assertEquals(drawn().write(), back.write());
        assertNull(DrawingCode.read("VPX1-this is no code"));
        assertNull(DrawingCode.read(code.substring(5)));
        assertNull(DrawingCode.read(code.substring(0, code.length() / 2)));
    }

    @Test
    void free_isAPlaceWithNothingOnIt() {
        final Drawing drawing = new Drawing(Drawing.Kind.PLAN, "x");
        for (int i = 0; i < 12; i++) {
            final int[] at = drawing.free(98, 55, 380);
            drawing.add("step", at[0], at[1]).size(98, 55);
        }

        for (final Drawing.Shape one : drawing.shapes()) {
            for (final Drawing.Shape other : drawing.shapes()) {
                assertTrue(one == other || one.x() + one.w() <= other.x() || other.x() + other.w() <= one.x()
                        || one.y() + one.h() <= other.y() || other.y() + other.h() <= one.y());
            }
        }
    }

    private static Drawing drawn() {
        final Drawing out = new Drawing(Drawing.Kind.PLAN, "Steel works");
        out.about("for the server hall");
        out.choose("loads_new", "1");
        out.add("step", 72, 202).say("machine", "jsindustrial:coke_oven")
                .list("takes", List.of("item|minecraft:coal 1", "word|a prayer 2"));
        out.add("note", 200, 20).say("words", "One line.\nAnother \\ one.");
        out.join(new Drawing.Line(1, 2, "link", "by hand"));
        return out;
    }
}
