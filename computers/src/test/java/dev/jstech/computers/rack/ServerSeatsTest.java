/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.computers.hardware.ChipsetSlots;
import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** The seats a server has are its board's, no more than its chassis has room for. */
class ServerSeatsTest {

    @Test
    void of_aSmallBoardLeavesTheRestOfTheChassisClosed() {
        final ServerSeats seats = ServerSeats.of(RackChassis.COMPUTE_SERVER, board(1, 4, 2));
        assertEquals(new ServerSeats(1, 4, 2), seats);
    }

    @Test
    void of_aLargeBoardIsHeldToTheChassis() {
        final ServerSeats seats = ServerSeats.of(RackChassis.STORAGE_SERVER, board(2, 16, 6));
        assertEquals(new ServerSeats(1, RackChassis.MEMORY, 2), seats);
    }

    @Test
    void of_anAiServersCardsSitOnItsBaseboard() {
        final ServerSeats seats = ServerSeats.of(RackChassis.AI_SERVER, board(2, 16, 1));
        assertEquals(RackChassis.AI_BASEBOARD_CARDS, seats.cards());
    }

    private static MotherboardSpec board(final int processors, final int memory, final int cards) {
        return MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.STANDARD, CpuSocketId.LGA_2011, processors,
                Set.of(RamGeneration.DDR3), memory, 6, ChipsetSlots.server(PcieGeneration.PCIE_3_0, cards, 0, 0));
    }
}
