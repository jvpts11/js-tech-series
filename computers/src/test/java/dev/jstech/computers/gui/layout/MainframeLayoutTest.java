/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.core.gui.layout.GuiLayout;
import java.util.List;
import org.junit.jupiter.api.Test;

class MainframeLayoutTest {

    @Test
    void layout_isClean() {
        final GuiLayout l = MainframeLayout.layout();
        assertTrue(l.isClean(), () -> "overlaps " + l.overlaps() + ", out of bounds " + l.outOfBounds());
        assertTrue(l.zeroSizedSolids().isEmpty(), () -> "zero-sized " + l.zeroSizedSolids());
    }

    @Test
    void layout_seatsEachSlotWhereItsPartIsDrawn() {
        final AssemblyGeometry geo = MainframeLayout.geometry();
        final GuiLayout l = MainframeLayout.layout();
        assertEquals(at(geo.seat(SeatKind.BOARD)), l.slotAt("mobo"));
        assertEquals(at(geo.seat(SeatKind.PSU)), l.slotAt("psu"));
        assertEquals(at(geo.seats(SeatKind.CPU).get(3)), l.slotAt("cpu_3"));
        assertEquals(at(geo.seats(SeatKind.RAM).get(7)), l.slotAt("ram_7"));
        assertEquals(at(geo.seats(SeatKind.CARD).get(5)), l.slotAt("gpu_5"));
        assertEquals(at(geo.seats(SeatKind.DISK).get(3)), l.slotAt("disk_3"));
        assertEquals(new GuiLayout.SlotPosition(AssemblyGeometry.INVENTORY_X, geo.inventoryY()), l.playerInventoryAt());
    }

    @Test
    void geometry_carriesTheOperationsStripUnderTheCase() {
        final AssemblyGeometry geo = MainframeLayout.geometry();
        final AssemblyGeometry.Box ops = geo.operations();
        assertTrue(ops != null && ops.y() >= geo.caseBox().y() + geo.caseBox().h(), "the strip sits under the case");
        assertTrue(ops.y() + ops.h() <= geo.inventoryY(), "the strip ends above the inventory");
    }

    @Test
    void mainPartition_isTheOneThatStillHasAProcessor() {
        final AssemblyGeometry geo = MainframeLayout.geometry();
        final List<Integer> left = geo.seats(AssemblyGeometry.SeatKind.CPU).stream()
                .filter(seat -> MainframeLayout.partitionFrames(geo, 0).getFirst().x() + 1 <= seat.x()
                        && seat.x() < MainframeLayout.partitionFrames(geo, 1).getFirst().x())
                .map(AssemblyGeometry.Seat::index).toList();
        assertEquals(0, MainframeLayout.mainPartition(geo, seat -> true));
        assertEquals(0, MainframeLayout.mainPartition(geo, left::contains));
        assertEquals(1, MainframeLayout.mainPartition(geo, seat -> !left.contains(seat)));
        assertEquals(0, MainframeLayout.mainPartition(geo, seat -> false));
    }

    @Test
    void standsBy_wantsAProcessorAndMemoryInTheOtherPartition() {
        final AssemblyGeometry geo = MainframeLayout.geometry("hyperdome");
        final AssemblyGeometry.Box second = MainframeLayout.partitionFrames(geo, 1).getLast();
        final List<Integer> secondsMemory = geo.seats(SeatKind.RAM).stream().filter(seat -> holds(second, seat))
                .map(Seat::index).toList();
        assertFalse(MainframeLayout.standsBy(geo, seat -> false, seat -> false), "nothing in it");
        assertFalse(MainframeLayout.standsBy(geo, seat -> true, seat -> !secondsMemory.contains(seat)),
                "no memory for the second");
        assertTrue(MainframeLayout.standsBy(geo, seat -> true, secondsMemory::contains));
    }

    @Test
    void partitionFrames_splitTheSocketsAndBanksInHalvesThatNeverCross() {
        final AssemblyGeometry geo = MainframeLayout.geometry("hyperdome");
        final List<AssemblyGeometry.Box> mainframe = MainframeLayout.partitionFrames(geo, 0);
        final List<AssemblyGeometry.Box> standby = MainframeLayout.partitionFrames(geo, 1);
        assertEquals(2, mainframe.size(), "a frame round the sockets and one round the banks");
        assertEquals(2, standby.size());
        int inside = 0;
        for (final SeatKind kind : new SeatKind[] {SeatKind.CPU, SeatKind.RAM}) {
            for (final Seat seat : geo.seats(kind)) {
                final boolean inFirst = mainframe.stream().anyMatch(box -> holds(box, seat));
                final boolean inSecond = standby.stream().anyMatch(box -> holds(box, seat));
                assertTrue(inFirst != inSecond, "each seat belongs to one partition: " + seat);
                inside += inFirst ? 1 : 0;
            }
        }
        assertEquals((geo.seats(SeatKind.CPU).size() + geo.seats(SeatKind.RAM).size()) / 2, inside,
                "the partitions halve the board");
        for (final AssemblyGeometry.Box a : mainframe) {
            for (final AssemblyGeometry.Box b : standby) {
                assertTrue(a.x() + a.w() <= b.x() || b.x() + b.w() <= a.x() || a.y() + a.h() <= b.y()
                        || b.y() + b.h() <= a.y(), "the frames meet without crossing: " + a + " " + b);
            }
        }
    }

    private static boolean holds(final AssemblyGeometry.Box box, final Seat seat) {
        return seat.x() >= box.x() && seat.y() >= box.y() && seat.x() + 16 <= box.x() + box.w()
                && seat.y() + 16 <= box.y() + box.h();
    }

    private static GuiLayout.SlotPosition at(final Seat seat) {
        return new GuiLayout.SlotPosition(seat.x(), seat.y());
    }
}
