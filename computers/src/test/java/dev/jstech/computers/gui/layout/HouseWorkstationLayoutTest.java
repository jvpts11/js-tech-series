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

import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.HouseWorkstations;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class HouseWorkstationLayoutTest {

    private static final Path PICTURES = Path.of("src", "main", "resources", "assets", "jsc", "textures", "gui",
            "assembly");
    /* The tallest a tower's screen may be to fit the automatic GUI scale of a 1080p screen, with a case's bays. */
    private static final int TALLEST = 258;

    @Test
    void layout_isCleanForEveryMachine() {
        for (final HouseWorkstation machine : HouseWorkstations.ALL) {
            final GuiLayout l = HouseWorkstationLayout.layout(machine);
            assertTrue(l.isClean(), () -> machine.model() + ": overlaps " + l.overlaps() + ", out of bounds "
                    + l.outOfBounds());
            assertTrue(l.zeroSizedSolids().isEmpty(), () -> machine.model() + ": zero-sized " + l.zeroSizedSolids());
        }
    }

    @Test
    void geometry_seatsWhatItsBoardHoldsAndNoCooler() {
        for (final HouseWorkstation machine : HouseWorkstations.ALL) {
            final AssemblyGeometry geo = HouseWorkstationLayout.geometry(machine);
            assertEquals(machine.processors(), geo.seats(SeatKind.CPU).size(), machine.model() + " processors");
            assertEquals(machine.memory(), geo.seats(SeatKind.RAM).size(), machine.model() + " modules");
            assertEquals(machine.cards(), geo.seats(SeatKind.CARD).size(), machine.model() + " slots");
            assertEquals(machine.disks(), geo.seats(SeatKind.DISK).size(), machine.model() + " disks");
            assertTrue(geo.seats(SeatKind.COOLER).isEmpty(), machine.model() + " cools its processors itself");
            assertTrue(geo.height() <= TALLEST, machine.model() + " is " + geo.height() + " tall");
        }
    }

    @Test
    void caseBox_isTheSizeOfItsPictures() throws IOException {
        for (final HouseWorkstation machine : HouseWorkstations.ALL) {
            final Box box = HouseWorkstationLayout.geometry(machine).caseBox();
            final String era = HardwareEra.withParts(machine.era()).path();
            for (final String picture : new String[] {"case_%s_%s", "case_%s_%s_bare", "board_%s_%s"}) {
                final String name = picture.formatted(machine.model(), era);
                final int[] size = size(PICTURES.resolve(name + ".png"));
                assertEquals(box.w(), size[0], name + " width");
                assertEquals(box.h(), size[1], name + " height");
            }
        }
    }

    /* A PNG's width and height, from its header. */
    private static int[] size(final Path png) throws IOException {
        try (InputStream in = Files.newInputStream(png)) {
            final ByteBuffer head = ByteBuffer.wrap(in.readNBytes(24));
            return new int[] {head.getInt(16), head.getInt(20)};
        }
    }
}
