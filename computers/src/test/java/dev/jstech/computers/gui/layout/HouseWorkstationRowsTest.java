/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.hardware.HouseWorkstations;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A board that seats its processors two by two has two of them in its first row. */
class HouseWorkstationRowsTest {

    @Test
    void inSecondRow_isByTheRowAndNotByTheProcessorsNumber() {
        final AssemblyGeometry geometry = AssemblyGeometry.house(HouseWorkstations.SPARKSTATION_20,
                HouseWorkstations.SPARKSTATION_20.cooling(), 3);
        final List<Seat> processors = geometry.seats(SeatKind.CPU);
        assertEquals(4, processors.size());
        assertEquals(List.of(false, false, true, true), processors.stream().map(geometry::inSecondRow).toList());
    }
}
