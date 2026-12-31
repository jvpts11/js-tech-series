/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.network;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.network.HallDrawing.Row;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HallDrawingTest {

    private static final String SERVER = "jsc:compute_server";

    @Test
    void runsAt_isWhatTheHeatLeaves() {
        final Shape rack = rack(new Drawing(Drawing.Kind.HALL, "Hall"), 4, 620);

        assertEquals(2_480, HallDrawing.heat(rack));
        assertEquals(1_000, HallDrawing.sheds(rack));
        assertTrue(HallDrawing.tooHot(rack));
        assertEquals(40, HallDrawing.runsAt(rack));
    }

    @Test
    void cooling_countsWhatTheUnitsDrawThemselves() {
        final Shape rack = rack(new Drawing(Drawing.Kind.HALL, "Hall"), 4, 620);

        assertEquals(2, HallDrawing.cooling(rack, 1_500, 40));
        assertTrue(HallDrawing.mount(rack, new Row(0, 1, 40, 1_500, true, "jsc:cooling_unit", "")));
        assertEquals(1, HallDrawing.cooling(rack, 1_500, 40));
        assertTrue(HallDrawing.mount(rack, new Row(0, 1, 40, 1_500, true, "jsc:cooling_unit", "")));
        assertEquals(0, HallDrawing.cooling(rack, 1_500, 40));
        assertEquals(100, HallDrawing.runsAt(rack));
    }

    @Test
    void mount_goesInTheFirstRowsItFits() {
        final Shape rack = rack(new Drawing(Drawing.Kind.HALL, "Hall"), 6, 100);
        HallDrawing.unmount(rack, HallDrawing.at(rack, 2));

        assertTrue(HallDrawing.mount(rack, new Row(0, 2, 50, 0, true, "jsc:drive_shelf", "")));
        assertEquals(6, HallDrawing.rows(rack).getLast().row());
        assertTrue(HallDrawing.mount(rack, new Row(0, 1, 50, 0, true, SERVER, "back room")));
        assertEquals("back room", HallDrawing.at(rack, 2).name());
        assertFalse(HallDrawing.mount(rack, new Row(0, 1, 50, 0, true, SERVER, "")));
        assertEquals(8, HallDrawing.taken(rack));
    }

    @Test
    void toMake_isOnlyWhatIsDrawn() {
        final Drawing drawing = new Drawing(Drawing.Kind.HALL, "Hall");
        final Shape there = rack(drawing, 2, 100);
        there.say(HallDrawing.DRAWN, "");
        HallDrawing.mount(there, new Row(0, 1, 40, 1_500, true, "jsc:cooling_unit", ""));
        rack(drawing, 4, 620);

        assertEquals(Map.of("jsc:server_rack", 1, SERVER, 4, "jsc:cooling_unit", 1), HallDrawing.toMake(drawing));
        assertEquals(2_720, HallDrawing.watts(drawing));
    }

    @Test
    void route_goesRoundTheBoxesInBetween() {
        final Drawing drawing = new Drawing(Drawing.Kind.NETWORK, "Net");
        final Shape top = box(drawing, 178, 8, 44, 28);
        final Shape between = box(drawing, 150, 80, 100, 42);
        final Shape low = box(drawing, 150, 180, 100, 42);
        final Shape beside = box(drawing, 280, 80, 80, 42);
        final List<Shape> all = List.of(top, between, low, beside);

        assertArrayEquals(new float[] {200, 36, 200, 80}, NetworkRoutes.of(top, between, all));
        assertArrayEquals(new float[] {209, 20, 320, 20, 320, 80}, NetworkRoutes.of(top, beside, all));
        final float[] round = NetworkRoutes.of(top, low, all);
        for (int i = 0; i + 3 < round.length; i += 2) {
            assertFalse(crosses(between, round, i) || crosses(beside, round, i));
        }
        assertEquals(180, round[round.length - 1]);
    }

    private static boolean crosses(final Shape box, final float[] way, final int i) {
        return Math.min(way[i], way[i + 2]) < box.x() + box.w() && Math.max(way[i], way[i + 2]) > box.x()
                && Math.min(way[i + 1], way[i + 3]) < box.y() + box.h() && Math.max(way[i + 1], way[i + 3]) > box.y();
    }

    private static Shape box(final Drawing drawing, final int x, final int y, final int w, final int h) {
        final Shape out = drawing.add(NetworkDrawing.BOX, x, y).say(NetworkDrawing.ALONE, h < 30 ? "1" : "");
        out.size(w, h);
        return out;
    }

    private static Shape rack(final Drawing drawing, final int servers, final int watts) {
        final Shape out = drawing.add(HallDrawing.RACK, 0, 0).say(HallDrawing.ITEM, "jsc:server_rack")
                .say(HallDrawing.BASE, "1000").say(HallDrawing.DRAWN, "1");
        for (int i = 0; i < servers; i++) {
            HallDrawing.mount(out, new Row(0, 1, watts, 0, false, SERVER, ""));
        }
        return out;
    }
}
