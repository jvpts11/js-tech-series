/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.network.NetworkDrawing.Help;
import dev.jstech.computers.diagram.network.NetworkDrawing.Way;
import java.util.List;
import org.junit.jupiter.api.Test;

class NetworkDrawingTest {

    private static final String FIBRE = "backbone_standard";
    private static final String ETHERNET = "ethernet_standard";

    @Test
    void off_isWhatTheCutLeavesWithNoWayToTheMainframe() {
        final Drawing drawing = network();
        final Way rack = way(drawing, "Rack A");

        final List<Shape> off = NetworkDrawing.off(drawing, List.of(NetworkDrawing.cutFor(drawing, rack)));

        assertEquals(List.of("web-01", "iql-01"), names(off));
        assertEquals(FIBRE, rack.cable());
        assertEquals("granite", nameIn(drawing, rack.parent()));
    }

    /** What hangs from a machine falls with it. */
    @Test
    void off_takesWhatHangsFromWhatFalls() {
        final Drawing drawing = network();
        final Way sub = drawing.of(NetworkDrawing.BOX).stream().filter(one -> nameIn(drawing, one).equals("sub-1"))
                .findFirst().map(box -> wayOf(drawing, box)).orElseThrow();

        assertEquals(List.of("sub-1", "desk-main"), names(NetworkDrawing.off(drawing,
                List.of(NetworkDrawing.cutFor(drawing, sub)))));
        assertEquals("sub-1", nameIn(drawing, way(drawing, "Desks").parent()));
    }

    /** A second way round keeps everybody on. */
    @Test
    void off_withASecondWay_isNobody() {
        final Drawing drawing = network();
        final Shape web = machine(drawing, "web-01");
        final Shape sub = machine(drawing, "sub-1");
        final Line cut = NetworkDrawing.cutFor(drawing, way(drawing, "Rack A"));
        drawing.join(NetworkDrawing.run(sub.id(), web.id(), FIBRE, 24, true));

        assertTrue(NetworkDrawing.off(drawing, List.of(cut)).isEmpty());
    }

    @Test
    void help_isTheShortestRunBackToTheNetwork() {
        final Drawing drawing = network();
        final List<Shape> off = NetworkDrawing.off(drawing, List.of(NetworkDrawing.cutFor(drawing,
                way(drawing, "Rack A"))));

        final Help help = NetworkDrawing.help(drawing, off);

        assertEquals("sub-1", help.from().says(NetworkDrawing.NAME));
        assertEquals("web-01", help.to().says(NetworkDrawing.NAME));
        assertEquals(9, help.blocks());
    }

    @Test
    void arrange_putsNoBoxOnAnother_theMainframeOnTop() {
        final Drawing drawing = network();

        NetworkDrawing.arrange(drawing, 380);

        final List<Shape> boxes = drawing.of(NetworkDrawing.BOX);
        for (final Shape one : boxes) {
            for (final Shape other : boxes) {
                assertTrue(one == other || one.x() + one.w() <= other.x() || other.x() + other.w() <= one.x()
                        || one.y() + one.h() <= other.y() || other.y() + other.h() <= one.y());
            }
        }
        final Shape top = NetworkDrawing.boxOf(drawing, NetworkDrawing.mainframe(drawing));
        assertTrue(boxes.stream().allMatch(one -> one == top || one.y() > top.y()));
    }

    private static Drawing network() {
        final Drawing out = new Drawing(Drawing.Kind.NETWORK, "MainNetwork");
        final Shape main = machine(out, box(out, ""), "granite", 0, "0 64 0");
        final Shape rack = box(out, "Rack A");
        final Shape web = machine(out, rack, "web-01", 1, "30 64 0");
        final Shape iql = machine(out, rack, "iql-01", 1, "31 64 0");
        final Shape sub = machine(out, box(out, ""), "sub-1", 2, "20 64 0");
        final Shape desk = machine(out, box(out, "Desks"), "desk-main", 3, "20 64 40");
        final Shape meeting = out.add(NetworkDrawing.MEETING, 0, 0).say(NetworkDrawing.NODE, "+1");
        out.join(NetworkDrawing.run(main.id(), meeting.id(), FIBRE, 28, false));
        out.join(NetworkDrawing.run(meeting.id(), web.id(), "", 0, false));
        out.join(NetworkDrawing.run(meeting.id(), iql.id(), "", 0, false));
        out.join(NetworkDrawing.run(main.id(), sub.id(), "hbw_standard", 19, false));
        out.join(NetworkDrawing.run(sub.id(), desk.id(), ETHERNET, 39, false));
        return out;
    }

    private static Shape box(final Drawing drawing, final String name) {
        return drawing.add(NetworkDrawing.BOX, 0, 0).say(NetworkDrawing.NAME, name)
                .say(NetworkDrawing.ALONE, name.isEmpty() ? "1" : "");
    }

    private static Shape machine(final Drawing drawing, final Shape box, final String name, final int kind,
                                 final String place) {
        return drawing.add(NetworkDrawing.MACHINE, 0, 0).say(NetworkDrawing.NAME, name)
                .say(NetworkDrawing.KIND, Integer.toString(kind)).say(NetworkDrawing.PLACE, place)
                .say(NetworkDrawing.IN, Integer.toString(box.id()));
    }

    private static Shape machine(final Drawing drawing, final String name) {
        return drawing.of(NetworkDrawing.MACHINE).stream().filter(one -> one.says(NetworkDrawing.NAME).equals(name))
                .findFirst().orElseThrow();
    }

    private static Way way(final Drawing drawing, final String box) {
        return NetworkDrawing.ways(drawing).stream().filter(one -> one.box().says(NetworkDrawing.NAME).equals(box))
                .findFirst().orElseThrow();
    }

    private static Way wayOf(final Drawing drawing, final Shape box) {
        return NetworkDrawing.ways(drawing).stream().filter(one -> one.box() == box).findFirst().orElseThrow();
    }

    private static String nameIn(final Drawing drawing, final Shape box) {
        return NetworkDrawing.in(drawing, box).getFirst().says(NetworkDrawing.NAME);
    }

    private static List<String> names(final List<Shape> all) {
        return all.stream().map(one -> one.says(NetworkDrawing.NAME)).toList();
    }
}
