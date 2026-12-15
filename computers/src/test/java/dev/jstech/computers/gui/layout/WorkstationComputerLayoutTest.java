/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.block.CaseStyle;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import org.junit.jupiter.api.Test;

class WorkstationComputerLayoutTest {

    /* The tallest a tower's screen may be to fit the automatic GUI scale of a 1080p screen, with a case's bays. */
    private static final int TALLEST = 258;

    @Test
    void layout_isCleanInEveryEra() {
        for (final Era era : HardwareEra.SERIES) {
            final GuiLayout l = WorkstationComputerLayout.layout(era, CaseStyle.SOLE.cooling(era));
            assertTrue(l.isClean(), () -> era + ": overlaps " + l.overlaps() + ", out of bounds " + l.outOfBounds());
            assertTrue(l.zeroSizedSolids().isEmpty(), () -> era + ": zero-sized " + l.zeroSizedSolids());
        }
    }

    @Test
    void geometry_seatsTwoProcessorsEightModulesSevenSlotsAndFourDisks() {
        for (final Era era : HardwareEra.SERIES) {
            final AssemblyGeometry geo = WorkstationComputerLayout.geometry(era, CaseStyle.SOLE.cooling(era));
            assertEquals(2, geo.seats(SeatKind.CPU).size(), era + " processors");
            assertEquals(8, geo.seats(SeatKind.RAM).size(), era + " modules");
            assertEquals(7, geo.seats(SeatKind.CARD).size(), era + " slots");
            assertEquals(4, geo.seats(SeatKind.DISK).size(), era + " disks");
            assertTrue(geo.wide(), era + " is drawn on the wide tower");
            assertTrue(geo.height() <= TALLEST, era + " is " + geo.height() + " tall");
        }
    }

    @Test
    void geometry_laysTheSlotsInTwoColumnsOfFourAndThree() {
        final List<Seat> cards = WorkstationComputerLayout.geometry(HardwareEra.STANDARD,
                CaseStyle.SOLE.cooling(HardwareEra.STANDARD)).seats(SeatKind.CARD);
        for (int k = 1; k < 4; k++) {
            assertEquals(cards.getFirst().x(), cards.get(k).x(), "the first column's slot " + k);
        }
        for (int k = 5; k < 7; k++) {
            assertEquals(cards.get(4).x(), cards.get(k).x(), "the second column's slot " + k);
        }
        assertTrue(cards.get(4).x() > cards.getFirst().x(), "the second column stands right of the first");
        assertEquals(cards.getFirst().y(), cards.get(4).y(), "the columns start on one row");
    }

    @Test
    void layout_seatsTheBridgeBetweenTheColumns() {
        final AssemblyGeometry geo = WorkstationComputerLayout.geometry(HardwareEra.STANDARD,
                CaseStyle.SOLE.cooling(HardwareEra.STANDARD));
        final Seat bridge = geo.seat(SeatKind.BRIDGE);
        final List<Seat> cards = geo.seats(SeatKind.CARD);
        assertTrue(bridge.x() > cards.getFirst().x() && bridge.x() < cards.get(4).x(),
                "the bridge's seat stands between the columns: " + bridge.x());
    }
}
