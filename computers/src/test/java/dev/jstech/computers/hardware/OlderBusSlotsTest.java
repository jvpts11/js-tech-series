/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** How a board that says only its bus, an older one and how many slots, as a pack's script may, lays its slots out. */
class OlderBusSlotsTest {

    @Test
    void slotGroups_theOlderBusTakesTheLastTwoOfFour() {
        assertEquals(List.of(PcieGeneration.PCIE_1_0, PcieGeneration.PCIE_1_0, PcieGeneration.PCI,
                PcieGeneration.PCI), slots(4));
    }

    @Test
    void slotGroups_aSmallBoardKeepsASlotOfItsOwnBus() {
        assertEquals(List.of(PcieGeneration.PCIE_1_0, PcieGeneration.PCI, PcieGeneration.PCI), slots(3));
        assertEquals(List.of(PcieGeneration.PCIE_1_0, PcieGeneration.PCI), slots(2));
        assertEquals(List.of(PcieGeneration.PCIE_1_0), slots(1));
    }

    @Test
    void slotGroups_aBoardWithNoSlotsHasNoGroup() {
        assertEquals(List.of(), slots(0));
    }

    /* The bus of each slot of a PCI Express board of {@code count} slots with PCI beside it. */
    private static List<PcieGeneration> slots(final int count) {
        final MotherboardSpec board = new MotherboardSpec(FormFactor.ATX, HardwareEra.TRANSITION, CpuSocketId.LGA_775,
                1, Set.of(RamGeneration.DDR2), 4, PcieGeneration.PCIE_1_0, count, 4, PcieGeneration.PCI);
        final List<PcieGeneration> out = new ArrayList<>();
        for (int seat = 0; seat < count; seat++) {
            out.add(board.slotAt(seat).bus());
        }
        return out;
    }
}
