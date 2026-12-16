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
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.core.gui.layout.GuiLayout;
import java.util.List;
import org.junit.jupiter.api.Test;

class NotebookLayoutTest {

    private static final int READOUTS = 4;

    @Test
    void layout_isCleanForEveryNotebook() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            final GuiLayout l = geometry(model).layout("gpu");
            assertTrue(l.isClean(), () -> model.id() + ": overlaps " + l.overlaps() + ", out of bounds "
                    + l.outOfBounds());
            assertTrue(l.zeroSizedSolids().isEmpty(), () -> model.id() + ": zero-sized " + l.zeroSizedSolids());
        }
    }

    @Test
    void layout_seatsEveryPartThatSwapsAndNothingSoldered() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            final NotebookSeats seats = NotebookSeats.of(model);
            final AssemblyGeometry geo = geometry(model);
            assertEquals(seats.memory(), geo.seats(SeatKind.RAM).size(), model.id() + " memory seats");
            assertEquals(seats.drives().size(), geo.seats(SeatKind.DISK).size(), model.id() + " drive seats");
            assertEquals(seats.wifi() ? 1 : 0, geo.seats(SeatKind.CARD).size(), model.id() + " Wi-Fi card seat");
            assertEquals(seats.bays(), geo.seats(SeatKind.EXPANSION).size(), model.id() + " expansion bays");
            assertEquals(seats.battery() ? 1 : 0, geo.seats(SeatKind.BATTERY).size(), model.id() + " battery");
            for (final SeatKind soldered : List.of(SeatKind.BOARD, SeatKind.CPU, SeatKind.PSU, SeatKind.COOLER,
                    SeatKind.FAN)) {
                assertTrue(geo.seats(soldered).isEmpty(), model.id() + " has no " + soldered + " seat");
            }
        }
    }

    @Test
    void layout_keysEachSeatAsTheMenuSeatsIt() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            final AssemblyGeometry geo = geometry(model);
            final GuiLayout l = geo.layout("gpu");
            for (final Seat seat : geo.seats()) {
                final String key = switch (seat.kind()) {
                    case RAM -> "ram_" + seat.index();
                    case DISK -> "disk_" + seat.index();
                    case CARD -> "gpu_" + seat.index();
                    case EXPANSION -> "expansion_" + seat.index();
                    case BATTERY -> "battery";
                    default -> throw new AssertionError(model.id() + " seats a " + seat.kind());
                };
                assertEquals(new GuiLayout.SlotPosition(seat.x(), seat.y()), l.slotAt(key), model.id() + " " + key);
            }
            assertFalse(l.hasSlot("mobo") || l.hasSlot("psu") || l.hasSlot("cpu"), model.id() + " soldered seats");
        }
    }

    @Test
    void layout_followsTheThreeApprovedUndersides() {
        // A ThinkPack of 2003: two SO-DIMMs past its graphics chip, its Wi-Fi card after them, its disk in a caddy.
        final AssemblyGeometry legacy = AssemblyGeometry.notebook(new NotebookSeats(2, true,
                List.of(NotebookSeats.Drive.CADDY), 0, true, true, false, false, "imb_thinkpack_t40"), READOUTS);
        assertEquals(List.of(100, 120), legacy.seats(SeatKind.RAM).stream().map(Seat::x).toList());
        assertEquals(144, legacy.seat(SeatKind.CARD).x());
        assertEquals(146, legacy.seat(SeatKind.DISK).x());
        assertEquals(87, legacy.seat(SeatKind.BATTERY).x());
        // A Formwork: its SO-DIMMs, its stick and its Wi-Fi card along the top; its four bays down its sides.
        final AssemblyGeometry formwork = AssemblyGeometry.notebook(new NotebookSeats(2, true,
                List.of(NotebookSeats.Drive.M2), 4, true, false, false, false, "formwork_notebook_13"), READOUTS);
        assertEquals(List.of(84, 104), formwork.seats(SeatKind.RAM).stream().map(Seat::x).toList());
        assertEquals(128, formwork.seat(SeatKind.DISK).x());
        assertEquals(152, formwork.seat(SeatKind.CARD).x());
        assertEquals(4, formwork.seats(SeatKind.EXPANSION).size());
    }

    private static AssemblyGeometry geometry(final NotebookModel model) {
        return AssemblyGeometry.notebook(NotebookSeats.of(model), READOUTS);
    }
}
